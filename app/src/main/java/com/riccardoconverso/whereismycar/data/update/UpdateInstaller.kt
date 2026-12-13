package com.riccardoconverso.whereismycar.data.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.core.content.pm.PackageInfoCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import kotlin.coroutines.coroutineContext

/** L'APK scaricato non è valido, non è più recente o non è firmato con la stessa chiave. */
class InvalidApkException : Exception("APK di aggiornamento non valido")

enum class InstallResult {
    STARTED,
    NEEDS_PERMISSION,
    FAILED
}

/**
 * Scarica l'APK di una release, ne verifica l'autenticità e lancia il package
 * installer di Android.
 *
 * La verifica della firma è obbligatoria: un APK scaricato dalla rete non va
 * mai installato senza controllare che il package name e il certificato di
 * firma coincidano con quelli dell'app installata.
 */
class UpdateInstaller(private val context: Context) {

    /**
     * Scarica [update] nella cache privata dell'app. [onProgress] riceve una
     * percentuale 0..100 quando la dimensione totale è nota.
     */
    suspend fun download(update: AppUpdate, onProgress: (Int) -> Unit): File =
        withContext(Dispatchers.IO) {
            val directory = File(context.cacheDir, "updates").apply { mkdirs() }
            directory.listFiles()?.forEach { it.delete() }

            val fileName = "WhereIsMyCar-${update.versionName}.apk"
            val target = File(directory, fileName)
            val partial = File(directory, "$fileName.part")

            val connection = (URL(update.downloadUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 20_000
                readTimeout = 30_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "WhereIsMyCar-Android")
            }

            try {
                val responseCode = connection.responseCode
                if (responseCode !in 200..299) throw IOException("HTTP $responseCode")

                val totalBytes = connection.contentLengthLong
                    .takeIf { it > 0 }
                    ?: update.sizeBytes.takeIf { it > 0 }

                connection.inputStream.use { input ->
                    partial.outputStream().use { output ->
                        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                        var downloaded = 0L
                        var lastProgress = -1

                        while (true) {
                            coroutineContext.ensureActive()
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloaded += read

                            if (totalBytes != null) {
                                val progress = ((downloaded * 100) / totalBytes)
                                    .toInt()
                                    .coerceIn(0, 100)
                                if (progress != lastProgress) {
                                    lastProgress = progress
                                    onProgress(progress)
                                }
                            }
                        }
                    }
                }

                if (!partial.renameTo(target)) {
                    partial.copyTo(target, overwrite = true)
                    partial.delete()
                }
                onProgress(100)

                if (!isValidUpdate(target)) {
                    target.delete()
                    throw InvalidApkException()
                }
                target
            } catch (e: Exception) {
                partial.delete()
                target.delete()
                throw e
            } finally {
                connection.disconnect()
            }
        }

    /**
     * Controlla package name, versionCode e certificato di firma dell'APK
     * scaricato rispetto all'app installata.
     */
    internal fun isValidUpdate(apk: File): Boolean {
        val packageManager = context.packageManager
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            PackageManager.GET_SIGNING_CERTIFICATES
        } else {
            @Suppress("DEPRECATION")
            PackageManager.GET_SIGNATURES
        }

        val archive = packageManager.getPackageArchiveInfo(apk.absolutePath, flags) ?: return false
        if (archive.packageName != context.packageName) return false

        val installed = try {
            @Suppress("DEPRECATION")
            packageManager.getPackageInfo(context.packageName, flags)
        } catch (e: PackageManager.NameNotFoundException) {
            return false
        }

        if (PackageInfoCompat.getLongVersionCode(archive) <=
            PackageInfoCompat.getLongVersionCode(installed)
        ) {
            return false
        }

        val archiveSigners = signerHashes(archive)
        val installedSigners = signerHashes(installed)
        return archiveSigners.isNotEmpty() && archiveSigners == installedSigners
    }

    fun install(apk: File): InstallResult {
        if (!apk.exists()) return InstallResult.FAILED
        if (!context.packageManager.canRequestPackageInstalls()) {
            return InstallResult.NEEDS_PERMISSION
        }

        return try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apk
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            InstallResult.STARTED
        } catch (e: Exception) {
            InstallResult.FAILED
        }
    }

    /** Apre la schermata di sistema per consentire l'installazione da questa app. */
    fun openInstallPermissionSettings() {
        val withPackage = Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        val opened = runCatching {
            context.startActivity(withPackage)
            true
        }.getOrDefault(false)

        if (!opened) {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        }
    }

    private fun signerHashes(info: PackageInfo): Set<String> {
        val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            info.signingInfo?.apkContentsSigners ?: return emptySet()
        } else {
            @Suppress("DEPRECATION")
            info.signatures ?: return emptySet()
        }

        return signatures.mapTo(mutableSetOf()) { signature ->
            MessageDigest.getInstance("SHA-256")
                .digest(signature.toByteArray())
                .joinToString("") { byte -> "%02x".format(byte) }
        }
    }
}
