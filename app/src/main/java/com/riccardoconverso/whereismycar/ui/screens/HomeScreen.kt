package com.riccardoconverso.whereismycar.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.riccardoconverso.whereismycar.R
import com.riccardoconverso.whereismycar.data.CarPosition
import com.riccardoconverso.whereismycar.data.local.KnownCar
import com.riccardoconverso.whereismycar.nfc.NfcSystemSettings
import com.riccardoconverso.whereismycar.nfc.NfcWriteActivity
import com.riccardoconverso.whereismycar.ui.HomeUiState
import com.riccardoconverso.whereismycar.ui.MainViewModel
import com.riccardoconverso.whereismycar.ui.MapsLauncher
import com.riccardoconverso.whereismycar.ui.NfcSetupState
import com.riccardoconverso.whereismycar.ui.ShareLauncher
import com.riccardoconverso.whereismycar.ui.UpdateUiState
import com.riccardoconverso.whereismycar.ui.theme.WhereIsMyCarTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Schermata principale: selettore auto, bottone "Ho parcheggiato qui" e, sotto,
 * la posizione salvata dell'auto selezionata (letta in tempo reale da Firestore)
 * con "Portami qui".
 */
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: MainViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val updateState by viewModel.updateState.collectAsStateWithLifecycle()
    val nfcSetupState by viewModel.nfcSetupState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    var showManageCars by remember { mutableStateOf(false) }
    var showNfcSetup by remember { mutableStateOf(false) }

    LaunchedEffect(nfcSetupState.needsAttention) {
        if (!nfcSetupState.needsAttention) showNfcSetup = false
    }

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

    val coroutineScope = rememberCoroutineScope()
    val onOpenMaps = { position: CarPosition ->
        val opened = MapsLauncher.open(
            context,
            position.lat,
            position.lng,
            uiState.selectedCar?.localAlias ?: "Auto"
        )
        if (!opened) {
            coroutineScope.launch {
                snackbarHostState.showSnackbar(context.getString(R.string.error_no_maps_app))
            }
        }
    }

    if (showManageCars) {
        ManageCarsDialog(
            cars = uiState.knownCars,
            onAddCar = { viewModel.addCar() },
            onRemoveCar = { viewModel.removeCar(it) },
            onRenameCar = { carId, alias -> viewModel.renameCar(carId, alias) },
            onShareCar = { ShareLauncher.share(context, it) },
            onWriteNfcTag = { NfcWriteActivity.start(context, it) },
            onDismiss = { showManageCars = false }
        )
    }

    uiState.pendingShare?.let { request ->
        ShareConfirmDialog(
            name = request.name,
            onConfirm = { viewModel.confirmShare() },
            onDismiss = { viewModel.dismissShare() }
        )
    }

    (updateState as? UpdateUiState.Available)?.let { update ->
        UpdateDialog(
            state = update,
            onDownload = { viewModel.downloadUpdate() },
            onInstall = { viewModel.installDownloadedUpdate() },
            onRetry = { viewModel.downloadUpdate() },
            onDismiss = { viewModel.dismissUpdate() }
        )
    }

    if (showNfcSetup) {
        NfcSetupDialog(
            state = nfcSetupState,
            onOpenLaunchSettings = { NfcSystemSettings.openTagLaunchSettings(context) },
            onRequestBattery = { NfcSystemSettings.requestIgnoreBatteryOptimizations(context) },
            onOpenAppSettings = { NfcSystemSettings.openAppSettings(context) },
            onDismiss = { showNfcSetup = false }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        HomeContent(
            uiState = uiState,
            nfcSetupState = nfcSetupState,
            onNfcSetup = { showNfcSetup = true },
            onParkClick = onParkClick,
            onOpenMaps = onOpenMaps,
            onSelectCar = { viewModel.selectCar(it) },
            onManageCars = { showManageCars = true },
            onRetry = { viewModel.retryInitialize() },
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
private fun HomeContent(
    uiState: HomeUiState,
    nfcSetupState: NfcSetupState,
    onNfcSetup: () -> Unit,
    onParkClick: () -> Unit,
    onOpenMaps: (CarPosition) -> Unit,
    onSelectCar: (String) -> Unit,
    onManageCars: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(32.dp))

        if (uiState.knownCars.isNotEmpty()) {
            CarSelector(
                cars = uiState.knownCars,
                selectedCarId = uiState.selectedCarId,
                onSelect = onSelectCar,
                onManage = onManageCars,
                onNfcSetup = onNfcSetup
            )
            Spacer(Modifier.height(24.dp))
        }

        if (nfcSetupState.needsAttention) {
            NfcSetupCard(onConfigure = onNfcSetup)
            Spacer(Modifier.height(16.dp))
        }

        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(Modifier.height(8.dp))
        val initializationFailed = !uiState.isInitializing && uiState.selectedCar == null
        Text(
            text = uiState.selectedCar?.localAlias
                ?: if (initializationFailed) {
                    stringResource(R.string.error_no_connection)
                } else {
                    stringResource(R.string.msg_initializing)
                },
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = if (initializationFailed) {
                MaterialTheme.colorScheme.error
            } else {
                Color.Unspecified
            }
        )

        if (initializationFailed) {
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = onRetry) {
                Text(stringResource(R.string.action_retry))
            }
        }

        Spacer(Modifier.height(40.dp))

        Button(
            onClick = onParkClick,
            enabled = !uiState.isSaving && !uiState.isInitializing && uiState.selectedCar != null,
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

        Spacer(Modifier.height(32.dp))

        PositionSection(
            position = uiState.lastPosition,
            address = uiState.address,
            onOpenMaps = onOpenMaps
        )
    }
}

@Composable
private fun CarSelector(
    cars: List<KnownCar>,
    selectedCarId: String?,
    onSelect: (String) -> Unit,
    onManage: () -> Unit,
    onNfcSetup: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically
    ) {
        cars.forEach { car ->
            FilterChip(
                selected = car.carId == selectedCarId,
                onClick = { onSelect(car.carId) },
                label = { Text(car.localAlias) },
                modifier = Modifier.padding(end = 8.dp)
            )
        }
        AssistChip(
            onClick = onManage,
            label = { Text(stringResource(R.string.manage_cars)) }
        )
        AssistChip(
            onClick = onNfcSetup,
            label = { Text(stringResource(R.string.nfc_setup_chip)) },
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}

@Composable
private fun NfcSetupCard(onConfigure: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.nfc_setup_card_title),
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.nfc_setup_card_message),
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(8.dp))
            TextButton(
                onClick = onConfigure,
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(stringResource(R.string.nfc_setup_config))
            }
        }
    }
}

@Composable
private fun PositionSection(
    position: CarPosition?,
    address: String?,
    onOpenMaps: (CarPosition) -> Unit
) {
    if (position == null) {
        Text(
            text = stringResource(R.string.label_no_position),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
        return
    }

    val parkedTime = remember(position.timestamp) { formatParkedTime(position.timestamp) }
    val parkedText = if (parkedTime.isToday) {
        stringResource(R.string.label_parked_at_time, parkedTime.time)
    } else {
        stringResource(R.string.label_parked_at_datetime, parkedTime.date, parkedTime.time)
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = parkedText,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = address
                    ?: stringResource(R.string.label_coordinates, position.lat, position.lng),
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(16.dp))
            OutlinedButton(
                onClick = { onOpenMaps(position) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.button_take_me_there))
            }
        }
    }
}

private data class ParkedTime(val isToday: Boolean, val date: String, val time: String)

private fun formatParkedTime(timestamp: Long): ParkedTime {
    val saved = Calendar.getInstance().apply { timeInMillis = timestamp }
    val now = Calendar.getInstance()
    val isToday = saved.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
        saved.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR)
    val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))
    val date = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(timestamp))
    return ParkedTime(isToday = isToday, date = date, time = time)
}

@Preview(showBackground = true)
@Composable
private fun HomeContentPreview() {
    WhereIsMyCarTheme {
        HomeContent(
            uiState = HomeUiState(
                knownCars = listOf(
                    KnownCar("id-1", "La mia auto"),
                    KnownCar("id-2", "Auto 2")
                ),
                selectedCarId = "id-1",
                isInitializing = false,
                lastPosition = CarPosition(45.4642, 9.1900, System.currentTimeMillis(), 5.0),
                address = "Piazza del Duomo, Milano"
            ),
            nfcSetupState = NfcSetupState(),
            onNfcSetup = {},
            onParkClick = {},
            onOpenMaps = {},
            onSelectCar = {},
            onManageCars = {},
            onRetry = {}
        )
    }
}
