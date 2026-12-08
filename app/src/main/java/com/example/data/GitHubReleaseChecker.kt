package com.example.data

import com.example.model.AppReleaseInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class GitHubReleaseChecker {

    companion object {
        private const val REPO_OWNER = "neka160925-code"
        private const val REPO_NAME = "TechDiagGL"
        private const val LATEST_RELEASE_API =
            "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/releases/latest"
        const val RELEASES_WEB_URL =
            "https://github.com/$REPO_OWNER/$REPO_NAME/releases"
    }

    suspend fun fetchLatestRelease(): AppReleaseInfo = withContext(Dispatchers.IO) {
        val url = URL(LATEST_RELEASE_API)
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10_000
            readTimeout = 12_000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "TechDiagGL-Android")
        }

        try {
            val statusCode = connection.responseCode
            val stream = if (statusCode in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }
            val bodyText = stream?.bufferedReader()?.use { it.readText() }.orEmpty()

            if (statusCode == 404) {
                throw IllegalStateException(
                    "No se encontraron releases publicados en $REPO_OWNER/$REPO_NAME todavía."
                )
            }
            if (statusCode !in 200..299) {
                throw IllegalStateException(
                    "GitHub respondió con código HTTP $statusCode al consultar actualizaciones."
                )
            }

            val json = JSONObject(bodyText)
            val tagName = json.optString("tag_name").trim()
            if (tagName.isBlank()) {
                throw IllegalStateException("El release remoto no contiene tag_name válido.")
            }
            val releaseName = json.optString("name").ifBlank { tagName }
            val changelog = json.optString("body").ifBlank { "Nueva compilación disponible en GitHub Releases." }
            val releasePageUrl = json.optString("html_url").ifBlank { RELEASES_WEB_URL }
            val publishedAt = json.optString("published_at")

            var apkDownloadUrl: String? = null
            var apkSizeBytes = 0L
            val assets = json.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val name = asset.optString("name")
                    if (name.endsWith(".apk", ignoreCase = true)) {
                        apkDownloadUrl = asset.optString("browser_download_url").takeIf { it.isNotBlank() }
                        apkSizeBytes = asset.optLong("size", 0L)
                        break
                    }
                }
            }

            AppReleaseInfo(
                tagName = tagName,
                releaseName = releaseName,
                changelog = changelog,
                apkDownloadUrl = apkDownloadUrl,
                releasePageUrl = releasePageUrl,
                apkSizeBytes = apkSizeBytes,
                publishedAt = publishedAt
            )
        } finally {
            connection.disconnect()
        }
    }

    fun isNewerVersion(remoteTag: String, localTag: String): Boolean {
        val remoteParts = parseVersionParts(remoteTag)
        val localParts = parseVersionParts(localTag)
        if (remoteParts.isEmpty() || localParts.isEmpty()) {
            return remoteTag.trim().lowercase() != localTag.trim().lowercase()
        }
        val maxLen = maxOf(remoteParts.size, localParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val l = localParts.getOrElse(i) { 0 }
            if (r > l) return true
            if (r < l) return false
        }
        return false
    }

    private fun parseVersionParts(tag: String): List<Int> {
        val cleaned = tag.trim().removePrefix("v").removePrefix("V")
        return Regex("\\d+").findAll(cleaned).mapNotNull { it.value.toIntOrNull() }.toList()
    }
}
