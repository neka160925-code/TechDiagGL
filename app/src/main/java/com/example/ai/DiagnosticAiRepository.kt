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
import com.example.model.TechEquipmentMode
import com.example.model.TechSkillLevel
import com.example.model.WorkshopCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "DiagnosticAiRepo"
private const val SHORT_REQUEST_TIMEOUT_MS = 12_000L
private const val VISION_REQUEST_TIMEOUT_MS = 25_000L
private const val DIAGNOSTIC_STREAM_TIMEOUT_MS = 45_000L

data class DiagnosticStreamUpdate(
    val rawText: String,
    val sections: List<DiagnosticSection>,
    val sources: List<GroundingSource>,
    val searchSuggestionsHtml: String?,
    val usedWebSearch: Boolean,
    val modelUsed: String
)

class DiagnosticAiRepository(
    private val userApiKeyProvider: () -> String
) {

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

        private const val LABEL_VISION_SYSTEM_PROMPT =
            "Eres un lector óptico experto en hardware de laptops, PCs y placas madre. " +
                "Sabes leer etiquetas traseras con letra diminuta, bajo contraste y muchos códigos mezclados, " +
                "y distinguir el modelo real del número de serie (S/N), FCC ID, IC ID, MAC o normas regulatorias."

        private const val SCHEMATIC_VISION_SYSTEM_PROMPT =
            "Eres un mentor experto en lectura de esquemáticos electrónicos de placas madre de laptops y PCs. " +
                "Explicas diagramas PDF en español claro y práctico, leyendo nombres reales de pines, integrados (PU/U), " +
                "MOSFETs (PQ), bobinas (PL), resistencias (PR), rieles (VIN, B+, EN, VOUT, PGOOD, GND) y guiando exactamente " +
                "dónde apoyar las puntas del multímetro para verificar si el circuito funciona."

        private const val ACADEMY_SYSTEM_PROMPT =
            "Eres instructor sénior de electrónica de placas madre en español. Explica con precisión, mediciones numéricas de multímetro/fuente y concisión."

        private fun skillLevelDirective(skillLevel: TechSkillLevel): String = when (skillLevel) {
            TechSkillLevel.APPRENTICE ->
                "NIVEL DEL TÉCNICO: MODO APRENDIZ 🟢. Explica cada paso con lenguaje cotidiano, analogías claras (ej. presión de agua para voltaje, cortocircuito como atajo directo a tierra), alertas básicas de seguridad (desconectar batería/cargador, no inyectar 19V en líneas bajas) y un glosario amplio sin asumir conocimientos previos."
            TechSkillLevel.EXPERT ->
                "NIVEL DEL TÉCNICO: MODO EXPERTO ⚡. Omite analogías básicas y ve directo al grano: arquitectura de placa madre, rieles de energía (VIN, B+, 3.3V/5V ALW, VDDQ, VCore), señales de control (ACDET, RSMRST#, PM_SLP_S4#, SLP_S3#, VR_ON, PLT_RST#), caídas de tensión esperadas en modo diodo (0.xxx V), y puntos críticos de medición."
        }

        private fun equipmentModeDirective(equipmentMode: TechEquipmentMode): String = when (equipmentMode) {
            TechEquipmentMode.MULTIMETER_AND_CHARGER ->
                """
EQUIPO DISPONIBLE EN MESA (REGLA ESTRICTA): 🧰 SOLO MULTÍMETRO ESTÁNDAR + CARGADOR ORIGINAL.
- El técnico NO tiene fuente de laboratorio (ni amperímetro de banco) y NO tiene osciloscopio.
- PROHIBIDO pedirle medir consumos en miliamperios (mA / A) en fuente de banco o ver ondas en osciloscopio.
- Adapta TODOS los pasos exclusivamente a 3 fases con herramientas básicas:
  1) Medición en frío (sin energía): Continuidad (🔊), Escala de Diodos (->|-) y Ohmios bajos (200 Ω) comparando impedancias en bobinas y condensadores.
  2) Seguimiento en caliente (con cargador original): Voltaje DC (20V⎓) desde Jack 19V -> compuertas de MOSFETs de entrada -> resistencia sensor (PR) -> 3.3V/5V Always -> Pin 8 BIOS y botón de encendido.
  3) Detección segura de cortos sin fuente de banco: comparación de baja resistencia (200 Ω) o módulo regulador económico Step-Down ajustado a MÁXIMO 1.2V / 1.2A (advirtiendo NUNCA aplicar 19V ni 5V directo en líneas de CPU o RAM).
                """.trimIndent()
            TechEquipmentMode.FULL_WORKSHOP ->
                "EQUIPO DISPONIBLE EN MESA: 🔬 TALLER COMPLETO (multímetro, fuente de laboratorio regulable con lectura de mA/A, estación de calor y herramientas completas)."
        }

        private fun labelSchemaJson(): JSONObject = JSONObject()
            .put("type", "OBJECT")
            .put(
                "properties",
                JSONObject()
                    .put(
                        "marca",
                        JSONObject()
                            .put("type", "STRING")
                            .put("description", "Marca del fabricante (ej. HP, Lenovo, Dell, Asus, Acer, Apple, MSI). Cadena vacía si no aparece.")
                    )
                    .put(
                        "modelo",
                        JSONObject()
                            .put("type", "STRING")
                            .put("description", "Modelo comercial combinado con el código/número de modelo exacto de la etiqueta (ej. IdeaPad 3 15ADA05 (81W1)). Cadena vacía si no se distingue.")
                    )
                    .put(
                        "placa_rev",
                        JSONObject()
                            .put("type", "STRING")
                            .put("description", "Serigrafía de placa madre y revisión si aparece en la imagen (ej. LA-K051P Rev 1.0). Cadena vacía si no hay placa visible.")
                    )
                    .put(
                        "voltaje_cargador",
                        JSONObject()
                            .put("type", "STRING")
                            .put("description", "Especificación eléctrica de entrada del cargador si aparece en la etiqueta (ej. 19.5V 3.33A). Cadena vacía si no aparece.")
                    )
            )
            .put("required", JSONArray().put("marca").put("modelo").put("placa_rev").put("voltaje_cargador"))

        private fun practiceCaseSchemaJson(): JSONObject = JSONObject()
            .put("type", "OBJECT")
            .put(
                "properties",
                JSONObject()
                    .put("equipo", JSONObject().put("type", "STRING").put("description", "Equipo y síntoma inicial en máximo 25 palabras"))
                    .put(
                        "mediciones",
                        JSONObject()
                            .put("type", "ARRAY")
                            .put("items", JSONObject().put("type", "STRING"))
                            .put("description", "Exactamente 3 lecturas numéricas reales de multímetro o fuente")
                    )
                    .put("pregunta", JSONObject().put("type", "STRING").put("description", "Pregunta técnica corta para el alumno sin revelar la respuesta"))
                    .put("solucionReferencia", JSONObject().put("type", "STRING").put("description", "Solución técnica breve en 1-2 frases para evaluación"))
            )
            .put("required", JSONArray().put("equipo").put("mediciones").put("pregunta").put("solucionReferencia"))

        private fun practiceEvalSchemaJson(): JSONObject = JSONObject()
            .put("type", "OBJECT")
            .put(
                "properties",
                JSONObject()
                    .put(
                        "veredicto",
                        JSONObject()
                            .put("type", "STRING")
                            .put("enum", JSONArray().put("CORRECTO").put("PARCIAL").put("INCORRECTO"))
                            .put("description", "Resultado técnico de la evaluación")
                    )
                    .put("resumen", JSONObject().put("type", "STRING").put("description", "Qué acertó o le faltó al alumno en 1-2 frases"))
                    .put("resolucion", JSONObject().put("type", "STRING").put("description", "Resolución técnica concisa paso a paso"))
            )
            .put("required", JSONArray().put("veredicto").put("resumen").put("resolucion"))
    }

    fun isTimeoutOrQuotaFailure(e: Exception): Boolean {
        if (e is TimeoutCancellationException) return true
        if (e is GeminiApiException) {
            return e.isQuotaOrTransient && !e.requiresSettingsKey
        }
        return false
    }

    suspend fun generateDiagnosticStream(
        input: DiagnosticInput,
        attachedBitmap: Bitmap?,
        similarCases: List<WorkshopCase>,
        skillLevel: TechSkillLevel = TechSkillLevel.APPRENTICE,
        equipmentMode: TechEquipmentMode = TechEquipmentMode.FULL_WORKSHOP,
        onProgress: (DiagnosticStreamUpdate) -> Unit
    ): DiagnosticStreamUpdate {
        val userContent = buildDiagnosticUserContent(input, attachedBitmap, similarCases, skillLevel, equipmentMode)

        suspend fun runAttempt(withSearch: Boolean): DiagnosticStreamUpdate {
            val label = if (withSearch) "$GEMINI_FREE_MODEL + Web" else GEMINI_FREE_MODEL
            val body = GeminiRestClient.buildRequestBody(
                contents = listOf(userContent),
                systemInstructionText = DIAGNOSTIC_SYSTEM_PROMPT,
                enableGoogleSearch = withSearch
            )

            val textBuffer = StringBuilder()
            val collectedSources = linkedMapOf<String, GroundingSource>()
            var renderedSearchHtml: String? = null

            withTimeout(DIAGNOSTIC_STREAM_TIMEOUT_MS) {
                GeminiRestClient.streamGenerateContent(
                    apiKeyRaw = userApiKeyProvider(),
                    requestBody = body,
                    model = GEMINI_FREE_MODEL
                ) { chunk ->
                    if (chunk.textDelta.isNotEmpty()) {
                        textBuffer.append(chunk.textDelta)
                    }
                    if (!chunk.searchSuggestionsHtml.isNullOrBlank()) {
                        renderedSearchHtml = chunk.searchSuggestionsHtml
                    }
                    chunk.groundingSources.forEach { src ->
                        collectedSources[src.uri] = src
                    }
                    if (textBuffer.isNotBlank()) {
                        val currentRaw = textBuffer.toString()
                        onProgress(
                            DiagnosticStreamUpdate(
                                rawText = currentRaw,
                                sections = parseSections(currentRaw),
                                sources = collectedSources.values.toList(),
                                searchSuggestionsHtml = renderedSearchHtml,
                                usedWebSearch = withSearch,
                                modelUsed = label
                            )
                        )
                    }
                }
            }

            val finalRaw = textBuffer.toString()
            return DiagnosticStreamUpdate(
                rawText = finalRaw,
                sections = parseSections(finalRaw),
                sources = collectedSources.values.toList(),
                searchSuggestionsHtml = renderedSearchHtml,
                usedWebSearch = withSearch,
                modelUsed = label
            )
        }

        val finalUpdate = if (input.useWebSearch) {
            try {
                runAttempt(withSearch = true)
            } catch (e: GeminiApiException) {
                if (e.isSearchToolRejection) {
                    Log.w(TAG, "Búsqueda web rechazada en plan gratuito; reintentando directo con $GEMINI_FREE_MODEL")
                    runAttempt(withSearch = false)
                } else {
                    throw e
                }
            }
        } else {
            runAttempt(withSearch = false)
        }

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
        equipmentMode: TechEquipmentMode = TechEquipmentMode.FULL_WORKSHOP,
        onChunkText: (String) -> Unit
    ): String {
        val contents = buildList {
            add(
                GeminiRestClient.buildContent(
                    "user",
                    GeminiRestClient.buildTextPart(
                        "${skillLevelDirective(skillLevel)}\n\n" +
                            "${equipmentModeDirective(equipmentMode)}\n\n" +
                            "Contexto del diagnóstico inicial en mesa:\n$diagnosisContext"
                    )
                )
            )
            add(
                GeminiRestClient.buildContent(
                    "model",
                    GeminiRestClient.buildTextPart(
                        "Entendido. Estoy listo para el Modo Interrogatorio Técnico. Indícame qué primera medición o síntoma verificaste."
                    )
                )
            )
            historyMessages.forEach { msg ->
                add(
                    GeminiRestClient.buildContent(
                        if (msg.isUser) "user" else "model",
                        GeminiRestClient.buildTextPart(msg.text)
                    )
                )
            }
            add(
                GeminiRestClient.buildContent(
                    "user",
                    GeminiRestClient.buildTextPart(userQuestionOrMeasurement)
                )
            )
        }

        suspend fun runTurn(withSearch: Boolean): String {
            val body = GeminiRestClient.buildRequestBody(
                contents = contents,
                systemInstructionText = INTERROGATION_SYSTEM_PROMPT,
                enableGoogleSearch = withSearch
            )
            val buffer = StringBuilder()
            withTimeout(DIAGNOSTIC_STREAM_TIMEOUT_MS) {
                GeminiRestClient.streamGenerateContent(
                    apiKeyRaw = userApiKeyProvider(),
                    requestBody = body,
                    model = GEMINI_FREE_MODEL
                ) { chunk ->
                    if (chunk.textDelta.isNotEmpty()) {
                        buffer.append(chunk.textDelta)
                        onChunkText(buffer.toString())
                    }
                }
            }
            return buffer.toString()
        }

        val reply = if (useWebSearch) {
            try {
                runTurn(withSearch = true)
            } catch (e: GeminiApiException) {
                if (e.isSearchToolRejection) {
                    runTurn(withSearch = false)
                } else {
                    throw e
                }
            }
        } else {
            runTurn(withSearch = false)
        }

        if (reply.isBlank()) {
            throw IllegalStateException("No se recibió respuesta del interrogatorio técnico.")
        }
        return reply
    }

    private fun buildDiagnosticUserContent(
        input: DiagnosticInput,
        bitmap: Bitmap?,
        similarCases: List<WorkshopCase>,
        skillLevel: TechSkillLevel,
        equipmentMode: TechEquipmentMode
    ): JSONObject {
        val sb = StringBuilder()
        sb.appendLine(skillLevelDirective(skillLevel))
        sb.appendLine()
        sb.appendLine(equipmentModeDirective(equipmentMode))
        sb.appendLine()
        sb.appendLine("SOLICITUD DE DIAGNÓSTICO DE LABORATORIO:")
        sb.appendLine("- Marca: ${input.brand.ifBlank { "No especificada" }}")
        sb.appendLine("- Modelo exacto: ${input.model.ifBlank { "No especificado" }}")
        sb.appendLine("- Placa madre / Revisión: ${input.motherboardRev.ifBlank { "No especificada" }}")
        sb.appendLine("- Comportamiento de ventiladores: ${input.fanBehavior.ifBlank { "No especificado" }}")
        sb.appendLine("- Comportamiento de LEDs / códigos: ${input.ledBehavior.ifBlank { "No especificado" }}")
        if (equipmentMode == TechEquipmentMode.FULL_WORKSHOP) {
            sb.appendLine("- Consumo en fuente de laboratorio (mA/A): ${input.labPowerDrawMa.ifBlank { "No medido aún" }}")
        } else {
            sb.appendLine("- Equipo de medición: Solo multímetro estándar (20V⎓, ->|-, 🔊, 200 Ω) + cargador original (SIN fuente de laboratorio ni osciloscopio).")
        }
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

        return if (bitmap != null) {
            GeminiRestClient.buildContent(
                "user",
                GeminiRestClient.buildImagePart(bitmap),
                GeminiRestClient.buildTextPart(sb.toString())
            )
        } else {
            GeminiRestClient.buildContent(
                "user",
                GeminiRestClient.buildTextPart(sb.toString())
            )
        }
    }

    suspend fun extractDeviceInfoFromLabel(bitmap: Bitmap): ScannedDeviceInfo {
        val promptText = """
Analiza cuidadosamente esta fotografía de una etiqueta trasera de laptop/PC o serigrafía de placa madre (aunque haya letras pequeñas, poco contraste o muchos códigos juntos).
Extrae y devuelve ÚNICAMENTE el JSON estructurado con estos 4 campos:
- "marca": Fabricante (ej. HP, Lenovo, Dell, Asus, Acer, Apple, MSI, Toshiba, Huawei, Samsung).
- "modelo": Combina el modelo comercial con el código/número de modelo exacto de la etiqueta (ej. "IdeaPad 3 15ADA05 (81W1)", "Pavilion 15-cw1004la (TPN-Q207)", "Inspiron 15 3511 (P112F)", "MacBook Air A2337"). NO pongas números de serie (S/N), MAC ni códigos FCC/IC.
- "placa_rev": Si ves serigrafía de placa madre, extrae el código exacto y su revisión (ej. "LA-K051P Rev 1.0", "NM-D471 Rev 1.0", "DA0X8AMB6D0", "820-00165-A"). Si es tapa externa sin código de placa, déjalo vacío "".
- "voltaje_cargador": Si lees la entrada eléctrica de cargador (ej. "Input: 19.5V 3.33A", "20V ⎓ 3.25A", "19V === 3.42A"), devuélvelo limpio como "19.5V 3.33A". Si no aparece, déjalo vacío "".
        """.trimIndent()

        val body = GeminiRestClient.buildRequestBody(
            contents = listOf(
                GeminiRestClient.buildContent(
                    "user",
                    GeminiRestClient.buildImagePart(bitmap),
                    GeminiRestClient.buildTextPart(promptText)
                )
            ),
            systemInstructionText = LABEL_VISION_SYSTEM_PROMPT,
            responseMimeType = "application/json",
            responseSchema = labelSchemaJson(),
            maxOutputTokens = 1024
        )

        val rawJson = withTimeout(VISION_REQUEST_TIMEOUT_MS) {
            GeminiRestClient.generateContent(
                apiKeyRaw = userApiKeyProvider(),
                requestBody = body,
                model = GEMINI_FREE_MODEL
            )
        }
        val cleanJson = GeminiRestClient.stripMarkdownJsonFences(rawJson)
        if (cleanJson.isBlank()) {
            throw IllegalStateException("Gemini Vision devolvió una respuesta vacía.")
        }
        val json = JSONObject(cleanJson)
        return ScannedDeviceInfo(
            brand = json.optString("marca").trim(),
            model = json.optString("modelo").trim(),
            motherboardRev = json.optString("placa_rev").trim(),
            chargerVoltage = json.optString("voltaje_cargador").trim(),
            source = com.example.model.LabelScanSource.GEMINI_VISION
        )
    }

    suspend fun explainSchematicPageStream(
        bitmap: Bitmap,
        pageNumber: Int,
        totalPages: Int,
        documentName: String,
        isCroppedRegion: Boolean,
        skillLevel: TechSkillLevel,
        equipmentMode: TechEquipmentMode,
        onChunkText: (String) -> Unit
    ): String {
        val scopeLabel = if (isCroppedRegion) {
            "recorte con zoom de la página $pageNumber de $totalPages"
        } else {
            "página completa $pageNumber de $totalPages"
        }
        val promptText = """
${skillLevelDirective(skillLevel)}
${equipmentModeDirective(equipmentMode)}

Analiza esta imagen de un esquemático PDF de placa madre ($scopeLabel · archivo: "$documentName").
Responde en español claro, directo y estructurado usando EXACTAMENTE estos 3 bloques:

1. 🧩 ¿Qué etapa electrónica es este circuito?
- Identifica la función del bloque visible (ej. Entrada 19V/Charger, Fuente Buck 3.3V/5V Always, VCore CPU, RAM VDDQ, BIOS SPI, Backlight eDP, USB-C PD, Audio, etc.) y cita los integrados o serigrafías principales que alcanzas a leer (PU, PQ, PL, PR, U).

2. ⚡ Puntos clave de voltaje y control (VIN, EN, VOUT, GND)
- Lista los pines, redes o componentes exactos visibles para:
  • VIN / Alimentación de entrada
  • EN / Señal de habilitación o control (ACOK, EN, PGOOD, PG, Gate)
  • VOUT / Salida regulada (bobina PL o pin de salida)
  • GND / Referencia a tierra
  (Si algún texto es demasiado pequeño para leerse con certeza, dilo honestamente y sugiere hacer más zoom sobre esa zona).

3. 📏 Dónde apoyar las puntas del multímetro para comprobar si funciona
- Indica paso a paso la escala exacta del multímetro (20V⎓ DC, Modo Diodo ->|-, Continuidad 🔊 o 200 Ω), dónde poner la Punta Negra ⚫ (COM/GND) y la Punta Roja 🔴 (VΩ) sobre los componentes del diagrama, y qué lectura confirma circuito SANO vs FALLA/CORTO.
        """.trimIndent()

        val body = GeminiRestClient.buildRequestBody(
            contents = listOf(
                GeminiRestClient.buildContent(
                    "user",
                    GeminiRestClient.buildImagePart(bitmap),
                    GeminiRestClient.buildTextPart(promptText)
                )
            ),
            systemInstructionText = SCHEMATIC_VISION_SYSTEM_PROMPT,
            maxOutputTokens = 2048
        )

        val result = withTimeout(VISION_REQUEST_TIMEOUT_MS) {
            val buf = StringBuilder()
            GeminiRestClient.streamGenerateContent(
                apiKeyRaw = userApiKeyProvider(),
                requestBody = body,
                model = GEMINI_FREE_MODEL
            ) { chunk ->
                if (chunk.textDelta.isNotEmpty()) {
                    buf.append(chunk.textDelta)
                    onChunkText(buf.toString())
                }
            }
            buf.toString()
        }
        if (result.isBlank()) {
            throw IllegalStateException("Gemini Vision no devolvió una explicación para esta página del esquemático.")
        }
        return result
    }

    suspend fun generateAcademyPracticeCase(
        module: AcademyModule,
        skillLevel: TechSkillLevel = TechSkillLevel.APPRENTICE,
        equipmentMode: TechEquipmentMode = TechEquipmentMode.FULL_WORKSHOP
    ): SavedPracticeCase {
        val levelShort = if (skillLevel == TechSkillLevel.APPRENTICE) {
            "Nivel Aprendiz (claro y guiado)."
        } else {
            "Nivel Experto (rieles, señales #, diodo)."
        }
        val toolShort = if (equipmentMode == TechEquipmentMode.MULTIMETER_AND_CHARGER) {
            "SOLO Multímetro estándar (20V⎓, ->|-, 🔊, 200 Ω) y cargador original. NO incluyas mediciones de mA de fuente de banco ni osciloscopio."
        } else {
            "Taller completo (multímetro y/o fuente de laboratorio)."
        }
        val prompt = """
$levelShort $toolShort
Módulo ${module.code}: ${module.title}.
Contexto: ${module.practiceTopicPrompt}
Reglas estrictas:
- Responde SOLO el JSON del esquema, MÁXIMO 150 palabras en total.
- Incluye 3 mediciones numéricas reales en "mediciones".
- NO reveles la solución dentro de "equipo", "mediciones" ni "pregunta".
        """.trimIndent()

        val body = GeminiRestClient.buildRequestBody(
            contents = listOf(GeminiRestClient.buildContent("user", GeminiRestClient.buildTextPart(prompt))),
            systemInstructionText = "Instructor de reparación de laptops en español. Devuelve JSON ultra conciso (máximo 150 palabras totales) con mediciones reales de multímetro/fuente.",
            responseMimeType = "application/json",
            responseSchema = practiceCaseSchemaJson(),
            maxOutputTokens = 1024
        )

        val rawJson = withTimeout(SHORT_REQUEST_TIMEOUT_MS) {
            GeminiRestClient.generateContent(
                apiKeyRaw = userApiKeyProvider(),
                requestBody = body,
                model = GEMINI_FREE_MODEL
            )
        }
        val cleanJson = GeminiRestClient.stripMarkdownJsonFences(rawJson)
        if (cleanJson.isBlank()) throw IllegalStateException("No se pudo generar el caso de práctica.")

        val json = JSONObject(cleanJson)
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
        skillLevel: TechSkillLevel = TechSkillLevel.APPRENTICE,
        equipmentMode: TechEquipmentMode = TechEquipmentMode.FULL_WORKSHOP
    ): PracticeEvaluationResult {
        val levelShort = if (skillLevel == TechSkillLevel.APPRENTICE) "Modo Aprendiz." else "Modo Experto."
        val equipShort = if (equipmentMode == TechEquipmentMode.MULTIMETER_AND_CHARGER) {
            "Solo Multímetro estándar (20V⎓, ->|-, 🔊, 200 Ω) y cargador original (NO menciones fuente de banco ni osciloscopio)."
        } else ""
        val prompt = """
$levelShort $equipShort Módulo ${module.code}: ${module.title}.
Caso: ${practiceCase.toFormattedPromptText()}
Referencia interna: ${practiceCase.referenceSolution.ifBlank { "Evalúa según mediciones" }}
Respuesta del alumno: $studentAnswer

Responde SOLO el JSON del esquema en MÁXIMO 150 palabras totales.
        """.trimIndent()

        val body = GeminiRestClient.buildRequestBody(
            contents = listOf(GeminiRestClient.buildContent("user", GeminiRestClient.buildTextPart(prompt))),
            systemInstructionText = "Evaluador técnico de electrónica en español. Responde en JSON ultra conciso (máximo 150 palabras totales).",
            responseMimeType = "application/json",
            responseSchema = practiceEvalSchemaJson(),
            maxOutputTokens = 1024
        )

        val rawJson = withTimeout(SHORT_REQUEST_TIMEOUT_MS) {
            GeminiRestClient.generateContent(
                apiKeyRaw = userApiKeyProvider(),
                requestBody = body,
                model = GEMINI_FREE_MODEL
            )
        }
        val cleanJson = GeminiRestClient.stripMarkdownJsonFences(rawJson)
        if (cleanJson.isBlank()) throw IllegalStateException("No se pudo evaluar la respuesta.")

        val json = JSONObject(cleanJson)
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
        equipmentMode: TechEquipmentMode = TechEquipmentMode.FULL_WORKSHOP,
        onChunkText: (String) -> Unit
    ): String {
        val prompt = """
${skillLevelDirective(skillLevel)}
${equipmentModeDirective(equipmentMode)}

Genera una CLASE PERSONALIZADA DE TALLER concisa (máximo 150 palabras) sobre:
"$topic"

Usa estos 4 puntos breves:
1. 🎯 Función y falla típica.
2. 📏 Mediciones clave (20V⎓ / Diodo ->|- / 200 Ω).
3. 🛠️ Precaución de reemplazo.
4. 🧪 Mini reto con 2 mediciones (sin revelar respuesta).
        """.trimIndent()

        return streamSimplePrompt(
            prompt = prompt,
            systemPrompt = ACADEMY_SYSTEM_PROMPT,
            timeoutMs = 20_000L,
            emptyError = "No se pudo generar la clase personalizada.",
            onChunkText = onChunkText
        )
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

        return streamSimplePrompt(
            prompt = prompt,
            systemPrompt = ACADEMY_SYSTEM_PROMPT,
            timeoutMs = 20_000L,
            emptyError = "No se pudo analizar el consumo con IA.",
            onChunkText = onChunkText
        )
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

        return streamSimplePrompt(
            prompt = prompt,
            systemPrompt = ACADEMY_SYSTEM_PROMPT,
            timeoutMs = 20_000L,
            emptyError = "No se pudo consultar la matrícula con IA.",
            onChunkText = onChunkText
        )
    }

    private suspend fun streamSimplePrompt(
        prompt: String,
        systemPrompt: String,
        timeoutMs: Long,
        emptyError: String,
        onChunkText: (String) -> Unit
    ): String {
        val body = GeminiRestClient.buildRequestBody(
            contents = listOf(GeminiRestClient.buildContent("user", GeminiRestClient.buildTextPart(prompt))),
            systemInstructionText = systemPrompt
        )
        val result = withTimeout(timeoutMs) {
            val buf = StringBuilder()
            GeminiRestClient.streamGenerateContent(
                apiKeyRaw = userApiKeyProvider(),
                requestBody = body,
                model = GEMINI_FREE_MODEL
            ) { chunk ->
                if (chunk.textDelta.isNotEmpty()) {
                    buf.append(chunk.textDelta)
                    onChunkText(buf.toString())
                }
            }
            buf.toString()
        }
        if (result.isBlank()) throw IllegalStateException(emptyError)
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
