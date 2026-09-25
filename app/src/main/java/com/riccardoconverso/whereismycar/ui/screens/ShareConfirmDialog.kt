package com.riccardoconverso.whereismycar.ui.screens

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.riccardoconverso.whereismycar.R

/**
 * Dialog di conferma mostrato quando si apre un link di condivisione:
 * "Vuoi aggiungere l'auto '{name}'?".
 */
@Composable
fun ShareConfirmDialog(
    name: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val displayName = name.ifBlank { stringResource(R.string.unknown_car_name) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.share_confirm_title)) },
        text = { Text(stringResource(R.string.share_confirm_message, displayName)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.action_add))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}
