package com.example.data

import com.example.model.AppReleaseInfo
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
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
        private const val MAX_REDIRECTS = 6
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

    suspend fun downloadApkToCache(
        apkUrl: String,
        targetFile: File,
        expectedSizeBytes: Long,
        onProgress: (progress: Float, downloadedBytes: Long, totalBytes: Long) -> Unit
    ): File = withContext(Dispatchers.IO) {
        var currentUrl = apkUrl
        var redirects = 0
        var connection: HttpURLConnection? = null

        try {
            var activeConn: HttpURLConnection
            while (true) {
                currentCoroutineContext().ensureActive()
                val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    instanceFollowRedirects = false
                    connectTimeout = 15_000
                    readTimeout = 30_000
                    setRequestProperty("Accept", "application/vnd.android.package-archive, application/octet-stream, */*")
                    setRequestProperty("User-Agent", "TechDiagGL-Android")
                }
                connection = conn
                val code = conn.responseCode
                if (code == HttpURLConnection.HTTP_MOVED_TEMP ||
                    code == HttpURLConnection.HTTP_MOVED_PERM ||
                    code == HttpURLConnection.HTTP_SEE_OTHER ||
                    code == 307 ||
                    code == 308
                ) {
                    val location = conn.getHeaderField("Location")
                        ?: throw IllegalStateException("Redirección HTTP $code sin cabecera Location.")
                    val resolved = URL(URL(currentUrl), location).toString()
                    conn.disconnect()
                    connection = null
                    redirects++
                    if (redirects > MAX_REDIRECTS) {
                        throw IllegalStateException("Demasiadas redirecciones al descargar el APK.")
                    }
                    currentUrl = resolved
                    continue
                }
                if (code !in 200..299) {
                    throw IllegalStateException("Error HTTP $code al descargar el APK desde GitHub.")
                }
                activeConn = conn
                break
            }

            val headerLength = activeConn.contentLengthLong
            val totalBytes = when {
                headerLength > 0L -> headerLength
                expectedSizeBytes > 0L -> expectedSizeBytes
                else -> -1L
            }

            targetFile.parentFile?.mkdirs()
            val tempFile = File(targetFile.parentFile, "${targetFile.name}.part")
            if (tempFile.exists()) tempFile.delete()
            if (targetFile.exists()) targetFile.delete()

            var downloaded = 0L
            var lastEmitTime = 0L
            activeConn.inputStream.use { input ->
                FileOutputStream(tempFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val read = input.read(buffer)
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                        downloaded += read

                        val now = System.currentTimeMillis()
                        if (now - lastEmitTime >= 80L) {
                            lastEmitTime = now
                            val ratio = if (totalBytes > 0L) {
                                (downloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 0.99f)
                            } else {
                                0f
                            }
                            onProgress(ratio, downloaded, totalBytes)
                        }
                    }
                    output.flush()
                }
            }

            if (downloaded <= 0L) {
                throw IllegalStateException("El archivo APK descargado está vacío (0 bytes).")
            }
            if (!tempFile.renameTo(targetFile)) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }
            val finalTotal = if (totalBytes > 0L) totalBytes else downloaded
            onProgress(1.0f, downloaded, finalTotal)
            targetFile
        } finally {
            connection?.disconnect()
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
