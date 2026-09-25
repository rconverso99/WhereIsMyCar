package com.riccardoconverso.whereismycar.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.riccardoconverso.whereismycar.R
import com.riccardoconverso.whereismycar.ui.HomeUiState
import com.riccardoconverso.whereismycar.ui.MainViewModel
import com.riccardoconverso.whereismycar.ui.theme.WhereIsMyCarTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Schermata principale: un grande bottone "Ho parcheggiato qui" che salva la
 * posizione GPS corrente dell'auto (step 04, ancora a singola auto).
 */
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: MainViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message.text)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) viewModel.saveParkedHere() else viewModel.onPermissionDenied()
    }

    val onParkClick = {
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (fineGranted) {
            viewModel.saveParkedHere()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        HomeContent(
            uiState = uiState,
            onParkClick = onParkClick,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
private fun HomeContent(
    uiState: HomeUiState,
    onParkClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val savedTimeText = remember(uiState.lastSavedTimestamp) {
        uiState.lastSavedTimestamp?.let { timestamp ->
            SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = uiState.carName
                    ?.let { stringResource(R.string.label_car, it) }
                    ?: stringResource(R.string.msg_initializing),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
            if (savedTimeText != null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.label_last_saved, savedTimeText),
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(Modifier.height(40.dp))

            Button(
                onClick = onParkClick,
                enabled = !uiState.isSaving && !uiState.isInitializing,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
            ) {
                if (uiState.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 3.dp
                    )
                    Spacer(Modifier.width(12.dp))
                }
                Text(
                    text = stringResource(R.string.parked_button),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeContentPreview() {
    WhereIsMyCarTheme {
        HomeContent(
            uiState = HomeUiState(carName = "La mia auto", isInitializing = false),
            onParkClick = {}
        )
    }
}
