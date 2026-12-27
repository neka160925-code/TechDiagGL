package com.example.ai

import android.graphics.Bitmap
import android.util.Base64
import com.example.BuildConfig
import com.example.data.WorkshopDataStore
import com.example.model.GroundingSource
import java.io.BufferedReader
import java.io.ByteArrayOutputStream
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.ConnectException
import java.net.HttpURLConnection
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException
import java.nio.charset.StandardCharsets
import javax.net.ssl.SSLException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

const val GEMINI_FREE_MODEL = "gemini-3.5-flash-lite"
const val GEMINI_API_VERSION = "v1beta"
const val MISSING_API_KEY_MESSAGE = "Falta configurar tu API Key gratuita de Gemini en Ajustes"

enum class ApiKeySource {
    USER_SETTINGS,
    BUILD_CONFIG,
    NONE
}

data class ResolvedApiKey(
    val key: String,
    val source: ApiKeySource
) {
    val isConfigured: Boolean get() = key.isNotEmpty()
}

class GeminiApiException(
    override val message: String,
    val requiresSettingsKey: Boolean = false,
    val httpCode: Int? = null,
    val isQuotaOrTransient: Boolean = false,
    val isSearchToolRejection: Boolean = false,
    cause: Throwable? = null
) : Exception(message, cause)

data class GeminiStreamChunk(
    val textDelta: String,
    val groundingSources: List<GroundingSource>,
    val searchSuggestionsHtml: String?
)

object GeminiRestClient {

    private const val BASE_URL = "https://generativelanguage.googleapis.com/$GEMINI_API_VERSION/models"

    /**
     * Prioridad de clave:
     * 1) Clave editable guardada por el usuario en Ajustes (DataStore)
     * 2) BuildConfig.GEMINI_API_KEY (si fue inyectada en build / Secrets)
     * Ambas pasan por limpieza estricta (.trim() y eliminación de espacios/saltos de línea ocultos).
     */
    fun resolveEffectiveApiKey(userSettingsKey: String): ResolvedApiKey {
        val cleanedUserKey = WorkshopDataStore.sanitizeApiKey(userSettingsKey)
        if (cleanedUserKey.isNotEmpty()) {
            return ResolvedApiKey(cleanedUserKey, ApiKeySource.USER_SETTINGS)
        }
        val cleanedBuildKey = WorkshopDataStore.sanitizeApiKey(readBuildConfigGeminiKey())
        if (cleanedBuildKey.isNotEmpty()) {
            return ResolvedApiKey(cleanedBuildKey, ApiKeySource.BUILD_CONFIG)
        }
        return ResolvedApiKey("", ApiKeySource.NONE)
    }

    fun readBuildConfigGeminiKey(): String {
        return runCatching { BuildConfig.GEMINI_API_KEY }.getOrDefault("")
    }

    fun requiresApiKeySettingsAction(errorMessage: String?): Boolean {
        val msg = errorMessage.orEmpty()
        if (msg.isBlank()) return false
        return msg.contains("Falta configurar tu API Key", ignoreCase = true) ||
            msg.contains("Clave inválida", ignoreCase = true) ||
            msg.contains("API Key", ignoreCase = true)
    }

    fun buildTextPart(text: String): JSONObject = JSONObject().put("text", text)

    fun buildImagePart(bitmap: Bitmap, jpegQuality: Int = 84): JSONObject {
        val baos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, jpegQuality, baos)
        val base64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
        return JSONObject().put(
            "inline_data",
            JSONObject()
                .put("mime_type", "image/jpeg")
                .put("data", base64)
        )
    }

    fun buildContent(role: String, vararg parts: JSONObject): JSONObject {
        val partsArray = JSONArray()
        parts.forEach { partsArray.put(it) }
        return JSONObject()
            .put("role", role)
            .put("parts", partsArray)
    }

    fun buildRequestBody(
        contents: List<JSONObject>,
        systemInstructionText: String? = null,
        responseMimeType: String? = null,
        responseSchema: JSONObject? = null,
        maxOutputTokens: Int? = null,
        enableGoogleSearch: Boolean = false
    ): JSONObject {
        val root = JSONObject()

        if (!systemInstructionText.isNullOrBlank()) {
            root.put(
                "system_instruction",
                JSONObject().put(
                    "parts",
                    JSONArray().put(JSONObject().put("text", systemInstructionText))
                )
            )
        }

        val contentsArray = JSONArray()
        contents.forEach { contentsArray.put(it) }
        root.put("contents", contentsArray)

        val genConfig = JSONObject()
        if (!responseMimeType.isNullOrBlank()) {
            genConfig.put("responseMimeType", responseMimeType)
        }
        if (responseSchema != null) {
            genConfig.put("responseSchema", responseSchema)
        }
        if (maxOutputTokens != null) {
            genConfig.put("maxOutputTokens", maxOutputTokens)
        }
        if (genConfig.length() > 0) {
            root.put("generationConfig", genConfig)
        }

        if (enableGoogleSearch) {
            root.put(
                "tools",
                JSONArray().put(JSONObject().put("google_search", JSONObject()))
            )
        }

        return root
    }

    suspend fun generateContent(
        apiKeyRaw: String,
        requestBody: JSONObject,
        model: String = GEMINI_FREE_MODEL,
        connectTimeoutMs: Int = 12_000,
        readTimeoutMs: Int = 25_000
    ): String = withContext(Dispatchers.IO) {
        val cleanKey = requireCleanKey(apiKeyRaw)
        val endpoint = "$BASE_URL/$model:generateContent"
        var conn: HttpURLConnection? = null
        try {
            conn = openPostConnection(endpoint, cleanKey, connectTimeoutMs, readTimeoutMs)
            OutputStreamWriter(conn.outputStream, StandardCharsets.UTF_8).use { writer ->
                writer.write(requestBody.toString())
                writer.flush()
            }

            val statusCode = conn.responseCode
            if (statusCode !in 200..299) {
                val errorBody = readStreamSafely(conn.errorStream)
                throw mapHttpError(statusCode, errorBody, model)
            }

            val responseBody = readStreamSafely(conn.inputStream)
            val parsed = parseResponsePayload(responseBody)
            parsed.textDelta
        } catch (e: CancellationException) {
            throw e
        } catch (e: GeminiApiException) {
            throw e
        } catch (e: Exception) {
            throw mapNetworkError(e)
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun streamGenerateContent(
        apiKeyRaw: String,
        requestBody: JSONObject,
        model: String = GEMINI_FREE_MODEL,
        connectTimeoutMs: Int = 12_000,
        readTimeoutMs: Int = 30_000,
        onChunk: suspend (GeminiStreamChunk) -> Unit
    ) = withContext(Dispatchers.IO) {
        val cleanKey = requireCleanKey(apiKeyRaw)
        val endpoint = "$BASE_URL/$model:streamGenerateContent?alt=sse"
        var conn: HttpURLConnection? = null
        try {
            conn = openPostConnection(endpoint, cleanKey, connectTimeoutMs, readTimeoutMs)
            OutputStreamWriter(conn.outputStream, StandardCharsets.UTF_8).use { writer ->
                writer.write(requestBody.toString())
                writer.flush()
            }

            val statusCode = conn.responseCode
            if (statusCode !in 200..299) {
                val errorBody = readStreamSafely(conn.errorStream)
                throw mapHttpError(statusCode, errorBody, model)
            }

            BufferedReader(InputStreamReader(conn.inputStream, StandardCharsets.UTF_8)).use { reader ->
                val dataBuffer = StringBuilder()
                while (true) {
                    currentCoroutineContext().ensureActive()
                    val line = reader.readLine() ?: break
                    when {
                        line.startsWith("data:") -> {
                            val payload = line.removePrefix("data:").trim()
                            if (payload.isNotEmpty() && payload != "[DONE]") {
                                dataBuffer.append(payload)
                            }
                        }
                        line.isBlank() -> {
                            if (dataBuffer.isNotEmpty()) {
                                val jsonStr = dataBuffer.toString()
                                dataBuffer.setLength(0)
                                val chunk = parseResponsePayload(jsonStr)
                                if (chunk.textDelta.isNotEmpty() ||
                                    chunk.groundingSources.isNotEmpty() ||
                                    !chunk.searchSuggestionsHtml.isNullOrBlank()
                                ) {
                                    onChunk(chunk)
                                }
                            }
                        }
                    }
                }
                if (dataBuffer.isNotEmpty()) {
                    val chunk = parseResponsePayload(dataBuffer.toString())
                    if (chunk.textDelta.isNotEmpty() ||
                        chunk.groundingSources.isNotEmpty() ||
                        !chunk.searchSuggestionsHtml.isNullOrBlank()
                    ) {
                        onChunk(chunk)
                    }
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: GeminiApiException) {
            throw e
        } catch (e: Exception) {
            throw mapNetworkError(e)
        } finally {
            conn?.disconnect()
        }
    }

    private fun requireCleanKey(userSettingsKey: String): String {
        val resolved = resolveEffectiveApiKey(userSettingsKey)
        if (!resolved.isConfigured) {
            throw GeminiApiException(
                message = MISSING_API_KEY_MESSAGE,
                requiresSettingsKey = true
            )
        }
        return resolved.key
    }

    private fun openPostConnection(
        endpoint: String,
        cleanKey: String,
        connectTimeoutMs: Int,
        readTimeoutMs: Int
    ): HttpURLConnection {
        val sanitizedHeaderKey = WorkshopDataStore.sanitizeApiKey(cleanKey)
        val url = URL(endpoint)
        return (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            doInput = true
            connectTimeout = connectTimeoutMs
            readTimeout = readTimeoutMs
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("Accept", "text/event-stream, application/json")
            setRequestProperty("x-goog-api-key", sanitizedHeaderKey)
        }
    }

    private fun readStreamSafely(stream: java.io.InputStream?): String {
        if (stream == null) return ""
        return runCatching {
            BufferedReader(InputStreamReader(stream, StandardCharsets.UTF_8)).use { it.readText() }
        }.getOrDefault("")
    }

    private fun parseResponsePayload(jsonPayload: String): GeminiStreamChunk {
        val root = runCatching { JSONObject(jsonPayload) }.getOrNull()
            ?: return GeminiStreamChunk("", emptyList(), null)

        val candidates = root.optJSONArray("candidates")
        if (candidates == null || candidates.length() == 0) {
            return GeminiStreamChunk("", emptyList(), null)
        }
        val firstCandidate = candidates.optJSONObject(0)
            ?: return GeminiStreamChunk("", emptyList(), null)

        val textSb = StringBuilder()
        val parts = firstCandidate.optJSONObject("content")?.optJSONArray("parts")
        if (parts != null) {
            for (i in 0 until parts.length()) {
                val part = parts.optJSONObject(i) ?: continue
                val text = part.optString("text", "")
                if (text.isNotEmpty()) {
                    textSb.append(text)
                }
            }
        }

        val sources = mutableListOf<GroundingSource>()
        var renderedHtml: String? = null
        val grounding = firstCandidate.optJSONObject("groundingMetadata")
        if (grounding != null) {
            val html = grounding.optJSONObject("searchEntryPoint")?.optString("renderedContent", "")
            if (!html.isNullOrBlank()) {
                renderedHtml = html
            }
            val chunks = grounding.optJSONArray("groundingChunks")
            if (chunks != null) {
                for (i in 0 until chunks.length()) {
                    val web = chunks.optJSONObject(i)?.optJSONObject("web") ?: continue
                    val uri = web.optString("uri", "").trim()
                    val title = web.optString("title", "").trim()
                    if (uri.isNotEmpty()) {
                        sources.add(
                            GroundingSource(
                                title = title.ifBlank { uri },
                                uri = uri
                            )
                        )
                    }
                }
            }
        }

        return GeminiStreamChunk(
            textDelta = textSb.toString(),
            groundingSources = sources,
            searchSuggestionsHtml = renderedHtml
        )
    }

    private fun mapHttpError(statusCode: Int, errorBody: String, model: String): GeminiApiException {
        val parsedObj = runCatching { JSONObject(errorBody).optJSONObject("error") }.getOrNull()
        val apiMsg = parsedObj?.optString("message", "").orEmpty().trim()
        val apiStatus = parsedObj?.optString("status", "").orEmpty().trim()
        val lowerCombined = "$apiStatus $apiMsg $errorBody".lowercase()

        val looksLikeInvalidKey =
            statusCode == 401 ||
                "api_key_invalid" in lowerCombined ||
                "api key not valid" in lowerCombined ||
                "api key expired" in lowerCombined ||
                "invalid api key" in lowerCombined ||
                ("permission_denied" in lowerCombined && "key" in lowerCombined) ||
                "unregistered callers" in lowerCombined

        if (looksLikeInvalidKey) {
            return GeminiApiException(
                message = "Clave inválida (HTTP $statusCode). Verifica o pega de nuevo tu API Key gratuita de Gemini en Ajustes.",
                requiresSettingsKey = true,
                httpCode = statusCode
            )
        }

        if (statusCode == 403) {
            return GeminiApiException(
                message = "Clave inválida o sin permisos para Gemini API (HTTP 403). Revisa tu API Key en Ajustes.",
                requiresSettingsKey = true,
                httpCode = statusCode
            )
        }

        val isToolRejection =
            (statusCode == 400 || statusCode == 403) &&
                ("google_search" in lowerCombined || "grounding" in lowerCombined || "tool" in lowerCombined || "search" in lowerCombined)

        if (isToolRejection) {
            return GeminiApiException(
                message = "Búsqueda web no disponible en este plan; reintentando sin búsqueda web.",
                httpCode = statusCode,
                isSearchToolRejection = true
            )
        }

        return when (statusCode) {
            429 -> GeminiApiException(
                message = "Límite temporal alcanzado, espera 10s (HTTP 429).",
                httpCode = 429,
                isQuotaOrTransient = true
            )
            404 -> GeminiApiException(
                message = "Modelo $model no disponible en $GEMINI_API_VERSION (HTTP 404). ${apiMsg.take(120)}".trim(),
                httpCode = 404
            )
            400 -> GeminiApiException(
                message = "Solicitud rechazada por Gemini (HTTP 400). ${apiMsg.take(140).ifBlank { "Verifica tu clave en Ajustes." }}",
                requiresSettingsKey = "key" in lowerCombined,
                httpCode = 400
            )
            500, 502, 503, 504 -> GeminiApiException(
                message = "Servidor de Gemini saturado temporalmente (HTTP $statusCode). Espera unos segundos y reintenta.",
                httpCode = statusCode,
                isQuotaOrTransient = true
            )
            else -> GeminiApiException(
                message = "Error de Gemini API (HTTP $statusCode): ${apiMsg.take(140).ifBlank { "Error inesperado" }}",
                httpCode = statusCode,
                isQuotaOrTransient = statusCode >= 500
            )
        }
    }

    private fun mapNetworkError(e: Exception): GeminiApiException {
        return when (e) {
            is UnknownHostException,
            is ConnectException,
            is NoRouteToHostException -> GeminiApiException(
                message = "Sin internet. Verifica tu conexión Wi-Fi o datos móviles e intenta de nuevo.",
                cause = e
            )
            is SocketTimeoutException -> GeminiApiException(
                message = "Tiempo de espera agotado al conectar con Gemini. Verifica tu señal e intenta de nuevo.",
                isQuotaOrTransient = true,
                cause = e
            )
            is SSLException -> GeminiApiException(
                message = "Sin conexión segura (SSL). Verifica tu conexión a internet y la hora del dispositivo.",
                cause = e
            )
            else -> GeminiApiException(
                message = e.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: "Error de red al consultar Gemini.",
                cause = e
            )
        }
    }

    fun stripMarkdownJsonFences(raw: String): String {
        val trimmed = raw.trim()
        if (!trimmed.startsWith("```")) return trimmed
        val firstNewline = trimmed.indexOf('\n')
        val withoutStart = if (firstNewline >= 0) trimmed.substring(firstNewline + 1) else trimmed.removePrefix("```")
        return withoutStart.removeSuffix("```").trim()
    }
}
