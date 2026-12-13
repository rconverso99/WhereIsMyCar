package com.riccardoconverso.whereismycar.ui

import android.app.Application
import android.content.pm.ApplicationInfo
import android.net.Uri
import android.nfc.NfcAdapter
import android.os.Build
import android.os.PowerManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.riccardoconverso.whereismycar.R
import com.riccardoconverso.whereismycar.data.CarPosition
import com.riccardoconverso.whereismycar.data.FirestoreCarRepository
import com.riccardoconverso.whereismycar.data.ParkCarUseCase
import com.riccardoconverso.whereismycar.data.local.KnownCar
import com.riccardoconverso.whereismycar.data.local.KnownCarsStore
import com.riccardoconverso.whereismycar.data.location.LocationUnavailableException
import com.riccardoconverso.whereismycar.data.location.ReverseGeocoder
import com.riccardoconverso.whereismycar.data.update.GitHubUpdateChecker
import com.riccardoconverso.whereismycar.data.update.InstallResult
import com.riccardoconverso.whereismycar.data.update.InvalidApkException
import com.riccardoconverso.whereismycar.data.update.UpdateInstaller
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Stato della schermata principale (multi-auto). */
data class HomeUiState(
    val knownCars: List<KnownCar> = emptyList(),
    val selectedCarId: String? = null,
    val isInitializing: Boolean = true,
    val isSaving: Boolean = false,
    val lastPosition: CarPosition? = null,
    val address: String? = null,
    val pendingShare: ShareRequest? = null
) {
    val selectedCar: KnownCar? get() = knownCars.firstOrNull { it.carId == selectedCarId }
}

/** Richiesta di aggiunta di un'auto arrivata da un link di condivisione. */
data class ShareRequest(val carId: String, val name: String)

/** Messaggio one-shot da mostrare come Snackbar. */
data class UiMessage(val text: String, val isError: Boolean)

/**
 * Orchestrazione della schermata principale: gestione multi-auto (selezione,
 * aggiunta, rimozione locale, rinomina alias), osservazione in tempo reale
 * della posizione dell'auto selezionata e salvataggio della posizione corrente.
 */
class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val knownCarsStore = KnownCarsStore(application)
    private val carRepository = FirestoreCarRepository()
    private val parkCarUseCase = ParkCarUseCase(application)
    private val reverseGeocoder = ReverseGeocoder(application)
    private val updateChecker = GitHubUpdateChecker()
    private val updateInstaller = UpdateInstaller(application)

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _messages = Channel<UiMessage>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    private val _updateState = MutableStateFlow<UpdateUiState>(UpdateUiState.Hidden)
    val updateState: StateFlow<UpdateUiState> = _updateState.asStateFlow()

    private val _nfcSetupState = MutableStateFlow(NfcSetupState())
    val nfcSetupState: StateFlow<NfcSetupState> = _nfcSetupState.asStateFlow()

    private var observeJob: Job? = null
    private var updateDownloadJob: Job? = null
    private var lastUpdateCheckAt = 0L
    private var lastGeocodedTimestamp: Long? = null

    init {
        viewModelScope.launch { initialize() }
    }

    // --- Azioni utente -----------------------------------------------------

    /** Recupera la posizione corrente e la salva per l'auto selezionata. */
    fun saveParkedHere() {
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val app = getApplication<Application>()
            try {
                val car = ensureSelectedCar()
                    ?: throw IllegalStateException(app.getString(R.string.error_create_car))

                parkCarUseCase.park(car.carId)

                _uiState.update { it.copy(isSaving = false) }
                _messages.send(
                    UiMessage(app.getString(R.string.msg_position_saved, car.localAlias), isError = false)
                )
            } catch (e: SecurityException) {
                onError(app.getString(R.string.error_permission_denied))
            } catch (e: LocationUnavailableException) {
                onError(app.getString(R.string.error_location_unavailable))
            } catch (e: TimeoutCancellationException) {
                onError(app.getString(R.string.error_no_connection))
            } catch (e: Exception) {
                onError(app.getString(R.string.error_save_generic, e.message.orEmpty()))
            }
        }
    }

    /** Cambia l'auto selezionata e si mette in ascolto della sua posizione. */
    fun selectCar(carId: String) {
        val state = _uiState.value
        if (state.selectedCarId == carId || state.knownCars.none { it.carId == carId }) return
        knownCarsStore.lastSelectedCarId = carId
        _uiState.update { it.copy(selectedCarId = carId, lastPosition = null, address = null) }
        observeSelectedCar(carId)
    }

    /** Crea una nuova auto su Firestore e la aggiunge a quelle conosciute. */
    fun addCar() {
        viewModelScope.launch {
            val app = getApplication<Application>()
            val name = app.getString(R.string.new_car_name, _uiState.value.knownCars.size + 1)
            val created = createCarOnFirestore(name) ?: return@launch
            val cars = _uiState.value.knownCars + created
            knownCarsStore.saveKnownCars(cars)
            knownCarsStore.lastSelectedCarId = created.carId
            _uiState.update {
                it.copy(knownCars = cars, selectedCarId = created.carId, lastPosition = null, address = null)
            }
            observeSelectedCar(created.carId)
            _messages.send(UiMessage(app.getString(R.string.msg_car_added, created.localAlias), isError = false))
        }
    }

    /**
     * Rimuove un'auto **solo in locale** (il documento Firestore resta, così chi
     * la condivide non perde l'accesso). L'ultima auto rimasta non è rimovibile.
     */
    fun removeCar(carId: String) {
        val state = _uiState.value
        val app = getApplication<Application>()
        if (state.knownCars.size <= 1) {
            viewModelScope.launch { _messages.send(UiMessage(app.getString(R.string.error_last_car), isError = true)) }
            return
        }
        val remaining = state.knownCars.filterNot { it.carId == carId }
        knownCarsStore.saveKnownCars(remaining)
        if (state.selectedCarId == carId) {
            val newId = remaining.first().carId
            knownCarsStore.lastSelectedCarId = newId
            _uiState.update {
                it.copy(knownCars = remaining, selectedCarId = newId, lastPosition = null, address = null)
            }
            observeSelectedCar(newId)
        } else {
            _uiState.update { it.copy(knownCars = remaining) }
        }
        val removed = state.knownCars.firstOrNull { it.carId == carId }
        if (removed != null) {
            viewModelScope.launch {
                _messages.send(UiMessage(app.getString(R.string.msg_car_removed, removed.localAlias), isError = false))
            }
        }
    }

    /** Rinomina **solo l'alias locale** (il `name` su Firestore non cambia). */
    fun renameCar(carId: String, newAlias: String) {
        val alias = newAlias.trim()
        if (alias.isEmpty()) return
        val cars = _uiState.value.knownCars.map {
            if (it.carId == carId) it.copy(localAlias = alias) else it
        }
        knownCarsStore.saveKnownCars(cars)
        _uiState.update { it.copy(knownCars = cars) }
    }

    /** Chiamato dalla UI quando l'utente nega il permesso di posizione. */
    fun onPermissionDenied() {
        viewModelScope.launch {
            _messages.send(
                UiMessage(getApplication<Application>().getString(R.string.error_permission_denied), isError = true)
            )
        }
    }

    /** Riprova la configurazione iniziale dopo un errore di rete. */
    fun retryInitialize() {
        if (_uiState.value.isInitializing) return
        _uiState.update { it.copy(isInitializing = true) }
        viewModelScope.launch { initialize() }
    }

    // --- Configurazione NFC -------------------------------------------------

    /**
     * Rilegge lo stato delle autorizzazioni NFC/batteria. Va chiamata in
     * `onResume`, così al ritorno dalle impostazioni il pannello si aggiorna.
     */
    @Suppress("DEPRECATION")
    fun refreshNfcSetup() {
        val app = getApplication<Application>()
        val adapter = NfcAdapter.getDefaultAdapter(app)
        if (adapter == null) {
            _nfcSetupState.value = NfcSetupState(nfcAvailable = false)
            return
        }

        var launchSupported = false
        var launchAllowed = true
        if (Build.VERSION.SDK_INT >= 36) {
            launchSupported = runCatching {
                adapter.isTagIntentAppPreferenceSupported
            }.getOrDefault(false)
            if (launchSupported) {
                launchAllowed = runCatching { adapter.isTagIntentAllowed }.getOrDefault(true)
            }
        }

        val powerManager = app.getSystemService(PowerManager::class.java)
        val batteryOptimized = powerManager?.let {
            !it.isIgnoringBatteryOptimizations(app.packageName)
        } ?: false

        _nfcSetupState.value = NfcSetupState(
            nfcAvailable = true,
            launchPreferenceSupported = launchSupported,
            launchPreferenceAllowed = launchAllowed,
            batteryOptimizationEnabled = batteryOptimized
        )
    }

    // --- Aggiornamenti in-app ----------------------------------------------

    /**
     * Controlla se su GitHub esiste una release più recente. Il controllo è
     * silenzioso (nessun errore se offline) e limitato a una volta ogni
     * [UPDATE_CHECK_INTERVAL_MS] per non consumare il rate limit dell'API.
     *
     * Non viene eseguito nelle build di debug: l'APK release è firmato con una
     * chiave diversa e non potrebbe essere installato sopra una build debug.
     */
    @Suppress("DEPRECATION")
    fun checkForUpdates() {
        val app = getApplication<Application>()
        if (app.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0) return
        if (_updateState.value !is UpdateUiState.Hidden) return

        val now = System.currentTimeMillis()
        if (now - lastUpdateCheckAt < UPDATE_CHECK_INTERVAL_MS) return
        lastUpdateCheckAt = now

        viewModelScope.launch {
            val currentVersion = runCatching {
                app.packageManager.getPackageInfo(app.packageName, 0).versionName
            }.getOrNull() ?: return@launch

            val update = try {
                updateChecker.checkForUpdate(currentVersion)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            } ?: return@launch

            if (_updateState.value is UpdateUiState.Hidden) {
                _updateState.value = UpdateUiState.Available(update)
            }
        }
    }

    /** Scarica l'APK della release proposta e ne verifica firma e versione. */
    fun downloadUpdate() {
        val state = _updateState.value as? UpdateUiState.Available ?: return
        if (state.downloadState is UpdateDownloadState.Downloading) return

        updateDownloadJob?.cancel()
        updateDownloadJob = viewModelScope.launch {
            val app = getApplication<Application>()
            _updateState.value = state.copy(downloadState = UpdateDownloadState.Downloading(null))
            try {
                val apk = updateInstaller.download(state.update) { percent ->
                    _updateState.update { current ->
                        if (current is UpdateUiState.Available &&
                            current.update.downloadUrl == state.update.downloadUrl &&
                            current.downloadState is UpdateDownloadState.Downloading
                        ) {
                            current.copy(downloadState = UpdateDownloadState.Downloading(percent))
                        } else {
                            current
                        }
                    }
                }
                _updateState.value = state.copy(downloadState = UpdateDownloadState.Downloaded(apk))
            } catch (e: CancellationException) {
                throw e
            } catch (e: InvalidApkException) {
                _updateState.value = state.copy(
                    downloadState = UpdateDownloadState.Error(
                        app.getString(R.string.update_error_verify)
                    )
                )
            } catch (e: Exception) {
                _updateState.value = state.copy(
                    downloadState = UpdateDownloadState.Error(
                        app.getString(R.string.update_error_download)
                    )
                )
            }
        }
    }

    /** Lancia il package installer, o apre le impostazioni se manca il permesso. */
    fun installDownloadedUpdate() {
        val state = _updateState.value as? UpdateUiState.Available ?: return
        val apk = when (val downloadState = state.downloadState) {
            is UpdateDownloadState.Downloaded -> downloadState.apkFile
            is UpdateDownloadState.NeedsInstallPermission -> downloadState.apkFile
            else -> return
        }

        when (updateInstaller.install(apk)) {
            InstallResult.STARTED -> Unit
            InstallResult.NEEDS_PERMISSION -> {
                updateInstaller.openInstallPermissionSettings()
                _updateState.value = state.copy(
                    downloadState = UpdateDownloadState.NeedsInstallPermission(apk)
                )
            }
            InstallResult.FAILED -> {
                _updateState.value = state.copy(
                    downloadState = UpdateDownloadState.Error(
                        getApplication<Application>().getString(R.string.update_error_install)
                    )
                )
            }
        }
    }

    /** Chiude il dialogo e annulla un eventuale download in corso. */
    fun dismissUpdate() {
        updateDownloadJob?.cancel()
        updateDownloadJob = null
        _updateState.value = UpdateUiState.Hidden
    }

    // --- Condivisione (step 07) --------------------------------------------

    /** Gestisce un link in arrivo `whereismycar://join?car={id}&name={nome}`. */
    fun onDeepLink(uri: Uri) {
        if (uri.scheme != "whereismycar" || uri.host != "join") return
        val app = getApplication<Application>()
        val carId = uri.getQueryParameter("car")?.takeIf { it.isNotBlank() }
        if (carId == null) {
            viewModelScope.launch {
                _messages.send(UiMessage(app.getString(R.string.error_invalid_link), isError = true))
            }
            return
        }
        val name = uri.getQueryParameter("name").orEmpty()
        _uiState.update { it.copy(pendingShare = ShareRequest(carId = carId, name = name)) }
    }

    /** L'utente ha annullato la richiesta di condivisione. */
    fun dismissShare() {
        _uiState.update { it.copy(pendingShare = null) }
    }

    /**
     * L'utente ha confermato: verifica che l'auto esista su Firestore, evita i
     * duplicati, poi la aggiunge a `knownCars` e la seleziona.
     */
    fun confirmShare() {
        val request = _uiState.value.pendingShare ?: return
        val app = getApplication<Application>()
        viewModelScope.launch {
            if (_uiState.value.knownCars.any { it.carId == request.carId }) {
                _uiState.update { it.copy(pendingShare = null) }
                _messages.send(UiMessage(app.getString(R.string.info_car_already_known), isError = false))
                return@launch
            }

            val car = runCatching { carRepository.getCar(request.carId) }.getOrNull()
            if (car == null) {
                _uiState.update { it.copy(pendingShare = null) }
                _messages.send(UiMessage(app.getString(R.string.error_car_not_found), isError = true))
                return@launch
            }

            val known = KnownCar(carId = car.id, localAlias = request.name.ifBlank { car.name })
            val cars = _uiState.value.knownCars + known
            knownCarsStore.saveKnownCars(cars)
            knownCarsStore.lastSelectedCarId = known.carId
            _uiState.update {
                it.copy(
                    knownCars = cars,
                    selectedCarId = known.carId,
                    lastPosition = null,
                    address = null,
                    pendingShare = null
                )
            }
            observeSelectedCar(known.carId)
            _messages.send(UiMessage(app.getString(R.string.msg_car_added, known.localAlias), isError = false))
        }
    }

    // --- Interni -----------------------------------------------------------

    private fun onError(message: String) {
        _uiState.update { it.copy(isSaving = false) }
        viewModelScope.launch { _messages.send(UiMessage(message, isError = true)) }
    }

    /**
     * Carica le auto conosciute (creandone una di default al primo avvio) e
     * seleziona l'ultima usata, poi si mette in ascolto della sua posizione.
     */
    private suspend fun initialize() {
        val app = getApplication<Application>()
        var cars = knownCarsStore.getKnownCars()

        if (cars.isEmpty()) {
            val created = createCarOnFirestore(app.getString(R.string.default_car_name))
            if (created == null) {
                _uiState.update { it.copy(isInitializing = false) }
                return
            }
            cars = listOf(created)
            knownCarsStore.saveKnownCars(cars)
            knownCarsStore.lastSelectedCarId = created.carId
        }

        val selectedId = knownCarsStore.lastSelectedCarId
            ?.takeIf { id -> cars.any { it.carId == id } }
            ?: cars.first().carId

        _uiState.update {
            it.copy(knownCars = cars, selectedCarId = selectedId, isInitializing = false)
        }
        observeSelectedCar(selectedId)
    }

    private suspend fun ensureSelectedCar(): KnownCar? {
        _uiState.value.selectedCar?.let { return it }
        initialize()
        return _uiState.value.selectedCar
    }

    /** (Ri)avvia il listener sulla posizione dell'auto indicata. */
    private fun observeSelectedCar(carId: String) {
        observeJob?.cancel()
        lastGeocodedTimestamp = null
        observeJob = viewModelScope.launch { observeCar(carId) }
    }

    private suspend fun observeCar(carId: String) {
        val app = getApplication<Application>()
        carRepository.observeCar(carId)
            .catch { e ->
                _messages.send(
                    UiMessage(app.getString(R.string.error_load_position, e.message.orEmpty()), isError = true)
                )
            }
            .collect { car ->
                val position = car?.lastPosition
                // Ignora eventi di un'auto non più selezionata (listener in chiusura)
                if (_uiState.value.selectedCarId != carId) return@collect
                _uiState.update { state ->
                    val changed = state.lastPosition?.timestamp != position?.timestamp
                    state.copy(lastPosition = position, address = if (changed) null else state.address)
                }
                if (position != null) resolveAddress(position)
            }
    }

    /** Reverse geocoding best-effort: aggiorna l'indirizzo se la posizione non cambia. */
    private fun resolveAddress(position: CarPosition) {
        if (lastGeocodedTimestamp == position.timestamp) return
        lastGeocodedTimestamp = position.timestamp
        viewModelScope.launch {
            val address = reverseGeocoder.resolve(position.lat, position.lng)
            _uiState.update { state ->
                if (state.lastPosition?.timestamp == position.timestamp) {
                    state.copy(address = address)
                } else {
                    state
                }
            }
        }
    }

    private suspend fun createCarOnFirestore(name: String): KnownCar? {
        val app = getApplication<Application>()
        return runCatching {
            val carId = carRepository.createCar(name)
            KnownCar(carId = carId, localAlias = name)
        }.onFailure {
            _messages.send(UiMessage(app.getString(R.string.error_create_car), isError = true))
        }.getOrNull()
    }

    private companion object {
        /** Intervallo minimo tra due controlli aggiornamenti nello stesso processo. */
        const val UPDATE_CHECK_INTERVAL_MS = 30 * 60 * 1000L
    }
}
