package com.riccardoconverso.whereismycar.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.riccardoconverso.whereismycar.R
import com.riccardoconverso.whereismycar.data.CarPosition
import com.riccardoconverso.whereismycar.data.FirestoreCarRepository
import com.riccardoconverso.whereismycar.data.local.KnownCar
import com.riccardoconverso.whereismycar.data.local.KnownCarsStore
import com.riccardoconverso.whereismycar.data.location.LocationProvider
import com.riccardoconverso.whereismycar.data.location.LocationUnavailableException
import com.riccardoconverso.whereismycar.data.location.ReverseGeocoder
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Stato della schermata principale. */
data class HomeUiState(
    val carName: String? = null,
    val isInitializing: Boolean = true,
    val isSaving: Boolean = false,
    val lastPosition: CarPosition? = null,
    val address: String? = null
)

/** Messaggio one-shot da mostrare come Snackbar. */
data class UiMessage(val text: String, val isError: Boolean)

/**
 * Orchestrazione della funzionalità core (step 04-05, ancora a singola auto):
 * garantisce l'esistenza di un'auto, osserva in tempo reale la sua posizione,
 * recupera la posizione GPS corrente e la salva.
 */
class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val knownCarsStore = KnownCarsStore(application)
    private val carRepository = FirestoreCarRepository()
    private val locationProvider = LocationProvider(application)
    private val reverseGeocoder = ReverseGeocoder(application)

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _messages = Channel<UiMessage>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    private var observeJob: Job? = null
    private var lastGeocodedTimestamp: Long? = null

    init {
        // Al primo avvio (nessuna auto locale) crea l'auto di default e si mette
        // in ascolto della sua posizione.
        viewModelScope.launch { ensureCarAndObserve() }
    }

    /** Recupera la posizione corrente e la salva per l'auto dell'utente. */
    fun saveParkedHere() {
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val app = getApplication<Application>()
            try {
                val car = ensureCarAndObserve()
                    ?: throw IllegalStateException(app.getString(R.string.error_create_default_car))

                val position = locationProvider.getCurrentPosition()
                carRepository.updateLastPosition(car.carId, position)

                _uiState.update { it.copy(isSaving = false) }
                _messages.send(
                    UiMessage(app.getString(R.string.msg_position_saved, car.localAlias), isError = false)
                )
            } catch (e: SecurityException) {
                onError(app.getString(R.string.error_permission_denied))
            } catch (e: LocationUnavailableException) {
                onError(app.getString(R.string.error_location_unavailable))
            } catch (e: Exception) {
                onError(app.getString(R.string.error_save_generic, e.message.orEmpty()))
            }
        }
    }

    /** Chiamato dalla UI quando l'utente nega il permesso di posizione. */
    fun onPermissionDenied() {
        viewModelScope.launch {
            _messages.send(
                UiMessage(getApplication<Application>().getString(R.string.error_permission_denied), isError = true)
            )
        }
    }

    private fun onError(message: String) {
        _uiState.update { it.copy(isSaving = false) }
        viewModelScope.launch { _messages.send(UiMessage(message, isError = true)) }
    }

    /**
     * Garantisce che esista l'auto e che il listener sulla sua posizione sia
     * attivo (avviato una sola volta).
     */
    private suspend fun ensureCarAndObserve(): KnownCar? {
        val car = ensureDefaultCar() ?: return null
        if (observeJob == null) {
            observeJob = viewModelScope.launch { observeCar(car.carId) }
        }
        return car
    }

    /** Ascolta la posizione in tempo reale e aggiorna la UI. */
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

    /**
     * Restituisce l'auto da usare; se il dispositivo non ne conosce nessuna,
     * ne crea una di default su Firestore e la salva in locale.
     */
    private suspend fun ensureDefaultCar(): KnownCar? {
        knownCarsStore.getKnownCars().firstOrNull()?.let { existing ->
            _uiState.update { it.copy(carName = existing.localAlias, isInitializing = false) }
            return existing
        }

        val app = getApplication<Application>()
        val defaultName = app.getString(R.string.default_car_name)
        return runCatching {
            val carId = carRepository.createCar(defaultName)
            val car = KnownCar(carId = carId, localAlias = defaultName)
            knownCarsStore.addKnownCar(car)
            knownCarsStore.lastSelectedCarId = carId
            car
        }.onSuccess { car ->
            _uiState.update { it.copy(carName = car.localAlias, isInitializing = false) }
        }.onFailure {
            _uiState.update { it.copy(isInitializing = false) }
            _messages.send(
                UiMessage(app.getString(R.string.error_create_default_car), isError = true)
            )
        }.getOrNull()
    }
}
