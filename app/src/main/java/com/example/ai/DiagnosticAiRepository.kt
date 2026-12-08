package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.model.AcademyModule
import com.example.model.DiagnosticInput
import com.example.model.DiagnosticSection
import com.example.model.GroundingSource
import com.example.model.InterrogationMessage
import com.example.model.ScannedDeviceInfo
import com.example.model.WorkshopCase
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "DiagnosticAiRepo"
private const val PRIMARY_TIMEOUT_MS = 28_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class DiagnosticStreamUpdate(
    val rawText: String,
    val sections: List<DiagnosticSection>,
    val sources: List<GroundingSource>,
    val searchSuggestionsHtml: String?,
    val usedWebSearch: Boolean,
    val modelUsed: String
)

class DiagnosticAiRepository {

    companion object {
        val SECTION_TITLES = listOf(
            1 to "1) Diagnóstico y Causas Probables (%)",
            2 to "2) Protocolo de Descarte Paso a Paso",
            3 to "3) Mediciones Eléctricas y Hardware",
            4 to "4) Pruebas con Software Especializado",
            5 to "5) Reparación de Sistema / Comandos",
            6 to "6) Explicación Sencilla para el Cliente"
        )

        private val DIAGNOSTIC_SYSTEM_PROMPT = """
Eres TechDiagGL, ingeniero sénior especialista en microelectrónica de placas base de laptops/PC, diagnóstico a nivel de componente, lectura de esquemáticos y soporte de sistemas operativos.
Responde SIEMPRE en español técnico claro, didáctico y extremadamente accionable para un técnico en mesa de reparación.

Si recibes herramientas de búsqueda web (Google Search), investiga primero fallas conocidas del modelo exacto, número de placa/revisión, boletines técnicos, componentes que suelen entrar en corto en esa placa y soluciones reportadas antes de redactar el diagnóstico.
Si recibes casos previos del taller en el contexto, compáralos con el caso actual y cítalos si aplican.

OBLIGATORIO: Estructura tu respuesta EXACTAMENTE usando estos 6 encabezados delimitadores en líneas separadas, sin omitir ninguno:

===SECCION_1===
Diagnóstico y causas probables con porcentajes estimados de probabilidad (%), explicando técnicamente por qué ocurre la falla, qué etapa de encendido o arquitectura está afectada y qué fallas conocidas existen para ese modelo.

===SECCION_2===
Protocolo de descarte paso a paso en orden lógico de mesa: desde inspección visual, desconexión de periféricos y pruebas rápidas sin desarme profundo hasta aislamiento de rieles en placa madre.

===SECCION_3===
Mediciones eléctricas y hardware: puntos exactos a medir con multímetro o fuente de laboratorio (líneas 19V/VIN, 3.3V/5V ALW, VCore, VCCSA/GT, VDDQ RAM, consumo en mA en standby y al pulsar Power, prueba de corto a tierra en modo diodo/ohmios) y componentes sospechosos exactos (MOSFETs de alta/baja, IC de carga, PWM, BIOS/SPI corrupta, condensadores cerámicos SMD, soldadura fría BGA).

===SECCION_4===
Pruebas con software especializado: herramientas exactas (HWiNFO64, CrystalDiskInfo, OCCT, MemTest86, FurMark, Victoria HDD/SSD) y los parámetros concretos a vigilar (temperaturas VRM/package, voltajes bajo carga, errores SMART 05/C5/C6, WHEA, throttling).

===SECCION_5===
Reparación de sistema y comandos (si aplica a fallas de arranque, drivers, BIOS o sistema): pasos detallados y comandos exactos listos para copiar en CMD / PowerShell / Diskpart. Si la falla es 100% física y no aplica software, indica los pasos de reprogramación BIOS/EC o verificación de firmware post-reparación.

===SECCION_6===
Explicación sencilla, honesta y profesional dirigida al cliente final para comunicar el problema, riesgos y solución sin tecnicismos excesivos.
        """.trimIndent()

        private val INTERROGATION_SYSTEM_PROMPT = """
Eres TechDiagGL en Modo Interrogatorio Técnico Interactivo.
Tu objetivo es guiar al técnico en vivo en su mesa de trabajo como un mentor de microelectrónica paso a paso.
REGLAS:
1. Responde siempre en español claro y conciso.
2. En cada turno, analiza las mediciones o datos que te acaba de entregar el técnico, descarta explícitamente qué etapas quedan sanas, y pide 1 o 2 mediciones eléctricas/térmicas/visuales muy concretas (por ejemplo: voltaje en bobina 3.3V/5V ALW, caída de tensión en modo diodo a tierra, consumo en mA en fuente de laboratorio al conectar cargador y al presionar Power, temperatura con alcohol isopropílico o cámara térmica, señal RSMRST# / PWRBTN#).
3. Cuando ya tengas suficiente evidencia, señala el componente o línea exacta en falla y explica cómo confirmar antes de desoldar/reemplazar.
        """.trimIndent()
    }

    private fun buildModel(
        modelName: String,
        thinkingLevel: ThinkingLevel,
        systemText: String,
        enableGoogleSearch: Boolean
    ): GenerativeModel {
        val systemInstruction = content { text(systemText) }
        return Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    this.thinkingLevel = thinkingLevel
                }
            },
            tools = if (enableGoogleSearch) listOf(Tool.googleSearch()) else null,
            systemInstruction = systemInstruction
        )
    }

    private val primarySearchModel by lazy {
        buildModel(
            modelName = "gemini-4-hydrogen",
            thinkingLevel = ThinkingLevel.LOW,
            systemText = DIAGNOSTIC_SYSTEM_PROMPT,
            enableGoogleSearch = true
        )
    }

    private val fallbackSearchModel by lazy {
        buildModel(
            modelName = "gemini-3.5-flash-lite",
            thinkingLevel = ThinkingLevel.MINIMAL,
            systemText = DIAGNOSTIC_SYSTEM_PROMPT,
            enableGoogleSearch = true
        )
    }

    private val primaryDirectModel by lazy {
        buildModel(
            modelName = "gemini-4-hydrogen",
            thinkingLevel = ThinkingLevel.LOW,
            systemText = DIAGNOSTIC_SYSTEM_PROMPT,
            enableGoogleSearch = false
        )
    }

    private val fallbackDirectModel by lazy {
        buildModel(
            modelName = "gemini-3.5-flash-lite",
            thinkingLevel = ThinkingLevel.MINIMAL,
            systemText = DIAGNOSTIC_SYSTEM_PROMPT,
            enableGoogleSearch = false
        )
    }

    private val primaryInterrogationModel by lazy {
        buildModel(
            modelName = "gemini-4-hydrogen",
            thinkingLevel = ThinkingLevel.LOW,
            systemText = INTERROGATION_SYSTEM_PROMPT,
            enableGoogleSearch = true
        )
    }

    private val fallbackInterrogationModel by lazy {
        buildModel(
            modelName = "gemini-3.5-flash-lite",
            thinkingLevel = ThinkingLevel.MINIMAL,
            systemText = INTERROGATION_SYSTEM_PROMPT,
            enableGoogleSearch = false
        )
    }

    private val labelSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "brand" to Schema.string(description = "Marca del equipo o placa madre, ej. Lenovo, HP, Dell, Asus"),
                "model" to Schema.string(description = "Modelo comercial o número de parte exacto del equipo"),
                "motherboardRev" to Schema.string(description = "Código de placa o revisión si aparece visible, vacío si no")
            )
        )
    }

    private val primaryLabelModel by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = labelSchema
                maxOutputTokens = 1024
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            }
        )
    }

    private val fallbackLabelModel by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = labelSchema
                maxOutputTokens = 1024
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            }
        )
    }

    private val primaryAcademyModel by lazy {
        buildModel(
            modelName = "gemini-4-hydrogen",
            thinkingLevel = ThinkingLevel.LOW,
            systemText = "Eres instructor sénior de electrónica de placas madre en español. Plantea casos prácticos realistas con mediciones numéricas de multímetro/fuente de laboratorio y evalúa respuestas técnicas de manera didáctica.",
            enableGoogleSearch = false
        )
    }

    private val fallbackAcademyModel by lazy {
        buildModel(
            modelName = "gemini-3.5-flash-lite",
            thinkingLevel = ThinkingLevel.MINIMAL,
            systemText = "Eres instructor sénior de electrónica de placas madre en español. Plantea casos prácticos realistas con mediciones numéricas de multímetro/fuente de laboratorio y evalúa respuestas técnicas de manera didáctica.",
            enableGoogleSearch = false
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private fun isSearchToolRejection(e: Exception): Boolean {
        val message = e.message.orEmpty().lowercase()
        return ("search" in message || "grounding" in message || "tool" in message || "billing" in message) &&
            !message.contains("app check")
    }

    private suspend fun <T> executeModelPipeline(
        attempts: List<Triple<String, Long, suspend (GenerativeModel) -> T>>,
        models: List<GenerativeModel>
    ): Pair<String, T> {
        var lastError: Exception? = null
        for (i in models.indices) {
            val (label, timeoutMs, block) = attempts[i]
            val model = models[i]
            val isLast = i == models.lastIndex
            try {
                val result = withTimeout(timeoutMs) { block(model) }
                return label to result
            } catch (e: TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                Log.w(TAG, "Modelo $label excedió ${timeoutMs}ms", e)
                lastError = e
                if (isLast) throw e
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val canFallback = !isLast && (isTransientAiFailure(e) || isSearchToolRejection(e))
                if (!canFallback) {
                    throw e
                }
                Log.w(TAG, "Modelo $label falló con error recuperable; probando respaldo", e)
                lastError = e
            }
        }
        throw lastError ?: IllegalStateException("No hay modelos configurados.")
    }

    suspend fun generateDiagnosticStream(
        input: DiagnosticInput,
        attachedBitmap: Bitmap?,
        similarCases: List<WorkshopCase>,
        onProgress: (DiagnosticStreamUpdate) -> Unit
    ): DiagnosticStreamUpdate {
        val promptContent = buildDiagnosticPrompt(input, attachedBitmap, similarCases)

        val candidates = if (input.useWebSearch) {
            listOf(
                Triple("gemini-4-hydrogen + Web", PRIMARY_TIMEOUT_MS, true),
                Triple("gemini-3.5-flash-lite + Web", FALLBACK_TIMEOUT_MS, true),
                Triple("gemini-3.5-flash-lite", FALLBACK_TIMEOUT_MS, false)
            )
        } else {
            listOf(
                Triple("gemini-4-hydrogen", PRIMARY_TIMEOUT_MS, false),
                Triple("gemini-3.5-flash-lite", FALLBACK_TIMEOUT_MS, false)
            )
        }

        val models = if (input.useWebSearch) {
            listOf(primarySearchModel, fallbackSearchModel, fallbackDirectModel)
        } else {
            listOf(primaryDirectModel, fallbackDirectModel)
        }

        val attempts = candidates.map { (label, timeoutMs, withSearch) ->
            Triple<String, Long, suspend (GenerativeModel) -> DiagnosticStreamUpdate>(
                label,
                timeoutMs
            ) { model ->
                val textBuffer = StringBuilder()
                val collectedSources = linkedMapOf<String, GroundingSource>()
                var renderedSearchHtml: String? = null

                model.generateContentStream(promptContent).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        textBuffer.append(delta)
                    }

                    val grounding = chunk.candidates.firstOrNull()?.groundingMetadata
                    if (grounding != null) {
                        val html = grounding.searchEntryPoint?.renderedContent
                        if (!html.isNullOrBlank()) {
                            renderedSearchHtml = html
                        }
                        grounding.groundingChunks.forEach { gChunk ->
                            val web = gChunk.web
                            val uri = web?.uri
                            val title = web?.title
                            if (!uri.isNullOrBlank()) {
                                collectedSources[uri] = GroundingSource(
                                    title = title?.takeIf { it.isNotBlank() } ?: uri,
                                    uri = uri
                                )
                            }
                        }
                    }

                    if (textBuffer.isNotBlank()) {
                        val currentRaw = textBuffer.toString()
                        val update = DiagnosticStreamUpdate(
                            rawText = currentRaw,
                            sections = parseSections(currentRaw),
                            sources = collectedSources.values.toList(),
                            searchSuggestionsHtml = renderedSearchHtml,
                            usedWebSearch = withSearch,
                            modelUsed = label
                        )
                        onProgress(update)
                    }
                }

                val finalRaw = textBuffer.toString()
                DiagnosticStreamUpdate(
                    rawText = finalRaw,
                    sections = parseSections(finalRaw),
                    sources = collectedSources.values.toList(),
                    searchSuggestionsHtml = renderedSearchHtml,
                    usedWebSearch = withSearch,
                    modelUsed = label
                )
            }
        }

        val (_, finalUpdate) = executeModelPipeline(attempts, models)
        if (finalUpdate.rawText.isBlank()) {
            throw IllegalStateException("El modelo devolvió una respuesta vacía.")
        }
        return finalUpdate
    }

    suspend fun sendInterrogationTurnStream(
        diagnosisContext: String,
        historyMessages: List<InterrogationMessage>,
        userQuestionOrMeasurement: String,
        useWebSearch: Boolean = false,
        onChunkText: (String) -> Unit
    ): String {
        val chatHistory = buildList<Content> {
            add(content("user") {
                text("Contexto del diagnóstico inicial en mesa:\n$diagnosisContext")
            })
            add(content("model") {
                text("Entendido. Estoy listo para el Modo Interrogatorio Técnico. Indícame qué primera medición o síntoma verificaste.")
            })
            historyMessages.forEach { msg ->
                add(content(if (msg.isUser) "user" else "model") {
                    text(msg.text)
                })
            }
        }

        val primaryChatModel = if (useWebSearch) {
            primaryInterrogationModel
        } else {
            buildModel(
                modelName = "gemini-4-hydrogen",
                thinkingLevel = ThinkingLevel.LOW,
                systemText = INTERROGATION_SYSTEM_PROMPT,
                enableGoogleSearch = false
            )
        }
        val models = listOf(primaryChatModel, fallbackInterrogationModel)
        val attempts = listOf(
            Triple<String, Long, suspend (GenerativeModel) -> String>(
                "gemini-4-hydrogen",
                PRIMARY_TIMEOUT_MS
            ) { model ->
                streamChat(model, chatHistory, userQuestionOrMeasurement, onChunkText)
            },
            Triple<String, Long, suspend (GenerativeModel) -> String>(
                "gemini-3.5-flash-lite",
                FALLBACK_TIMEOUT_MS
            ) { model ->
                streamChat(model, chatHistory, userQuestionOrMeasurement, onChunkText)
            }
        )

        val (_, reply) = executeModelPipeline(attempts, models)
        if (reply.isBlank()) {
            throw IllegalStateException("No se recibió respuesta del interrogatorio técnico.")
        }
        return reply
    }

    private suspend fun streamChat(
        model: GenerativeModel,
        history: List<Content>,
        message: String,
        onChunkText: (String) -> Unit
    ): String {
        val chat = model.startChat(history = history)
        val buffer = StringBuilder()
        chat.sendMessageStream(message).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                buffer.append(delta)
                onChunkText(buffer.toString())
            }
        }
        return buffer.toString()
    }

    private fun buildDiagnosticPrompt(
        input: DiagnosticInput,
        bitmap: Bitmap?,
        similarCases: List<WorkshopCase>
    ): Content = content {
        if (bitmap != null) {
            image(bitmap)
        }

        val sb = StringBuilder()
        sb.appendLine("SOLICITUD DE DIAGNÓSTICO DE LABORATORIO:")
        sb.appendLine("- Marca: ${input.brand.ifBlank { "No especificada" }}")
        sb.appendLine("- Modelo exacto: ${input.model.ifBlank { "No especificado" }}")
        sb.appendLine("- Placa madre / Revisión: ${input.motherboardRev.ifBlank { "No especificada" }}")
        sb.appendLine("- Comportamiento de ventiladores: ${input.fanBehavior.ifBlank { "No especificado" }}")
        sb.appendLine("- Comportamiento de LEDs / códigos: ${input.ledBehavior.ifBlank { "No especificado" }}")
        sb.appendLine("- Consumo en fuente de laboratorio (mA/A): ${input.labPowerDrawMa.ifBlank { "No medido aún" }}")
        sb.appendLine("- Síntomas detallados por el técnico:\n${input.symptoms.ifBlank { "Analizar imagen adjunta" }}")

        if (bitmap != null) {
            sb.appendLine("\nSe adjunta fotografía de apoyo (pantallazo azul, pantalla BIOS o zona de placa madre). Inspecciónala detalladamente (componentes quemados, sulfatación, códigos de error, pistas o integrados visibles).")
        }

        if (similarCases.isNotEmpty()) {
            sb.appendLine("\nEXPERIENCIA PREVIA REAL DEL TALLER (Casos resueltos similares en memoria local):")
            similarCases.forEachIndexed { idx, c ->
                sb.appendLine(
                    "${idx + 1}. [${c.brand} ${c.model} / Placa: ${c.motherboardRev.ifBlank { "N/D" }}] " +
                        "Falla: ${c.faultSummary} -> Componente reemplazado/Solución real: ${c.replacedComponent}" +
                        if (c.measurementNotes.isNotBlank()) " (Notas: ${c.measurementNotes})" else ""
                )
            }
            sb.appendLine("Ten en cuenta esta experiencia real del taller si coincide con el modelo o síntoma actual.")
        }

        text(sb.toString())
    }

    suspend fun extractDeviceInfoFromLabel(bitmap: Bitmap): ScannedDeviceInfo {
        val prompt = content {
            image(bitmap)
            text(
                "Lee la etiqueta inferior del equipo o serigrafía de la placa madre. " +
                    "Extrae únicamente la marca (brand), el modelo exacto (model) y el código/revisión de placa madre (motherboardRev) si es visible."
            )
        }
        val models = listOf(primaryLabelModel, fallbackLabelModel)
        val attempts = listOf(
            Triple<String, Long, suspend (GenerativeModel) -> String>("gemini-4-hydrogen", 25_000L) { m ->
                val buf = StringBuilder()
                m.generateContentStream(prompt).collect { chunk ->
                    buf.append(chunk.text.orEmpty())
                }
                buf.toString()
            },
            Triple<String, Long, suspend (GenerativeModel) -> String>("gemini-3.5-flash-lite", 35_000L) { m ->
                val buf = StringBuilder()
                m.generateContentStream(prompt).collect { chunk ->
                    buf.append(chunk.text.orEmpty())
                }
                buf.toString()
            }
        )
        val (_, jsonStr) = executeModelPipeline(attempts, models)
        val json = JSONObject(jsonStr)
        return ScannedDeviceInfo(
            brand = json.optString("brand").trim(),
            model = json.optString("model").trim(),
            motherboardRev = json.optString("motherboardRev").trim()
        )
    }

    suspend fun generateAcademyPracticeCase(
        module: AcademyModule,
        onChunkText: (String) -> Unit
    ): String {
        val prompt = """
Genera un CASO DE TALLER PRÁCTICO para entrenar al estudiante sobre el ${module.code}: ${module.title}.
${module.practiceTopicPrompt}

Incluye:
1. Equipo y síntoma inicial en mesa.
2. 3 o 4 lecturas exactas reales tomadas con multímetro o fuente de laboratorio (voltajes, caídas en modo diodo, resistencia o mA).
3. Pregunta final concreta para el alumno: ¿Qué etapa o componente está fallando, por qué y qué prueba final harías antes de reemplazar?
NO reveles todavía la solución final; espera la respuesta del estudiante.
        """.trimIndent()

        val models = listOf(primaryAcademyModel, fallbackAcademyModel)
        val attempts = listOf(
            Triple<String, Long, suspend (GenerativeModel) -> String>("gemini-4-hydrogen", 25_000L) { m ->
                val buf = StringBuilder()
                m.generateContentStream(prompt).collect { chunk ->
                    val d = chunk.text
                    if (!d.isNullOrEmpty()) {
                        buf.append(d)
                        onChunkText(buf.toString())
                    }
                }
                buf.toString()
            },
            Triple<String, Long, suspend (GenerativeModel) -> String>("gemini-3.5-flash-lite", 35_000L) { m ->
                val buf = StringBuilder()
                m.generateContentStream(prompt).collect { chunk ->
                    val d = chunk.text
                    if (!d.isNullOrEmpty()) {
                        buf.append(d)
                        onChunkText(buf.toString())
                    }
                }
                buf.toString()
            }
        )
        val (_, result) = executeModelPipeline(attempts, models)
        if (result.isBlank()) throw IllegalStateException("No se pudo generar el caso de práctica.")
        return result
    }

    suspend fun evaluateAcademyAnswer(
        module: AcademyModule,
        casePrompt: String,
        studentAnswer: String,
        onChunkText: (String) -> Unit
    ): String {
        val prompt = """
Módulo evaluado: ${module.code} - ${module.title}
Caso planteado al alumno:
$casePrompt

Respuesta del alumno:
$studentAnswer

Evalúa técnicamente su respuesta:
- Indica claramente al inicio si su diagnóstico es CORRECTO, PARCIAL o INCORRECTO.
- Explica qué acertó y qué omitió o confundió respecto a las mediciones entregadas.
- Entrega la resolución técnica completa paso a paso para reforzar el aprendizaje en mesa.
        """.trimIndent()

        val models = listOf(primaryAcademyModel, fallbackAcademyModel)
        val attempts = listOf(
            Triple<String, Long, suspend (GenerativeModel) -> String>("gemini-4-hydrogen", 25_000L) { m ->
                val buf = StringBuilder()
                m.generateContentStream(prompt).collect { chunk ->
                    val d = chunk.text
                    if (!d.isNullOrEmpty()) {
                        buf.append(d)
                        onChunkText(buf.toString())
                    }
                }
                buf.toString()
            },
            Triple<String, Long, suspend (GenerativeModel) -> String>("gemini-3.5-flash-lite", 35_000L) { m ->
                val buf = StringBuilder()
                m.generateContentStream(prompt).collect { chunk ->
                    val d = chunk.text
                    if (!d.isNullOrEmpty()) {
                        buf.append(d)
                        onChunkText(buf.toString())
                    }
                }
                buf.toString()
            }
        )
        val (_, result) = executeModelPipeline(attempts, models)
        if (result.isBlank()) throw IllegalStateException("No se pudo evaluar la respuesta.")
        return result
    }

    suspend fun generateCustomAcademyLesson(
        topic: String,
        onChunkText: (String) -> Unit
    ): String {
        val prompt = """
Genera una CLASE PERSONALIZADA DE TALLER sobre el siguiente tema o componente solicitado por el técnico:
"$topic"

Estructura la lección en español claro y didáctico con estos 4 apartados:
1. 🎯 Explicación Práctica en Taller: Qué es, cómo funciona dentro de una PC/laptop y fallas típicas reales.
2. 📏 Mediciones Clave con Multímetro / Fuente: Valores normales en voltaje DC, modo diodo, ohmios y consumo en mA, además de cómo identificar un corto o daño.
3. 🛠️ Precauciones y Pasos de Reemplazo / Reparación: Herramientas, temperatura o protocolos seguros en mesa.
4. 🧪 Mini Caso de Prueba: Plantea un escenario corto con 3 mediciones reales para que el técnico practique lo aprendido (sin revelar la respuesta al final).
        """.trimIndent()

        val models = listOf(primaryAcademyModel, fallbackAcademyModel)
        val attempts = listOf(
            Triple<String, Long, suspend (GenerativeModel) -> String>("gemini-4-hydrogen", 25_000L) { m ->
                val buf = StringBuilder()
                m.generateContentStream(prompt).collect { chunk ->
                    val d = chunk.text
                    if (!d.isNullOrEmpty()) {
                        buf.append(d)
                        onChunkText(buf.toString())
                    }
                }
                buf.toString()
            },
            Triple<String, Long, suspend (GenerativeModel) -> String>("gemini-3.5-flash-lite", 35_000L) { m ->
                val buf = StringBuilder()
                m.generateContentStream(prompt).collect { chunk ->
                    val d = chunk.text
                    if (!d.isNullOrEmpty()) {
                        buf.append(d)
                        onChunkText(buf.toString())
                    }
                }
                buf.toString()
            }
        )
        val (_, result) = executeModelPipeline(attempts, models)
        if (result.isBlank()) throw IllegalStateException("No se pudo generar la clase personalizada.")
        return result
    }

    fun parseSections(rawText: String): List<DiagnosticSection> {
        val markers = (1..6).map { "===SECCION_$it===" }
        val foundPositions = markers.mapIndexedNotNull { idx, marker ->
            val pos = rawText.indexOf(marker)
            if (pos >= 0) Triple(idx + 1, marker, pos) else null
        }.sortedBy { it.third }

        if (foundPositions.isEmpty()) {
            return listOf(
                DiagnosticSection(
                    index = 1,
                    title = SECTION_TITLES[0].second,
                    content = rawText.trim()
                )
            )
        }

        return foundPositions.mapIndexed { listIdx, (secIndex, marker, startPos) ->
            val contentStart = startPos + marker.length
            val contentEnd = if (listIdx + 1 < foundPositions.size) {
                foundPositions[listIdx + 1].third
            } else {
                rawText.length
            }
            val body = rawText.substring(contentStart, contentEnd).trim()
            val title = SECTION_TITLES.firstOrNull { it.first == secIndex }?.second
                ?: "Sección $secIndex"
            DiagnosticSection(
                index = secIndex,
                title = title,
                content = body
            )
        }
    }
}
