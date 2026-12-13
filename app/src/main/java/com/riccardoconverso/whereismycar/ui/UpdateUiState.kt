package com.riccardoconverso.whereismycar.ui

import com.riccardoconverso.whereismycar.data.update.AppUpdate
import java.io.File

/** Stato del dialogo di aggiornamento mostrato sopra la home. */
sealed interface UpdateUiState {
    data object Hidden : UpdateUiState

    data class Available(
        val update: AppUpdate,
        val downloadState: UpdateDownloadState = UpdateDownloadState.Idle
    ) : UpdateUiState
}

sealed interface UpdateDownloadState {
    data object Idle : UpdateDownloadState

    data class Downloading(val percent: Int?) : UpdateDownloadState

    data class Downloaded(val apkFile: File) : UpdateDownloadState

    /** APK pronto, ma manca il permesso "installa app sconosciute". */
    data class NeedsInstallPermission(val apkFile: File) : UpdateDownloadState

    data class Error(val message: String) : UpdateDownloadState
}
