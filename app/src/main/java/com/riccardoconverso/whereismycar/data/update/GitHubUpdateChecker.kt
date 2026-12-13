package com.riccardoconverso.whereismycar.data.update

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Controlla l'ultima release pubblicata su GitHub e la confronta con la
 * versione installata.
 *
 * Il repository deve essere **pubblico**: l'API GitHub viene chiamata senza
 * credenziali (nessun token nell'APK). In caso di errore di rete, rate limit
 * o risposta non valida il controllo è silenzioso e restituisce `null`.
 */
class GitHubUpdateChecker(
    private val owner: String = DEFAULT_OWNER,
    private val repo: String = DEFAULT_REPO
) {

    suspend fun checkForUpdate(currentVersionName: String): AppUpdate? =
        withContext(Dispatchers.IO) {
            val body = fetchLatestRelease()
            if (body != null) {
                parseRelease(body, currentVersionName)
            } else {
                // L'API GitHub ha un limite di 60 richieste/ora per IP: in caso
                // di rate limit usa il redirect pubblico /releases/latest, che
                // non passa dall'API. Richiede la convenzione di nome
                // WhereIsMyCar-<versione>.apk (vedi README).
                fetchLatestFromRedirect(currentVersionName)
            }
        }

    private fun fetchLatestRelease(): String? {
        val connection = try {
            (URL("https://api.github.com/repos/$owner/$repo/releases/latest")
                .openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 15_000
                requestMethod = "GET"
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "WhereIsMyCar-Android")
                setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
            }
        } catch (e: Exception) {
            return null
        }

        return try {
            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                connection.inputStream.bufferedReader().use { it.readText() }
            } else {
                null
            }
        } catch (e: Exception) {
            null
        } finally {
            connection.disconnect()
        }
    }

    /**
     * Fallback senza API: segue il redirect di `releases/latest` e ricostruisce
     * l'URL dell'APK usando la convenzione di nome del progetto.
     */
    private fun fetchLatestFromRedirect(currentVersionName: String): AppUpdate? {
        val connection = try {
            // Il parametro evita che la CDN di GitHub serva un redirect
            // "latest" in cache verso una release precedente.
            (URL("https://github.com/$owner/$repo/releases/latest?ts=${System.currentTimeMillis()}")
                .openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 15_000
                instanceFollowRedirects = false
                requestMethod = "GET"
                setRequestProperty("User-Agent", "WhereIsMyCar-Android")
            }
        } catch (e: Exception) {
            return null
        }

        return try {
            if (connection.responseCode !in 300..399) return null
            val location = connection.getHeaderField("Location") ?: return null
            val tag = location.substringAfter("/tag/", "")
                .trimEnd('/')
                .takeIf { it.isNotBlank() }
                ?: return null
            if (!isNewerVersion(tag, currentVersionName)) return null

            val version = tag.removePrefix("v").removePrefix("V")
            AppUpdate(
                versionName = version,
                downloadUrl = "https://github.com/$owner/$repo/releases/download/$tag/WhereIsMyCar-$version.apk",
                sizeBytes = 0,
                releaseNotes = null
            )
        } catch (e: Exception) {
            null
        } finally {
            connection.disconnect()
        }
    }

    companion object {
        const val DEFAULT_OWNER = "rconverso99"
        const val DEFAULT_REPO = "WhereIsMyCar"

        /**
         * Estrae l'APK da una risposta JSON di `releases/latest`.
         * Restituisce `null` se la release non è più recente, è una bozza o
         * un prerelease, oppure non contiene un asset `.apk`.
         */
        internal fun parseRelease(json: String, currentVersionName: String): AppUpdate? {
            val release = runCatching { JSONObject(json) }.getOrNull() ?: return null
            if (release.optBoolean("draft") || release.optBoolean("prerelease")) return null

            val tag = release.optString("tag_name").trim()
            if (tag.isEmpty() || !isNewerVersion(tag, currentVersionName)) return null

            val assets = release.optJSONArray("assets") ?: return null
            var apkUrl: String? = null
            var apkSize = 0L
            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                val name = asset.optString("name")
                val url = asset.optString("browser_download_url")
                if (name.endsWith(".apk", ignoreCase = true) && url.isNotBlank()) {
                    apkUrl = url
                    apkSize = asset.optLong("size")
                    break
                }
            }

            return AppUpdate(
                versionName = tag.removePrefix("v").removePrefix("V"),
                downloadUrl = apkUrl ?: return null,
                sizeBytes = apkSize,
                releaseNotes = release.optString("body").trim().takeIf { it.isNotEmpty() }
            )
        }

        /**
         * Confronto semver minimale, sufficiente per i tag `vX.Y.Z` del
         * progetto. Ignora suffissi (`-rc1`, `+build`) e tollera un numero
         * diverso di componenti (`1.2` == `1.2.0`).
         */
        internal fun isNewerVersion(remoteVersion: String, currentVersion: String): Boolean {
            val remote = parseVersion(remoteVersion)
            val current = parseVersion(currentVersion)
            if (remote.isEmpty() || current.isEmpty()) return false

            for (i in 0 until maxOf(remote.size, current.size)) {
                val remotePart = remote.getOrElse(i) { 0 }
                val currentPart = current.getOrElse(i) { 0 }
                if (remotePart != currentPart) return remotePart > currentPart
            }
            return false
        }

        private fun parseVersion(value: String): List<Int> {
            val core = value.trim()
                .removePrefix("v")
                .removePrefix("V")
                .substringBefore('-')
                .substringBefore('+')
            if (core.isEmpty()) return emptyList()

            return core.split('.').map { part ->
                part.toIntOrNull() ?: return emptyList()
            }
        }
    }
}
