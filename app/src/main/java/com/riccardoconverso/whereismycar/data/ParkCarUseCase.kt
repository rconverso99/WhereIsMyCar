package com.riccardoconverso.whereismycar.data

import android.content.Context
import com.riccardoconverso.whereismycar.data.location.LocationProvider

/**
 * Logica condivisa di "parcheggia qui": recupera una singola posizione GPS e la
 * salva su Firestore per l'auto indicata.
 *
 * Usata dall'app principale (`MainViewModel`), dal widget (step 08) e dal tag
 * NFC (step 10), così la logica non è duplicata.
 */
class ParkCarUseCase(context: Context) {

    private val carRepository = FirestoreCarRepository()
    private val locationProvider = LocationProvider(context.applicationContext)

    /** Recupera la posizione e la salva. Restituisce la posizione salvata. */
    suspend fun park(carId: String): CarPosition {
        val position = locationProvider.getCurrentPosition()
        carRepository.updateLastPosition(carId, position)
        return position
    }
}
