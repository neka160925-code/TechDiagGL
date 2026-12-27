package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.BuildConfig
import com.example.model.DiagnosticReport
import com.example.model.DiagnosticSection
import com.example.model.GroundingSource
import com.example.model.SavedPracticeCase
import com.example.model.TechEquipmentMode
import com.example.model.TechNote
import com.example.model.TechSkillLevel
import com.example.model.WorkshopCase
import java.io.File
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.techDiagDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "techdiag_gl_datastore"
)

class WorkshopDataStore(private val context: Context) {

    private object Keys {
        val HISTORY_JSON = stringPreferencesKey("diagnostic_history_json")
        val WORKSHOP_CASES_JSON = stringPreferencesKey("workshop_solved_cases_json")
        val CHECKLIST_PROGRESS_JSON = stringPreferencesKey("checklist_progress_json")
        val TRACKED_VERSION_TAG = stringPreferencesKey("tracked_version_tag")
        val ACADEMY_MODULES_JSON = stringPreferencesKey("academy_completed_modules_json")
        val TECH_NOTES_JSON = stringPreferencesKey("workshop_tech_notes_json")
        val SKILL_LEVEL_KEY = stringPreferencesKey("tech_skill_level")
        val EQUIPMENT_MODE_KEY = stringPreferencesKey("tech_equipment_mode")
        val ACADEMY_PRACTICE_CACHE_JSON = stringPreferencesKey("academy_practice_cache_json")
        val USER_GEMINI_API_KEY = stringPreferencesKey("user_gemini_api_key")
    }

    val historyFlow: Flow<List<DiagnosticReport>> = context.techDiagDataStore.data.map { prefs ->
        decodeHistory(prefs[Keys.HISTORY_JSON].orEmpty())
    }

    val workshopCasesFlow: Flow<List<WorkshopCase>> = context.techDiagDataStore.data.map { prefs ->
        decodeWorkshopCases(prefs[Keys.WORKSHOP_CASES_JSON].orEmpty())
    }

    val checklistProgressFlow: Flow<Map<String, Boolean>> = context.techDiagDataStore.data.map { prefs ->
        decodeChecklistProgress(prefs[Keys.CHECKLIST_PROGRESS_JSON].orEmpty())
    }

    val trackedVersionFlow: Flow<String> = context.techDiagDataStore.data.map { prefs ->
        prefs[Keys.TRACKED_VERSION_TAG]?.takeIf { it.isNotBlank() }
            ?: "v${BuildConfig.VERSION_NAME}"
    }

    val completedAcademyModulesFlow: Flow<Set<String>> = context.techDiagDataStore.data.map { prefs ->
        decodeStringSet(prefs[Keys.ACADEMY_MODULES_JSON].orEmpty())
    }

    val techNotesFlow: Flow<List<TechNote>> = context.techDiagDataStore.data.map { prefs ->
        decodeTechNotes(prefs[Keys.TECH_NOTES_JSON].orEmpty())
    }

    val techSkillLevelFlow: Flow<TechSkillLevel> = context.techDiagDataStore.data.map { prefs ->
        TechSkillLevel.fromKey(prefs[Keys.SKILL_LEVEL_KEY])
    }

    val techEquipmentModeFlow: Flow<TechEquipmentMode> = context.techDiagDataStore.data.map { prefs ->
        TechEquipmentMode.fromKey(prefs[Keys.EQUIPMENT_MODE_KEY])
    }

    val userGeminiApiKeyFlow: Flow<String> = context.techDiagDataStore.data.map { prefs ->
        sanitizeApiKey(prefs[Keys.USER_GEMINI_API_KEY])
    }

    suspend fun setSkillLevel(level: TechSkillLevel) {
        context.techDiagDataStore.edit { prefs ->
            prefs[Keys.SKILL_LEVEL_KEY] = level.storageKey
        }
    }

    suspend fun setEquipmentMode(mode: TechEquipmentMode) {
        context.techDiagDataStore.edit { prefs ->
            prefs[Keys.EQUIPMENT_MODE_KEY] = mode.storageKey
        }
    }

    suspend fun setUserGeminiApiKey(rawKey: String) {
        val cleaned = sanitizeApiKey(rawKey)
        context.techDiagDataStore.edit { prefs ->
            if (cleaned.isEmpty()) {
                prefs.remove(Keys.USER_GEMINI_API_KEY)
            } else {
                prefs[Keys.USER_GEMINI_API_KEY] = cleaned
            }
        }
    }

    companion object {
        fun sanitizeApiKey(raw: String?): String {
            if (raw.isNullOrBlank()) return ""
            val cleaned = raw.trim()
                .replace(Regex("[\\s\\u200B-\\u200D\\uFEFF]+"), "")
                .trim('"', '\'')
            if (cleaned.isBlank()) return ""
            val upper = cleaned.uppercase()
            if (upper == "GEMINI_API_KEY_DEFAULT_VALUE" ||
                upper == "YOUR_API_KEY" ||
                upper == "YOUR_GEMINI_API_KEY" ||
                upper == "REPLACE_ME" ||
                upper == "NULL"
            ) {
                return ""
            }
            return cleaned
        }
    }

    suspend fun setTrackedVersion(tag: String) {
        context.techDiagDataStore.edit { prefs ->
            prefs[Keys.TRACKED_VERSION_TAG] = tag.trim()
        }
    }

    suspend fun setAcademyModuleCompleted(moduleId: String, completed: Boolean) {
        context.techDiagDataStore.edit { prefs ->
            val current = decodeStringSet(prefs[Keys.ACADEMY_MODULES_JSON].orEmpty()).toMutableSet()
            if (completed) current.add(moduleId) else current.remove(moduleId)
            val arr = JSONArray()
            current.forEach { arr.put(it) }
            prefs[Keys.ACADEMY_MODULES_JSON] = arr.toString()
        }
    }

    suspend fun getCachedPracticeCase(moduleId: String): SavedPracticeCase? {
        val raw = context.techDiagDataStore.data.first()[Keys.ACADEMY_PRACTICE_CACHE_JSON].orEmpty()
        return decodePracticeCache(raw)[moduleId]
    }

    suspend fun saveCachedPracticeCase(practiceCase: SavedPracticeCase) {
        context.techDiagDataStore.edit { prefs ->
            val current = decodePracticeCache(prefs[Keys.ACADEMY_PRACTICE_CACHE_JSON].orEmpty()).toMutableMap()
            current[practiceCase.moduleId] = practiceCase
            prefs[Keys.ACADEMY_PRACTICE_CACHE_JSON] = encodePracticeCache(current)
        }
    }

    /**
     * Pre-carga la caché local con un caso real por módulo si aún no existe ninguno guardado,
     * garantizando arranque instantáneo 100% offline y 0 cuota consumida de Gemini.
     */
    suspend fun preloadOfflinePracticeCacheIfEmpty(moduleIds: List<String>) {
        context.techDiagDataStore.edit { prefs ->
            val current = decodePracticeCache(prefs[Keys.ACADEMY_PRACTICE_CACHE_JSON].orEmpty()).toMutableMap()
            var changed = false
            moduleIds.forEach { modId ->
                if (!current.containsKey(modId)) {
                    current[modId] = OfflineAcademyPracticeCases.getLocalCase(modId, 0)
                    changed = true
                }
            }
            if (changed) {
                prefs[Keys.ACADEMY_PRACTICE_CACHE_JSON] = encodePracticeCache(current)
            }
        }
    }

    suspend fun saveDiagnosticReport(report: DiagnosticReport) {
        context.techDiagDataStore.edit { prefs ->
            val current = decodeHistory(prefs[Keys.HISTORY_JSON].orEmpty()).toMutableList()
            current.removeAll { it.id == report.id }
            current.add(0, report)
            val trimmed = current.take(50)
            prefs[Keys.HISTORY_JSON] = encodeHistory(trimmed)
        }
    }

    suspend fun deleteDiagnosticReport(reportId: String) {
        context.techDiagDataStore.edit { prefs ->
            val current = decodeHistory(prefs[Keys.HISTORY_JSON].orEmpty())
                .filterNot { it.id == reportId }
            prefs[Keys.HISTORY_JSON] = encodeHistory(current)
        }
    }

    suspend fun clearHistory() {
        context.techDiagDataStore.edit { prefs ->
            prefs[Keys.HISTORY_JSON] = "[]"
        }
    }

    suspend fun saveWorkshopCase(workshopCase: WorkshopCase) {
        context.techDiagDataStore.edit { prefs ->
            val current = decodeWorkshopCases(prefs[Keys.WORKSHOP_CASES_JSON].orEmpty()).toMutableList()
            current.removeAll { it.id == workshopCase.id }
            current.add(0, workshopCase)
            prefs[Keys.WORKSHOP_CASES_JSON] = encodeWorkshopCases(current.take(100))
        }
    }

    suspend fun deleteWorkshopCase(caseId: String) {
        context.techDiagDataStore.edit { prefs ->
            val current = decodeWorkshopCases(prefs[Keys.WORKSHOP_CASES_JSON].orEmpty())
                .filterNot { it.id == caseId }
            prefs[Keys.WORKSHOP_CASES_JSON] = encodeWorkshopCases(current)
        }
    }

    suspend fun saveTechNote(note: TechNote) {
        context.techDiagDataStore.edit { prefs ->
            val current = decodeTechNotes(prefs[Keys.TECH_NOTES_JSON].orEmpty()).toMutableList()
            current.removeAll { it.id == note.id }
            current.add(0, note)
            prefs[Keys.TECH_NOTES_JSON] = encodeTechNotes(current.take(150))
        }
    }

    suspend fun deleteTechNote(noteId: String) {
        var removedPhotoPath: String? = null
        context.techDiagDataStore.edit { prefs ->
            val current = decodeTechNotes(prefs[Keys.TECH_NOTES_JSON].orEmpty())
            removedPhotoPath = current.firstOrNull { it.id == noteId }?.photoPath
            prefs[Keys.TECH_NOTES_JSON] = encodeTechNotes(current.filterNot { it.id == noteId })
        }
        removedPhotoPath?.let { path ->
            runCatching { File(path).delete() }
        }
    }

    suspend fun toggleChecklistStep(stepId: String, checked: Boolean) {
        context.techDiagDataStore.edit { prefs ->
            val current = decodeChecklistProgress(prefs[Keys.CHECKLIST_PROGRESS_JSON].orEmpty())
                .toMutableMap()
            current[stepId] = checked
            prefs[Keys.CHECKLIST_PROGRESS_JSON] = encodeChecklistProgress(current)
        }
    }

    suspend fun resetChecklistSteps(stepIds: List<String>) {
        context.techDiagDataStore.edit { prefs ->
            val current = decodeChecklistProgress(prefs[Keys.CHECKLIST_PROGRESS_JSON].orEmpty())
                .toMutableMap()
            stepIds.forEach { current.remove(it) }
            prefs[Keys.CHECKLIST_PROGRESS_JSON] = encodeChecklistProgress(current)
        }
    }

    suspend fun findSimilarWorkshopCases(
        brand: String,
        model: String,
        symptoms: String,
        limit: Int = 5
    ): List<WorkshopCase> {
        val allCases = workshopCasesFlow.first()
        if (allCases.isEmpty()) return emptyList()

        val queryTokens = buildSet {
            addAll(tokenize(brand))
            addAll(tokenize(model))
            addAll(tokenize(symptoms))
        }

        val scored = allCases.map { item ->
            val itemTokens = buildSet {
                addAll(tokenize(item.brand))
                addAll(tokenize(item.model))
                addAll(tokenize(item.motherboardRev))
                addAll(tokenize(item.faultSummary))
                addAll(tokenize(item.replacedComponent))
            }
            var score = queryTokens.intersect(itemTokens).size
            if (brand.isNotBlank() && item.brand.equals(brand.trim(), ignoreCase = true)) {
                score += 3
            }
            if (model.isNotBlank() && item.model.contains(model.trim(), ignoreCase = true)) {
                score += 5
            }
            item to score
        }

        val matches = scored.filter { it.second > 0 }
            .sortedByDescending { it.second }
            .map { it.first }
            .take(limit)

        return if (matches.isNotEmpty()) matches else allCases.take(minOf(3, limit))
    }

    private fun tokenize(text: String): List<String> =
        text.lowercase()
            .split(Regex("[^a-z0-9áéíóúñ]+"))
            .filter { it.length >= 3 }

    private fun encodeHistory(items: List<DiagnosticReport>): String {
        val array = JSONArray()
        items.forEach { report ->
            val obj = JSONObject().apply {
                put("id", report.id)
                put("timestamp", report.timestamp)
                put("brand", report.brand)
                put("model", report.model)
                put("motherboardRev", report.motherboardRev)
                put("symptoms", report.symptoms)
                put("rawText", report.rawText)
                put("usedWebSearch", report.usedWebSearch)
                put("usedWorkshopCasesCount", report.usedWorkshopCasesCount)
                put("modelUsed", report.modelUsed)
                put("searchSuggestionsHtml", report.searchSuggestionsHtml ?: JSONObject.NULL)
                put("sections", JSONArray().apply {
                    report.sections.forEach { sec ->
                        put(JSONObject().apply {
                            put("index", sec.index)
                            put("title", sec.title)
                            put("content", sec.content)
                        })
                    }
                })
                put("sources", JSONArray().apply {
                    report.sources.forEach { src ->
                        put(JSONObject().apply {
                            put("title", src.title)
                            put("uri", src.uri)
                        })
                    }
                })
            }
            array.put(obj)
        }
        return array.toString()
    }

    private fun decodeHistory(raw: String): List<DiagnosticReport> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).map { i ->
                val obj = array.getJSONObject(i)
                val secArray = obj.optJSONArray("sections") ?: JSONArray()
                val sections = (0 until secArray.length()).map { s ->
                    val sec = secArray.getJSONObject(s)
                    DiagnosticSection(
                        index = sec.optInt("index", s + 1),
                        title = sec.optString("title"),
                        content = sec.optString("content")
                    )
                }
                val srcArray = obj.optJSONArray("sources") ?: JSONArray()
                val sources = (0 until srcArray.length()).map { s ->
                    val src = srcArray.getJSONObject(s)
                    GroundingSource(
                        title = src.optString("title"),
                        uri = src.optString("uri")
                    )
                }
                DiagnosticReport(
                    id = obj.optString("id"),
                    timestamp = obj.optLong("timestamp"),
                    brand = obj.optString("brand"),
                    model = obj.optString("model"),
                    motherboardRev = obj.optString("motherboardRev"),
                    symptoms = obj.optString("symptoms"),
                    sections = sections,
                    rawText = obj.optString("rawText"),
                    sources = sources,
                    searchSuggestionsHtml = obj.optString("searchSuggestionsHtml")
                        .takeIf { it.isNotBlank() && it != "null" },
                    usedWebSearch = obj.optBoolean("usedWebSearch", false),
                    usedWorkshopCasesCount = obj.optInt("usedWorkshopCasesCount", 0),
                    modelUsed = obj.optString("modelUsed")
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeWorkshopCases(items: List<WorkshopCase>): String {
        val array = JSONArray()
        items.forEach { item ->
            array.put(JSONObject().apply {
                put("id", item.id)
                put("brand", item.brand)
                put("model", item.model)
                put("motherboardRev", item.motherboardRev)
                put("faultSummary", item.faultSummary)
                put("replacedComponent", item.replacedComponent)
                put("measurementNotes", item.measurementNotes)
                put("timestamp", item.timestamp)
            })
        }
        return array.toString()
    }

    private fun decodeWorkshopCases(raw: String): List<WorkshopCase> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).map { i ->
                val obj = array.getJSONObject(i)
                WorkshopCase(
                    id = obj.optString("id"),
                    brand = obj.optString("brand"),
                    model = obj.optString("model"),
                    motherboardRev = obj.optString("motherboardRev"),
                    faultSummary = obj.optString("faultSummary"),
                    replacedComponent = obj.optString("replacedComponent"),
                    measurementNotes = obj.optString("measurementNotes"),
                    timestamp = obj.optLong("timestamp")
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeChecklistProgress(map: Map<String, Boolean>): String {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        return obj.toString()
    }

    private fun decodeChecklistProgress(raw: String): Map<String, Boolean> {
        if (raw.isBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            val result = mutableMapOf<String, Boolean>()
            obj.keys().forEach { key ->
                result[key] = obj.optBoolean(key, false)
            }
            result
        }.getOrDefault(emptyMap())
    }

    private fun decodeStringSet(raw: String): Set<String> {
        if (raw.isBlank()) return emptySet()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { arr.optString(it).takeIf { s -> s.isNotBlank() } }.toSet()
        }.getOrDefault(emptySet())
    }

    private fun encodeTechNotes(items: List<TechNote>): String {
        val array = JSONArray()
        items.forEach { note ->
            array.put(JSONObject().apply {
                put("id", note.id)
                put("motherboardModel", note.motherboardModel)
                put("title", note.title)
                put("noteText", note.noteText)
                put("faultDescription", note.faultDescription)
                put("measuredVoltage", note.measuredVoltage)
                put("solutionApplied", note.solutionApplied)
                put("photoPath", note.photoPath ?: JSONObject.NULL)
                put("timestamp", note.timestamp)
            })
        }
        return array.toString()
    }

    private fun decodeTechNotes(raw: String): List<TechNote> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).map { i ->
                val obj = array.getJSONObject(i)
                TechNote(
                    id = obj.optString("id"),
                    motherboardModel = obj.optString("motherboardModel"),
                    title = obj.optString("title"),
                    noteText = obj.optString("noteText"),
                    faultDescription = obj.optString("faultDescription"),
                    measuredVoltage = obj.optString("measuredVoltage"),
                    solutionApplied = obj.optString("solutionApplied"),
                    photoPath = obj.optString("photoPath").takeIf { it.isNotBlank() && it != "null" },
                    timestamp = obj.optLong("timestamp")
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun encodePracticeCache(map: Map<String, SavedPracticeCase>): String {
        val root = JSONObject()
        map.forEach { (moduleId, item) ->
            root.put(
                moduleId,
                JSONObject().apply {
                    put("moduleId", item.moduleId)
                    put("equipmentAndSymptom", item.equipmentAndSymptom)
                    put("measurements", JSONArray().apply { item.measurements.forEach { put(it) } })
                    put("question", item.question)
                    put("referenceSolution", item.referenceSolution)
                    put("expectedKeywords", JSONArray().apply { item.expectedKeywords.forEach { put(it) } })
                    put("isLocalFastMode", item.isLocalFastMode)
                    put("generatedAt", item.generatedAt)
                }
            )
        }
        return root.toString()
    }

    private fun decodePracticeCache(raw: String): Map<String, SavedPracticeCase> {
        if (raw.isBlank()) return emptyMap()
        return runCatching {
            val root = JSONObject(raw)
            val result = mutableMapOf<String, SavedPracticeCase>()
            root.keys().forEach { key ->
                val obj = root.optJSONObject(key) ?: return@forEach
                val measArr = obj.optJSONArray("measurements") ?: JSONArray()
                val measurements = (0 until measArr.length())
                    .mapNotNull { measArr.optString(it).takeIf { s -> s.isNotBlank() } }
                val kwArr = obj.optJSONArray("expectedKeywords") ?: JSONArray()
                val keywords = (0 until kwArr.length())
                    .mapNotNull { kwArr.optString(it).takeIf { s -> s.isNotBlank() } }
                val symptom = obj.optString("equipmentAndSymptom").trim()
                val question = obj.optString("question").trim()
                if (symptom.isNotBlank() && question.isNotBlank()) {
                    result[key] = SavedPracticeCase(
                        moduleId = obj.optString("moduleId", key),
                        equipmentAndSymptom = symptom,
                        measurements = measurements,
                        question = question,
                        referenceSolution = obj.optString("referenceSolution").trim(),
                        expectedKeywords = keywords,
                        isLocalFastMode = obj.optBoolean("isLocalFastMode", false),
                        generatedAt = obj.optLong("generatedAt", 0L)
                    )
                }
            }
            result
        }.getOrDefault(emptyMap())
    }
}
