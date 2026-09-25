package com.riccardoconverso.whereismycar.nfc

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.riccardoconverso.whereismycar.R

/** UI della schermata di scrittura tag NFC. */
@Composable
fun NfcWriteContent(
    carAlias: String?,
    status: NfcWriteStatus,
    onOpenSettings: () -> Unit,
    onCancel: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.widthIn(max = 480.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.nfc_write_title),
                style = MaterialTheme.typography.headlineSmall
            )

            if (carAlias != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.nfc_write_for_car, carAlias),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(Modifier.height(24.dp))

            when (status) {
                NfcWriteStatus.Waiting -> {
                    Text(
                        text = stringResource(R.string.nfc_write_hint),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )
                }

                NfcWriteStatus.Writing -> {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(16.dp))
                    Text(stringResource(R.string.nfc_writing))
                }

                NfcWriteStatus.Success -> {
                    Text(
                        text = stringResource(R.string.nfc_write_success),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                }

                is NfcWriteStatus.Error -> {
                    Text(
                        text = status.message,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.nfc_write_hint),
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                }

                NfcWriteStatus.Unsupported -> {
                    Text(
                        text = stringResource(R.string.nfc_error_unavailable),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )
                }

                NfcWriteStatus.Disabled -> {
                    Text(
                        text = stringResource(R.string.nfc_error_disabled),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = onOpenSettings) {
                        Text(stringResource(R.string.nfc_open_settings))
                    }
                }
            }

            Spacer(Modifier.height(32.dp))
            TextButton(onClick = onCancel) {
                Text(stringResource(R.string.action_close))
            }
        }
    }
}
