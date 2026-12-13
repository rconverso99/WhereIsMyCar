package com.riccardoconverso.whereismycar

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.riccardoconverso.whereismycar.ui.MainViewModel
import com.riccardoconverso.whereismycar.ui.screens.HomeScreen
import com.riccardoconverso.whereismycar.ui.theme.WhereIsMyCarTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleDeepLink(intent)
        setContent {
            WhereIsMyCarTheme {
                HomeScreen(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Controllo aggiornamenti all'apertura (throttled nel ViewModel; no-op in debug).
        viewModel.checkForUpdates()
        // Rilegge lo stato delle autorizzazioni NFC al ritorno dalle impostazioni.
        viewModel.refreshNfcSetup()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleDeepLink(intent)
    }

    /** Gestisce l'apertura di un link di condivisione `whereismycar://join?...`. */
    private fun handleDeepLink(intent: Intent?) {
        val data = intent?.data ?: return
        viewModel.onDeepLink(data)
    }
}
