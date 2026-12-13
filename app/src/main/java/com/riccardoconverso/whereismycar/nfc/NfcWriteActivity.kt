package com.riccardoconverso.whereismycar.nfc

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.nfc.NdefMessage
import android.nfc.NdefRecord
import android.nfc.NfcAdapter
import android.nfc.NfcManager
import android.nfc.Tag
import android.nfc.tech.Ndef
import android.nfc.tech.NdefFormatable
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.riccardoconverso.whereismycar.R
import com.riccardoconverso.whereismycar.data.local.KnownCar
import com.riccardoconverso.whereismycar.ui.theme.WhereIsMyCarTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Stato della schermata di scrittura del tag NFC. */
sealed interface NfcWriteStatus {
    data object Waiting : NfcWriteStatus
    data object Writing : NfcWriteStatus
    data object Success : NfcWriteStatus
    data class Error(val message: String) : NfcWriteStatus
    data object Unsupported : NfcWriteStatus
    data object Disabled : NfcWriteStatus
}

/**
 * Schermata che programma un tag NFC associandolo a un'auto.
 *
 * Usa `NfcAdapter.enableReaderMode` per intercettare il tag avvicinato e
 * scrive un record NDEF di tipo URI `whereismycar://park?car={carId}`
 * (lo stesso schema che verrà intercettato nello step 10).
 */
class NfcWriteActivity : ComponentActivity(), NfcAdapter.ReaderCallback {

    private var nfcAdapter: NfcAdapter? = null
    private var carId: String? = null

    private var status by mutableStateOf<NfcWriteStatus>(NfcWriteStatus.Waiting)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        carId = intent.getStringExtra(EXTRA_CAR_ID)
        val carAlias = intent.getStringExtra(EXTRA_CAR_ALIAS)
        if (carId == null) {
            finish()
            return
        }

        nfcAdapter = getSystemService(NfcManager::class.java)?.defaultAdapter
        status = when {
            nfcAdapter == null -> NfcWriteStatus.Unsupported
            nfcAdapter?.isEnabled != true -> NfcWriteStatus.Disabled
            else -> NfcWriteStatus.Waiting
        }

        setContent {
            WhereIsMyCarTheme {
                NfcWriteContent(
                    carAlias = carAlias,
                    status = status,
                    onOpenSettings = { startActivity(Intent(Settings.ACTION_NFC_SETTINGS)) },
                    onCancel = { finish() }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val adapter = nfcAdapter ?: return
        if (status is NfcWriteStatus.Unsupported) return
        if (!adapter.isEnabled) {
            status = NfcWriteStatus.Disabled
            return
        }
        // Se si torna dalla schermata impostazioni dopo aver attivato l'NFC,
        // riparte in attesa (ma non se la scrittura è appena riuscita).
        if (status !is NfcWriteStatus.Success) {
            status = NfcWriteStatus.Waiting
        }
        adapter.enableReaderMode(this, this, READER_FLAGS, null)
    }

    override fun onPause() {
        super.onPause()
        nfcAdapter?.disableReaderMode(this)
    }

    /** Chiamata su un thread binder: la scrittura NDEF è bloccante. */
    override fun onTagDiscovered(tag: Tag) {
        runOnUiThread { status = NfcWriteStatus.Writing }
        val error = writeTag(tag)
        runOnUiThread {
            if (error == null) {
                status = NfcWriteStatus.Success
                Toast.makeText(this, getString(R.string.nfc_write_success), Toast.LENGTH_SHORT).show()
                lifecycleScope.launch {
                    delay(1200)
                    finish()
                }
            } else {
                status = NfcWriteStatus.Error(error)
            }
        }
    }

    /** Scrive il record NDEF sul tag. Restituisce `null` se ok, altrimenti il messaggio d'errore. */
    private fun writeTag(tag: Tag): String? {
        val id = carId ?: return getString(R.string.nfc_error_write_failed)

        // Record MIME: evita il dispatcher dei link di Android 17. L'AAR
        // aggiunge un'associazione esplicita al package come fallback.
        val payload = NdefRecord(
            NdefRecord.TNF_MIME_MEDIA,
            NfcPayload.MIME_TYPE.toByteArray(Charsets.US_ASCII),
            ByteArray(0),
            id.toByteArray(Charsets.UTF_8)
        )
        val message = NdefMessage(
            arrayOf(
                payload,
                NdefRecord.createApplicationRecord(packageName)
            )
        )
        return try {
            val ndef = Ndef.get(tag)
            if (ndef != null) {
                if (!ndef.isWritable) return getString(R.string.nfc_error_read_only)
                ndef.connect()
                try {
                    ndef.writeNdefMessage(message)
                } finally {
                    ndef.close()
                }
            } else {
                // Tag non ancora formattato NDEF: lo formattiamo con il messaggio.
                val formatable = NdefFormatable.get(tag)
                    ?: return getString(R.string.nfc_error_unsupported_tag)
                formatable.connect()
                try {
                    formatable.format(message)
                } finally {
                    formatable.close()
                }
            }
            null
        } catch (e: Exception) {
            // Tag rimosso troppo presto, IOException, FormatException, TagLostException…
            getString(R.string.nfc_error_write_failed)
        }
    }

    companion object {
        private const val EXTRA_CAR_ID = "extra_car_id"
        private const val EXTRA_CAR_ALIAS = "extra_car_alias"

        // NON aggiungere FLAG_READER_SKIP_NDEF_CHECK: salta il controllo NDEF e
        // rimuove le tecnologie Ndef/NdefFormatable dal Tag consegnato a
        // onTagDiscovered, facendo fallire la scrittura anche su tag validi
        // (es. NTAG213) con "Tag non compatibile (non supporta NDEF)".
        private const val READER_FLAGS = NfcAdapter.FLAG_READER_NFC_A or
            NfcAdapter.FLAG_READER_NFC_B or
            NfcAdapter.FLAG_READER_NFC_F or
            NfcAdapter.FLAG_READER_NFC_V

        fun start(context: Context, car: KnownCar) {
            val intent = Intent(context, NfcWriteActivity::class.java).apply {
                putExtra(EXTRA_CAR_ID, car.carId)
                putExtra(EXTRA_CAR_ALIAS, car.localAlias)
                if (context !is Activity) {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
            context.startActivity(intent)
        }
    }
}
