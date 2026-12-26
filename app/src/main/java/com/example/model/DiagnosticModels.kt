package com.example.model

data class DiagnosticInput(
    val brand: String = "",
    val model: String = "",
    val motherboardRev: String = "",
    val symptoms: String = "",
    val fanBehavior: String = "",
    val ledBehavior: String = "",
    val labPowerDrawMa: String = "",
    val useWebSearch: Boolean = false
)

data class DiagnosticSection(
    val index: Int,
    val title: String,
    val content: String
)

data class GroundingSource(
    val title: String,
    val uri: String
)

data class DiagnosticReport(
    val id: String,
    val timestamp: Long,
    val brand: String,
    val model: String,
    val motherboardRev: String,
    val symptoms: String,
    val sections: List<DiagnosticSection>,
    val rawText: String,
    val sources: List<GroundingSource> = emptyList(),
    val searchSuggestionsHtml: String? = null,
    val usedWebSearch: Boolean = false,
    val usedWorkshopCasesCount: Int = 0,
    val modelUsed: String = ""
)

data class InterrogationMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class WorkshopCase(
    val id: String,
    val brand: String,
    val model: String,
    val motherboardRev: String,
    val faultSummary: String,
    val replacedComponent: String,
    val measurementNotes: String,
    val timestamp: Long = System.currentTimeMillis()
)

enum class EncyclopediaCategory(val label: String) {
    BSOD("Códigos BSOD"),
    BEEP_BIOS("Pitidos BIOS"),
    LED_CODE("LEDs por Marca")
}

enum class SeverityLevel(val label: String) {
    ALTA("Crítica"),
    MEDIA("Media"),
    BAJA("Leve")
}

data class GuidedSolutionStep(
    val title: String,
    val instructions: List<String>,
    val command: String? = null,
    val commandHint: String? = null
)

data class GlossaryEntry(
    val term: String,
    val plainExplanation: String
)

data class EncyclopediaItem(
    val id: String,
    val category: EncyclopediaCategory,
    val code: String,
    val title: String,
    val vendor: String,
    val meaning: String,
    val failingComponent: String,
    val solutionSteps: List<String>,
    val severity: SeverityLevel = SeverityLevel.MEDIA,
    val guidedSteps: List<GuidedSolutionStep> = emptyList(),
    val glossaryTerms: List<GlossaryEntry> = emptyList()
)

data class VoltageRail(
    val railName: String,
    val nominalVoltage: String,
    val toleranceRange: String,
    val diodeOrResistance: String,
    val originStage: String,
    val symptomsIfMissing: String,
    val group: String
)

data class MultimeterGuideItem(
    val modeName: String,
    val symbol: String,
    val whenToUse: String,
    val safetyRule: String,
    val expectedValues: String,
    val steps: List<String>
)

data class BiosKeyEntry(
    val brand: String,
    val biosKey: String,
    val bootMenuKey: String,
    val recoveryKey: String,
    val diagnosticsKey: String,
    val notes: String
)

data class WindowsCommandItem(
    val id: String,
    val command: String,
    val category: String,
    val summary: String,
    val parameters: List<Pair<String, String>>,
    val scenario: String
)

data class ChecklistStep(
    val id: String,
    val title: String,
    val explanation: String,
    val expectedResult: String
)

data class ChecklistGuide(
    val id: String,
    val title: String,
    val subtitle: String,
    val estimatedTime: String,
    val steps: List<ChecklistStep>
)

data class AppReleaseInfo(
    val tagName: String,
    val releaseName: String,
    val changelog: String,
    val apkDownloadUrl: String?,
    val releasePageUrl: String,
    val apkSizeBytes: Long,
    val publishedAt: String
)

data class AcademyModule(
    val id: String,
    val code: String,
    val title: String,
    val subtitle: String,
    val durationLabel: String,
    val sections: List<Pair<String, String>>,
    val keyRules: List<String>,
    val practiceTopicPrompt: String,
    val technicalWarning: String = "",
    val measurementPoint: String = ""
)

enum class LabelScanSource(val badgeLabel: String) {
    GEMINI_VISION("Gemini Vision"),
    MLKIT_OFFLINE("ML Kit Offline")
}

data class ScannedDeviceInfo(
    val brand: String,
    val model: String,
    val motherboardRev: String,
    val chargerVoltage: String = "",
    val source: LabelScanSource = LabelScanSource.GEMINI_VISION
) {
    fun hasAnyField(): Boolean =
        brand.isNotBlank() || model.isNotBlank() || motherboardRev.isNotBlank() || chargerVoltage.isNotBlank()
}

data class TechNote(
    val id: String,
    val motherboardModel: String,
    val title: String,
    val noteText: String,
    val faultDescription: String = "",
    val measuredVoltage: String = "",
    val solutionApplied: String = "",
    val photoPath: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

enum class TechSkillLevel(
    val storageKey: String,
    val shortLabel: String,
    val badgeText: String,
    val summaryHint: String
) {
    APPRENTICE(
        storageKey = "aprendiz",
        shortLabel = "Aprendiz 🟢",
        badgeText = "MODO APRENDIZ 🟢",
        summaryHint = "Lenguaje cotidiano, analogías claras, glosario y alertas básicas de seguridad."
    ),
    EXPERT(
        storageKey = "experto",
        shortLabel = "Experto ⚡",
        badgeText = "MODO EXPERTO ⚡",
        summaryHint = "Directo a rieles VIN/ALW/VCore, señales # (RSMRST#, SLP_S3#, PLT_RST#) y caídas en diodo."
    );

    companion object {
        fun fromKey(key: String?): TechSkillLevel =
            entries.firstOrNull { it.storageKey.equals(key, ignoreCase = true) } ?: APPRENTICE
    }
}

enum class TechEquipmentMode(
    val storageKey: String,
    val shortLabel: String,
    val badgeText: String,
    val summaryHint: String
) {
    MULTIMETER_AND_CHARGER(
        storageKey = "solo_multimetro_cargador",
        shortLabel = "🧰 Solo Multímetro + Cargador",
        badgeText = "SOLO MULTÍMETRO + CARGADOR",
        summaryHint = "Guías e IA sin fuente de banco ni osciloscopio: solo escalas 20V⎓, ->|-, 🔊, 200 Ω y cargador original."
    ),
    FULL_WORKSHOP(
        storageKey = "taller_completo",
        shortLabel = "🔬 Taller Completo",
        badgeText = "TALLER COMPLETO",
        summaryHint = "Incluye consumo en fuente de laboratorio (mA/A), inyección regulada y mediciones avanzadas."
    );

    companion object {
        fun fromKey(key: String?): TechEquipmentMode =
            entries.firstOrNull { it.storageKey.equals(key, ignoreCase = true) } ?: FULL_WORKSHOP
    }
}

data class IcComponentEntry(
    val id: String,
    val partNumber: String,
    val category: String,
    val packageType: String,
    val apprenticeSummary: String,
    val expertSummary: String,
    val criticalPins: List<Pair<String, String>>,
    val compatibleReplacements: List<String>,
    val replacementNotes: String
)

data class SavedPracticeCase(
    val moduleId: String,
    val equipmentAndSymptom: String,
    val measurements: List<String>,
    val question: String,
    val referenceSolution: String,
    val expectedKeywords: List<String> = emptyList(),
    val isLocalFastMode: Boolean = false,
    val generatedAt: Long = System.currentTimeMillis()
) {
    fun toFormattedPromptText(): String = buildString {
        appendLine("🖥️ Caso: $equipmentAndSymptom")
        appendLine()
        appendLine("📏 Mediciones en mesa:")
        measurements.forEach { m -> appendLine("• $m") }
        appendLine()
        append("❓ Pregunta: $question")
    }.trim()
}

data class PracticeEvaluationResult(
    val verdict: String,
    val summary: String,
    val resolution: String,
    val isLocalFastMode: Boolean = false
) {
    fun toFormattedText(): String = buildString {
        appendLine("Veredicto: $verdict")
        appendLine()
        appendLine(summary)
        appendLine()
        append("🔧 Resolución técnica:\n$resolution")
    }.trim()
}


