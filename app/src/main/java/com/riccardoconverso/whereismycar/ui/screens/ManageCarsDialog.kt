package com.riccardoconverso.whereismycar.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.riccardoconverso.whereismycar.R
import com.riccardoconverso.whereismycar.data.local.KnownCar

/**
 * Dialog "Gestisci auto": elenca le auto conosciute e permette di rinominare
 * l'alias locale, rimuoverle (solo in locale) o aggiungerne una nuova.
 */
@Composable
fun ManageCarsDialog(
    cars: List<KnownCar>,
    onAddCar: () -> Unit,
    onRemoveCar: (String) -> Unit,
    onRenameCar: (String, String) -> Unit,
    onShareCar: (KnownCar) -> Unit,
    onWriteNfcTag: (KnownCar) -> Unit,
    onDismiss: () -> Unit
) {
    var renamingCar by remember { mutableStateOf<KnownCar?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.manage_cars_title)) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                cars.forEachIndexed { index, car ->
                    if (index > 0) HorizontalDivider(Modifier.padding(vertical = 4.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = car.localAlias,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = { onShareCar(car) }) {
                                Text(stringResource(R.string.action_share))
                            }
                            TextButton(onClick = { onWriteNfcTag(car) }) {
                                Text(stringResource(R.string.action_write_nfc))
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = { renamingCar = car }) {
                                Text(stringResource(R.string.action_rename))
                            }
                            TextButton(
                                onClick = { onRemoveCar(car.carId) },
                                enabled = cars.size > 1
                            ) {
                                Text(stringResource(R.string.action_remove))
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
                TextButton(onClick = onAddCar) {
                    Text(stringResource(R.string.action_add_car))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_close))
            }
        }
    )

    renamingCar?.let { car ->
        RenameCarDialog(
            car = car,
            onConfirm = { newAlias ->
                onRenameCar(car.carId, newAlias)
                renamingCar = null
            },
            onDismiss = { renamingCar = null }
        )
    }
}

@Composable
private fun RenameCarDialog(
    car: KnownCar,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var text by remember { mutableStateOf(car.localAlias) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.rename_car_title)) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                label = { Text(stringResource(R.string.label_alias)) }
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(text) },
                enabled = text.isNotBlank()
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}
