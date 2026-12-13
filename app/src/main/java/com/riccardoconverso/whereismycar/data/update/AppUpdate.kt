package com.riccardoconverso.whereismycar.data.update

/** Una release GitHub più recente della versione installata. */
data class AppUpdate(
    val versionName: String,
    val downloadUrl: String,
    val sizeBytes: Long,
    val releaseNotes: String?
)
