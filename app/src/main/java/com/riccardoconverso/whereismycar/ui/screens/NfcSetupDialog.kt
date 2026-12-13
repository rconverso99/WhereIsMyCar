package com.riccardoconverso.whereismycar.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.riccardoconverso.whereismycar.R
import com.riccardoconverso.whereismycar.ui.NfcSetupState

/**
 * Pannello di configurazione delle autorizzazioni di sistema per l'avvio
 * dell'app dal tag NFC. I pulsanti aprono le schermate di sistema; al ritorno
 * `MainActivity.onResume` aggiorna [state] e questo dialogo si aggiorna.
 */
@Composable
fun NfcSetupDialog(
    state: NfcSetupState,
    onOpenLaunchSettings: () -> Unit,
    onRequestBattery: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.nfc_setup_dialog_title)) },
        text = {
            Column {
                Text(
                    text = stringResource(R.string.nfc_setup_dialog_message),
                    style = MaterialTheme.typography.bodySmall
                )

                if (state.launchPreferenceSupported) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = stringResource(
                            if (state.launchPreferenceAllowed) {
                                R.string.nfc_setup_launch_allowed
                            } else {
                                R.string.nfc_setup_launch_missing
                            }
                        ),
                        color = if (state.launchPreferenceAllowed) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.error
                        }
                    )
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(
                        if (state.batteryOptimizationEnabled) {
                            R.string.nfc_setup_battery_missing
                        } else {
                            R.string.nfc_setup_battery_allowed
                        }
                    ),
                    color = if (state.batteryOptimizationEnabled) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                )

                Spacer(Modifier.height(16.dp))

                if (state.needsLaunchPreference) {
                    TextButton(onClick = onOpenLaunchSettings) {
                        Text(stringResource(R.string.nfc_setup_launch))
                    }
                }
                if (state.needsBatteryOptimization) {
                    TextButton(onClick = onRequestBattery) {
                        Text(stringResource(R.string.nfc_setup_battery))
                    }
                }
                TextButton(onClick = onOpenAppSettings) {
                    Text(stringResource(R.string.nfc_setup_app_settings))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.nfc_setup_close))
            }
        }
    )
}
