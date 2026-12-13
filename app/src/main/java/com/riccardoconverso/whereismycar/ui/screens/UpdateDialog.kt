package com.riccardoconverso.whereismycar.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.riccardoconverso.whereismycar.R
import com.riccardoconverso.whereismycar.ui.UpdateDownloadState
import com.riccardoconverso.whereismycar.ui.UpdateUiState

/** Dialogo che propone il download e l'installazione di una nuova release. */
@Composable
fun UpdateDialog(
    state: UpdateUiState.Available,
    onDownload: () -> Unit,
    onInstall: () -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    val update = state.update
    val downloadState = state.downloadState

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.update_available_title)) },
        text = {
            Column {
                Text(stringResource(R.string.update_available_message, update.versionName))

                update.releaseNotes?.let { notes ->
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.update_release_notes),
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = notes,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier
                            .heightIn(max = 180.dp)
                            .verticalScroll(rememberScrollState())
                    )
                }

                Spacer(Modifier.height(16.dp))

                when (downloadState) {
                    UpdateDownloadState.Idle -> Unit

                    is UpdateDownloadState.Downloading -> {
                        val percent = downloadState.percent
                        if (percent != null) {
                            LinearProgressIndicator(
                                progress = { percent / 100f },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(stringResource(R.string.update_downloading, percent))
                        } else {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(8.dp))
                            Text(stringResource(R.string.update_downloading_unknown))
                        }
                    }

                    is UpdateDownloadState.Downloaded -> {
                        Text(
                            text = stringResource(R.string.update_downloaded),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.update_install_hint),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    is UpdateDownloadState.NeedsInstallPermission -> {
                        Text(
                            text = stringResource(R.string.update_permission_message),
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    is UpdateDownloadState.Error -> {
                        Text(
                            text = downloadState.message,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        },
        confirmButton = {
            when (downloadState) {
                UpdateDownloadState.Idle -> {
                    TextButton(onClick = onDownload) {
                        Text(stringResource(R.string.update_download))
                    }
                }

                is UpdateDownloadState.Downloading -> Unit

                is UpdateDownloadState.Downloaded,
                is UpdateDownloadState.NeedsInstallPermission -> {
                    TextButton(onClick = onInstall) {
                        Text(stringResource(R.string.update_install))
                    }
                }

                is UpdateDownloadState.Error -> {
                    TextButton(onClick = onRetry) {
                        Text(stringResource(R.string.update_retry))
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    stringResource(
                        if (downloadState is UpdateDownloadState.Downloading) {
                            R.string.action_cancel
                        } else {
                            R.string.update_later
                        }
                    )
                )
            }
        }
    )
}
