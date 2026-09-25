package com.riccardoconverso.whereismycar.ui

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

/**
 * Apre Google Maps sulla posizione indicata.
 *
 * Prova prima lo schema `geo:` (app Google Maps); se nessuna app lo gestisce,
 * ripiega sull'URL web di Google Maps. Restituisce `false` se nessuna app è in
 * grado di gestire la richiesta (così la UI può avvisare l'utente).
 */
object MapsLauncher {

    fun open(context: Context, lat: Double, lng: Double, label: String): Boolean {
        val geoUri = Uri.parse("geo:$lat,$lng?q=$lat,$lng(${Uri.encode(label)})")
        if (tryStart(context, geoUri)) return true

        val webUri = Uri.parse("https://maps.google.com/?q=$lat,$lng")
        return tryStart(context, webUri)
    }

    private fun tryStart(context: Context, uri: Uri): Boolean =
        try {
            context.startActivity(newViewIntent(context, uri))
            true
        } catch (e: ActivityNotFoundException) {
            false
        }

    private fun newViewIntent(context: Context, uri: Uri): Intent =
        Intent(Intent.ACTION_VIEW, uri).apply {
            // NEW_TASK serve solo se il Context non è già un'Activity
            // (es. in futuro dal widget/NFC).
            if (context !is Activity) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
}
