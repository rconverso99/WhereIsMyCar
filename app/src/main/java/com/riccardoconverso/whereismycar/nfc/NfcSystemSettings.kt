package com.riccardoconverso.whereismycar.nfc

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.nfc.NfcAdapter
import android.os.Build
import android.provider.Settings
import androidx.annotation.RequiresApi

/**
 * Scorciatoie verso le schermate di sistema necessarie per far funzionare
 * l'avvio dell'app dal tag NFC senza conferme.
 *
 * L'app non può concedere questi permessi da sola: apre la schermata giusta,
 * poi l'utente conferma e torna indietro. `MainActivity.onResume` ricontrolla
 * lo stato e aggiorna il pannello di configurazione.
 */
object NfcSystemSettings {

    /** Android 16+: schermata "Avvio tramite NFC" (App > Accesso speciale). */
    fun openTagLaunchSettings(context: Context) {
        val opened = if (Build.VERSION.SDK_INT >= 36) {
            openTagLaunchSettingsApi36(context)
        } else {
            false
        }
        if (!opened) openAppSettings(context)
    }

    @RequiresApi(36)
    private fun openTagLaunchSettingsApi36(context: Context): Boolean = runCatching {
        context.startActivity(
            Intent(NfcAdapter.ACTION_CHANGE_TAG_INTENT_PREFERENCE)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
        true
    }.getOrDefault(false)

    /** Chiede al sistema di escludere l'app dall'ottimizzazione batteria. */
    @SuppressLint("BatteryLife")
    fun requestIgnoreBatteryOptimizations(context: Context) {
        val intent = Intent(
            Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
            Uri.parse("package:${context.packageName}")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        if (runCatching { context.startActivity(intent); true }.getOrDefault(false)) return
        openAppSettings(context)
    }

    /**
     * Scheda dell'app nelle impostazioni: da qui su Xiaomi si raggiungono
     * anche Autostart e Risparmio batteria.
     */
    fun openAppSettings(context: Context) {
        runCatching {
            context.startActivity(
                Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:${context.packageName}")
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }
}
