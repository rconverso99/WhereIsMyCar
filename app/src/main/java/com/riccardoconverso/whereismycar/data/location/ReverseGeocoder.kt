package com.riccardoconverso.whereismycar.data.location

import android.content.Context
import android.location.Geocoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

/**
 * Converte coordinate in un indirizzo leggibile (reverse geocoding).
 *
 * È "best effort": se il servizio non è disponibile o non trova nulla,
 * restituisce `null` e la UI mostra semplicemente lat/lng grezze.
 */
class ReverseGeocoder(context: Context) {

    private val geocoder = Geocoder(context.applicationContext, Locale.getDefault())

    suspend fun resolve(lat: Double, lng: Double): String? = withContext(Dispatchers.IO) {
        runCatching {
            @Suppress("DEPRECATION") // getFromLocation(int) resta l'unica opzione sotto API 33
            val results = geocoder.getFromLocation(lat, lng, 1)
            results?.firstOrNull()?.let { address ->
                address.getAddressLine(0)
                    ?: listOfNotNull(address.thoroughfare, address.locality)
                        .joinToString(", ")
                        .ifBlank { null }
            }
        }.getOrNull()
    }
}
