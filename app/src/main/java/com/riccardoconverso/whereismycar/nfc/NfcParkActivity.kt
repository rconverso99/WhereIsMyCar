package com.riccardoconverso.whereismycar.nfc

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.nfc.NdefMessage
import android.nfc.NdefRecord
import android.nfc.NfcAdapter
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.riccardoconverso.whereismycar.R
import com.riccardoconverso.whereismycar.data.ParkCarUseCase
import com.riccardoconverso.whereismycar.data.local.KnownCarsStore
import com.riccardoconverso.whereismycar.ui.theme.WhereIsMyCarTheme
import kotlinx.coroutines.launch

/**
 * Gestisce un tag NFC già associato a un'auto (scritto nello step 09).
 *
 * Viene aperta dal sistema quando si avvicina un tag con URI
 * `whereismycar://park?car={carId}`. Salva automaticamente la posizione per
 * quell'auto senza interazione, mostra un feedback minimo (Toast + vibrazione)
 * e si chiude. L'activity è trasparente (tema dialog).
 *
 * Comportamento senza permesso posizione: **Toast** e chiusura, senza chiedere
 * il permesso runtime (un flusso "tocca e vai" non deve bloccare l'utente). Si
 * annota la scelta in `STATUS.md`.
 */
class NfcParkActivity : ComponentActivity() {

    private val knownCarsStore by lazy { KnownCarsStore(applicationContext) }
    private val parkCarUseCase by lazy { ParkCarUseCase(applicationContext) }

    private var isBusy = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showOnLockScreen()
        setFinishOnTouchOutside(true)
        handleIntent(intent)
    }

    /**
     * Best-effort per i dispositivi che consegnano i tag NFC anche a schermo
     * bloccato. Su Android stock il polling NFC è attivo solo a schermo
     * sbloccato, quindi qui non arriva nulla; su alcuni OEM invece l'activity
     * può essere avviata e deve poter comparire sopra il keyguard.
     */
    private fun showOnLockScreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (isBusy) return

        val carId = parseCarId(intent)
        if (carId == null) {
            toast(getString(R.string.nfc_park_invalid))
            finish()
            return
        }

        val car = knownCarsStore.getKnownCars().firstOrNull { it.carId == carId }
        if (car == null) {
            // Tag sconosciuto: NON salvare "a caso".
            toast(getString(R.string.nfc_park_unknown))
            finish()
            return
        }

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            toast(getString(R.string.nfc_park_permission_missing))
            finish()
            return
        }

        isBusy = true
        val savingMessage = getString(R.string.nfc_park_saving, car.localAlias)
        setContent {
            WhereIsMyCarTheme {
                NfcParkContent(message = savingMessage)
            }
        }

        lifecycleScope.launch {
            try {
                parkCarUseCase.park(car.carId)
                vibrate()
                toast(getString(R.string.msg_position_saved, car.localAlias))
            } catch (e: SecurityException) {
                toast(getString(R.string.nfc_park_permission_missing))
            } catch (e: Exception) {
                toast(getString(R.string.nfc_park_save_failed))
            } finally {
                finish()
            }
        }
    }

    /**
     * Legge il carId dal nuovo record MIME e, per compatibilità, dal vecchio
     * URI `whereismycar://park?car=...`.
     */
    private fun parseCarId(intent: Intent?): String? {
        intent ?: return null

        val uri = intent.data
        if (uri != null && uri.scheme == NfcPayload.SCHEME && uri.host == NfcPayload.HOST_PARK) {
            return uri.getQueryParameter(NfcPayload.PARAM_CAR)?.takeIf { it.isNotBlank() }
        }

        @Suppress("DEPRECATION")
        val messages = intent.getParcelableArrayExtra(NfcAdapter.EXTRA_NDEF_MESSAGES)
            ?: return null
        for (message in messages) {
            if (message !is NdefMessage) continue
            for (record in message.records) {
                if (record.tnf == NdefRecord.TNF_MIME_MEDIA &&
                    String(record.type, Charsets.US_ASCII) == NfcPayload.MIME_TYPE
                ) {
                    return String(record.payload, Charsets.UTF_8).trim().takeIf { it.isNotEmpty() }
                }
            }
        }
        return null
    }

    private fun vibrate() {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        } ?: return
        vibrator.vibrate(VibrationEffect.createOneShot(80, VibrationEffect.DEFAULT_AMPLITUDE))
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
