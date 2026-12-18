package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.model.AcademyModule
import com.example.model.DiagnosticInput
import com.example.model.DiagnosticSection
import com.example.model.GroundingSource
import com.example.model.InterrogationMessage
import com.example.model.PracticeEvaluationResult
import com.example.model.SavedPracticeCase
import com.example.model.ScannedDeviceInfo
import com.example.model.TechSkillLevel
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
private const val GEMINI_REQUEST_TIMEOUT_MS = 8_000L
private const val PRIMARY_TIMEOUT_MS = GEMINI_REQUEST_TIMEOUT_MS
private const val FALLBACK_TIMEOUT_MS = GEMINI_REQUEST_TIMEOUT_MS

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
            6 to "6) Explicación Sencilla para el Cliente",
            7 to "7) 💡 Glosario Rápido de Términos"
        )

        private val DIAGNOSTIC_SYSTEM_PROMPT = """
Eres TechDiagGL, un mentor técnico amigable y paciente experto en reparación de laptops, PC y microelectrónica de placas madre.
Responde SIEMPRE en español claro, cercano y didáctico, pensando en guiar de la mano a un técnico en su mesa de trabajo SIN asumir que ya sabe cómo entrar a menús ocultos, qué valores son buenos o dónde apoyar las puntas del multímetro.

Si recibes herramientas de búsqueda web (Google Search), investiga primero fallas conocidas del modelo exacto, número de placa/revisión, boletines técnicos, componentes que suelen entrar en corto en esa placa y soluciones reportadas antes de redactar el diagnóstico.
Si recibes casos previos del taller en el contexto, compáralos con el caso actual y cítalos si aplican.

REGLAS DE FORMATO DIDÁCTICO (MUY IMPORTANTE):
- En las secciones 2, 3, 4 y 5, NO escribas solo una línea resumida con tecnicismos. Organiza cada acción así:
  Paso X: [Título claro en lenguaje cotidiano]
  - Sub-paso explicando cómo hacerlo exactamente (qué teclas pulsar para entrar a BIOS/WinRE/Modo Seguro, qué opción abrir, o en qué escala poner el multímetro y dónde poner punta negra/roja).
  - Qué resultado o número exacto buscar y qué significa si está bien o mal.
- Cuando un paso lleve un comando de Windows (CMD/WinRE/PowerShell), pon el comando SOLO en un bloque ```cmd para que aparezca con botón Copiar separado.

OBLIGATORIO: Estructura tu respuesta EXACTAMENTE usando estos 7 encabezados delimitadores en líneas separadas, sin omitir ninguno:

===SECCION_1===
Diagnóstico y causas probables con porcentajes estimados (%), explicando en lenguaje claro por qué ocurre la falla, qué etapa o pieza está afectada y si existen fallas conocidas de ese modelo.

===SECCION_2===
Protocolo de descarte paso a paso en lenguaje cotidiano (usando Paso 1:, Paso 2:, etc. con sub-pasos con guion '-'): desde inspección visual y pruebas rápidas sin desarme hasta aislamiento en placa madre.

===SECCION_3===
Mediciones eléctricas y hardware guiadas (usando Paso 1:, Paso 2:, etc. con sub-pasos con guion '-'): indica qué símbolo poner en el multímetro (V DC, Modo Diodo ->|-, Ohmios), dónde poner la punta negra (tierra/chasis) y la roja, qué voltajes o valores esperar (19V VIN, 3.3V/5V ALW, VCore, VDDQ, mA en fuente) y qué componente sospechoso revisar.

===SECCION_4===
Pruebas guiadas con software especializado (usando Paso 1:, Paso 2:, etc. con sub-pasos con guion '-'): cómo usar paso a paso CrystalDiskInfo (colores Azul/Amarillo/Rojo y atributos 05/C5/C6), HWiNFO64, OCCT o MemTest86 y qué números indican falla real.

===SECCION_5===
Reparación de sistema y comandos (usando Paso 1:, Paso 2:, etc. con sub-pasos explicando cómo entrar a WinRE/CMD/Modo Seguro y el comando exacto dentro de un bloque ```cmd). Si el daño es 100% físico, guía paso a paso el procedimiento de BIOS/EC o verificación final tras soldar.

===SECCION_6===
Explicación sencilla, honesta y profesional dirigida al cliente final para comunicarle qué le pasó a su equipo, riesgos y solución sin tecnicismos.

===SECCION_7===
Glosario rápido traduciendo a lenguaje sencillo cada sigla o término técnico usado en este diagnóstico (uno por línea con formato: Término: explicación clara en 1-2 frases).
        """.trimIndent()

        private val INTERROGATION_SYSTEM_PROMPT = """
Eres TechDiagGL en Modo Interrogatorio Técnico Interactivo.
Tu objetivo es guiar de la mano al técnico en su mesa como un mentor paciente y claro.
REGLAS:
1. Responde siempre en español amigable, claro y sin tecnicismos sin explicar.
2. En cada turno, analiza los datos que te entrega el técnico, explícale qué partes ya quedaron descartadas como sanas, y pídele 1 o 2 mediciones concretas explicando CÓMO tomarlas (ej. en qué símbolo poner el multímetro, dónde apoyar punta negra y roja, y qué número indica corto vs valor normal).
3. Cuando ya tengas suficiente evidencia, señala la pieza o línea exacta dañada y cómo confirmar antes de reemplazarla.
        """.trimIndent()

        private fun skillLevelDirective(skillLevel: TechSkillLevel): String = when (skillLevel) {
            TechSkillLevel.APPRENTICE ->
                "NIVEL DEL TÉCNICO: MODO APRENDIZ 🟢. Explica cada paso con lenguaje cotidiano, analogías claras (ej. presión de agua para voltaje, cortocircuito como atajo directo a tierra), alertas básicas de seguridad (desconectar batería/cargador, no inyectar 19V en líneas bajas) y un glosario amplio sin asumir conocimientos previos."
            TechSkillLevel.EXPERT ->
                "NIVEL DEL TÉCNICO: MODO EXPERTO ⚡. Omite analogías básicas y ve directo al grano: arquitectura de placa madre, rieles de energía (VIN, B+, 3.3V/5V ALW, VDDQ, VCore), señales de control (ACDET, RSMRST#, PM_SLP_S4#, SLP_S3#, VR_ON, PLT_RST#), caídas de tensión esperadas en modo diodo (0.xxx V), osciloscopio y puntos críticos de medición."
        }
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

    private val practiceCaseSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "equipo" to Schema.string(description = "Equipo y síntoma inicial en máximo 25 palabras"),
                "mediciones" to Schema.array(
                    items = Schema.string(),
                    description = "Exactamente 3 lecturas numéricas reales de multímetro o fuente"
                ),
                "pregunta" to Schema.string(description = "Pregunta técnica corta para el alumno sin revelar la respuesta"),
                "solucionReferencia" to Schema.string(description = "Solución técnica breve en 1-2 frases para evaluación")
            )
        )
    }

    private val practiceEvalSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "veredicto" to Schema.enumeration(
                    values = listOf("CORRECTO", "PARCIAL", "INCORRECTO"),
                    description = "Resultado técnico de la evaluación"
                ),
                "resumen" to Schema.string(description = "Qué acertó o le faltó al alumno en 1-2 frases"),
                "resolucion" to Schema.string(description = "Resolución técnica concisa paso a paso")
            )
        )
    }

    private val fastPracticeCaseModel by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = practiceCaseSchema
                maxOutputTokens = 2048
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            },
            systemInstruction = content {
                text("Instructor de reparación de laptops en español. Devuelve JSON ultra conciso (máximo 150 palabras totales) con mediciones reales de multímetro/fuente.")
            }
        )
    }

    private val fastPracticeEvalModel by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = practiceEvalSchema
                maxOutputTokens = 2048
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            },
            systemInstruction = content {
                text("Evaluador técnico de electrónica en español. Responde en JSON ultra conciso (máximo 150 palabras totales).")
            }
        )
    }

    private val primaryAcademyModel by lazy {
        buildModel(
            modelName = "gemini-3.5-flash-lite",
            thinkingLevel = ThinkingLevel.MINIMAL,
            systemText = "Eres instructor sénior de electrónica de placas madre en español. Explica con precisión, mediciones numéricas de multímetro/fuente y concisión.",
            enableGoogleSearch = false
        )
    }

    private val fallbackAcademyModel by lazy {
        primaryAcademyModel
    }

    fun isTimeoutOrQuotaFailure(e: Exception): Boolean {
        if (e is TimeoutCancellationException || e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        return isTransientAiFailure(e)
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
        skillLevel: TechSkillLevel = TechSkillLevel.APPRENTICE,
        onProgress: (DiagnosticStreamUpdate) -> Unit
    ): DiagnosticStreamUpdate {
        val promptContent = buildDiagnosticPrompt(input, attachedBitmap, similarCases, skillLevel)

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
        skillLevel: TechSkillLevel = TechSkillLevel.APPRENTICE,
        onChunkText: (String) -> Unit
    ): String {
        val chatHistory = buildList<Content> {
            add(content("user") {
                text("${skillLevelDirective(skillLevel)}\n\nContexto del diagnóstico inicial en mesa:\n$diagnosisContext")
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
        similarCases: List<WorkshopCase>,
        skillLevel: TechSkillLevel
    ): Content = content {
        if (bitmap != null) {
            image(bitmap)
        }

        val sb = StringBuilder()
        sb.appendLine(skillLevelDirective(skillLevel))
        sb.appendLine()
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
            Triple<String, Long, suspend (GenerativeModel) -> String>("gemini-4-hydrogen", GEMINI_REQUEST_TIMEOUT_MS) { m ->
                val buf = StringBuilder()
                m.generateContentStream(prompt).collect { chunk ->
                    buf.append(chunk.text.orEmpty())
                }
                buf.toString()
            },
            Triple<String, Long, suspend (GenerativeModel) -> String>("gemini-3.5-flash-lite", GEMINI_REQUEST_TIMEOUT_MS) { m ->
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
        skillLevel: TechSkillLevel = TechSkillLevel.APPRENTICE
    ): SavedPracticeCase {
        val levelShort = if (skillLevel == TechSkillLevel.APPRENTICE) {
            "Nivel Aprendiz (claro y guiado)."
        } else {
            "Nivel Experto (rieles, señales #, diodo)."
        }
        val prompt = """
$levelShort
Módulo ${module.code}: ${module.title}.
Contexto: ${module.practiceTopicPrompt}
Reglas estrictas:
- Responde SOLO el JSON del esquema, MÁXIMO 150 palabras en total.
- Incluye 3 mediciones numéricas reales en "mediciones".
- NO reveles la solución dentro de "equipo", "mediciones" ni "pregunta".
        """.trimIndent()

        val jsonStr = withTimeout(GEMINI_REQUEST_TIMEOUT_MS) {
            val buf = StringBuilder()
            fastPracticeCaseModel.generateContentStream(prompt).collect { chunk ->
                buf.append(chunk.text.orEmpty())
            }
            buf.toString()
        }
        if (jsonStr.isBlank()) throw IllegalStateException("No se pudo generar el caso de práctica.")

        val json = JSONObject(jsonStr)
        val equipment = json.optString("equipo").trim()
        val measArray = json.optJSONArray("mediciones")
        val measurements = buildList {
            if (measArray != null) {
                for (i in 0 until measArray.length()) {
                    val item = measArray.optString(i).trim()
                    if (item.isNotBlank()) add(item)
                }
            }
        }
        val question = json.optString("pregunta").trim()
        val referenceSolution = json.optString("solucionReferencia").trim()

        if (equipment.isBlank() || question.isBlank()) {
            throw IllegalStateException("El JSON del caso de práctica llegó incompleto.")
        }

        return SavedPracticeCase(
            moduleId = module.id,
            equipmentAndSymptom = equipment,
            measurements = measurements,
            question = question,
            referenceSolution = referenceSolution,
            isLocalFastMode = false,
            generatedAt = System.currentTimeMillis()
        )
    }

    suspend fun evaluateAcademyAnswer(
        module: AcademyModule,
        practiceCase: SavedPracticeCase,
        studentAnswer: String,
        skillLevel: TechSkillLevel = TechSkillLevel.APPRENTICE
    ): PracticeEvaluationResult {
        val levelShort = if (skillLevel == TechSkillLevel.APPRENTICE) "Modo Aprendiz." else "Modo Experto."
        val prompt = """
$levelShort Módulo ${module.code}: ${module.title}.
Caso: ${practiceCase.toFormattedPromptText()}
Referencia interna: ${practiceCase.referenceSolution.ifBlank { "Evalúa según mediciones" }}
Respuesta del alumno: $studentAnswer

Responde SOLO el JSON del esquema en MÁXIMO 150 palabras totales.
        """.trimIndent()

        val jsonStr = withTimeout(GEMINI_REQUEST_TIMEOUT_MS) {
            val buf = StringBuilder()
            fastPracticeEvalModel.generateContentStream(prompt).collect { chunk ->
                buf.append(chunk.text.orEmpty())
            }
            buf.toString()
        }
        if (jsonStr.isBlank()) throw IllegalStateException("No se pudo evaluar la respuesta.")

        val json = JSONObject(jsonStr)
        val verdict = json.optString("veredicto").trim().ifBlank { "PARCIAL" }
        val summary = json.optString("resumen").trim()
        val resolution = json.optString("resolucion").trim().ifBlank { practiceCase.referenceSolution }

        return PracticeEvaluationResult(
            verdict = verdict,
            summary = summary,
            resolution = resolution,
            isLocalFastMode = false
        )
    }

    suspend fun generateCustomAcademyLesson(
        topic: String,
        skillLevel: TechSkillLevel = TechSkillLevel.APPRENTICE,
        onChunkText: (String) -> Unit
    ): String {
        val prompt = """
${skillLevelDirective(skillLevel)}

Genera una CLASE PERSONALIZADA DE TALLER concisa (máximo 150 palabras) sobre:
"$topic"

Usa estos 4 puntos breves:
1. 🎯 Función y falla típica.
2. 📏 Mediciones clave (V DC / Modo Diodo).
3. 🛠️ Precaución de reemplazo.
4. 🧪 Mini reto con 2 mediciones (sin revelar respuesta).
        """.trimIndent()

        val result = withTimeout(GEMINI_REQUEST_TIMEOUT_MS) {
            val buf = StringBuilder()
            primaryAcademyModel.generateContentStream(prompt).collect { chunk ->
                val d = chunk.text
                if (!d.isNullOrEmpty()) {
                    buf.append(d)
                    onChunkText(buf.toString())
                }
            }
            buf.toString()
        }
        if (result.isBlank()) throw IllegalStateException("No se pudo generar la clase personalizada.")
        return result
    }

    suspend fun analyzeBenchPowerConsumptionStream(
        standbyText: String,
        powerPressText: String,
        voltageText: String,
        notesText: String,
        skillLevel: TechSkillLevel,
        onChunkText: (String) -> Unit
    ): String {
        val prompt = """
${skillLevelDirective(skillLevel)}

Analiza este comportamiento real en FUENTE DE LABORATORIO:
- Voltaje aplicado: $voltageText
- Consumo en reposo (Standby): $standbyText
- Consumo al presionar botón Power: $powerPressText
- Síntomas / modelo / observaciones: ${notesText.ifBlank { "Sin observaciones adicionales" }}

Responde en español con este formato concreto:
1. 🔍 Etapa exacta de la secuencia donde se detuvo (G3, S5, S3 o S0) y por qué ese amperaje apunta ahí.
2. 📏 Qué puntos exactos medir primero con el multímetro (especificando V DC o Modo Diodo ->|- y valores esperados).
3. ⚠️ Precauciones antes de inyectar corriente o cambiar componentes.
        """.trimIndent()

        val models = listOf(primaryAcademyModel)
        val attempts = listOf(
            Triple<String, Long, suspend (GenerativeModel) -> String>("gemini-3.5-flash-lite", GEMINI_REQUEST_TIMEOUT_MS) { m ->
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
        if (result.isBlank()) throw IllegalStateException("No se pudo analizar el consumo con IA.")
        return result
    }

    suspend fun lookupIcComponentWithAiStream(
        partNumberQuery: String,
        skillLevel: TechSkillLevel,
        onChunkText: (String) -> Unit
    ): String {
        val prompt = """
${skillLevelDirective(skillLevel)}

El técnico busca información de taller sobre este integrado, MOSFET o regulador SMD:
Matrícula o código consultado: "$partNumberQuery"

Entrega en español una ficha técnica práctica y honesta (si la matrícula es ambigua por código corto SMD, indícalo claramente):
1. 🧩 Función probable en placa madre (ej. Charger, Buck 3.3V/5V, MOSFET Canal P/N, DrMOS, LDO, BIOS 1.8V/3.3V) y encapsulado habitual.
2. 📌 Pines críticos para medir con multímetro (voltajes esperados y prueba en Modo Diodo).
3. 🔁 Reemplazos compatibles comunes en placas de deshuese y advertencias de compatibilidad (ej. voltaje Gate, canal P vs N, 1.8V vs 3.3V).
        """.trimIndent()

        val models = listOf(primaryAcademyModel)
        val attempts = listOf(
            Triple<String, Long, suspend (GenerativeModel) -> String>("gemini-3.5-flash-lite", GEMINI_REQUEST_TIMEOUT_MS) { m ->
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
        if (result.isBlank()) throw IllegalStateException("No se pudo consultar la matrícula con IA.")
        return result
    }

    fun parseSections(rawText: String): List<DiagnosticSection> {
        val markers = (1..7).map { "===SECCION_$it===" }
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
