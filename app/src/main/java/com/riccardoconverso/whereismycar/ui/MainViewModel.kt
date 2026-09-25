package com.riccardoconverso.whereismycar.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.riccardoconverso.whereismycar.R
import com.riccardoconverso.whereismycar.data.FirestoreCarRepository
import com.riccardoconverso.whereismycar.data.local.KnownCar
import com.riccardoconverso.whereismycar.data.local.KnownCarsStore
import com.riccardoconverso.whereismycar.data.location.LocationProvider
import com.riccardoconverso.whereismycar.data.location.LocationUnavailableException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Stato della schermata principale. */
data class HomeUiState(
    val carName: String? = null,
    val isInitializing: Boolean = true,
    val isSaving: Boolean = false,
    val lastSavedTimestamp: Long? = null
)

/** Messaggio one-shot da mostrare come Snackbar. */
data class UiMessage(val text: String, val isError: Boolean)

/**
 * Orchestrazione della funzionalità core (step 04, ancora a singola auto):
 * garantisce l'esistenza di un'auto, recupera la posizione e la salva.
 */
class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val knownCarsStore = KnownCarsStore(application)
    private val carRepository = FirestoreCarRepository()
    private val locationProvider = LocationProvider(application)

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _messages = Channel<UiMessage>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    init {
        // Al primo avvio (nessuna auto locale) crea subito un'auto di default su
        // Firestore, così il bottone funziona senza configurazione.
        viewModelScope.launch { ensureDefaultCar() }
    }

    /** Recupera la posizione corrente e la salva per l'auto dell'utente. */
    fun saveParkedHere() {
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val app = getApplication<Application>()
            try {
                val car = ensureDefaultCar()
                    ?: throw IllegalStateException(app.getString(R.string.error_create_default_car))

                val position = locationProvider.getCurrentPosition()
                carRepository.updateLastPosition(car.carId, position)

                _uiState.update { it.copy(isSaving = false, lastSavedTimestamp = position.timestamp) }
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
