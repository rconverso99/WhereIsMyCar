package com.riccardoconverso.whereismycar.data.location

import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.riccardoconverso.whereismycar.data.CarPosition
import kotlinx.coroutines.tasks.await

/** Eccezione sollevata quando il GPS non riesce a fornire una posizione. */
class LocationUnavailableException(message: String) : Exception(message)

/**
 * Recupera una **singola** posizione ad alta accuratezza (nessun tracking
 * continuo), usando `FusedLocationProviderClient`.
 *
 * Il permesso `ACCESS_FINE_LOCATION` deve essere già stato concesso: la verifica
 * è fatta a monte nella UI. Il `@SuppressLint` è necessario perché il compiler
 * non può saperlo.
 */
class LocationProvider(context: Context) {

    private val client = LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    suspend fun getCurrentPosition(): CarPosition {
        val request = CurrentLocationRequest.Builder()
            .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
            .build()

        val location = client.getCurrentLocation(request, null).await()
            ?: throw LocationUnavailableException("Nessuna posizione disponibile")

        return CarPosition(
            lat = location.latitude,
            lng = location.longitude,
            timestamp = if (location.time > 0) location.time else System.currentTimeMillis(),
            accuracy = if (location.hasAccuracy()) location.accuracy.toDouble() else null
        )
    }
}
