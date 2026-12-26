package com.example.util

import android.graphics.Bitmap
import com.example.model.LabelScanSource
import com.example.model.ScannedDeviceInfo
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Locale

object OfflineLabelOcrParser {

    private val brandAliases: List<Pair<Regex, String>> = listOf(
        Regex("""\b(?:hewlett[\s-]?packard|hp\s+inc\.?|hp\s+laptop|hp\s+notebook|hp\b|pavilion|elitebook|probook|envy|victus|omen|zbook|stream)\b""", RegexOption.IGNORE_CASE) to "HP",
        Regex("""\b(?:lenovo|ideapad|thinkpad|thinkbook|legion|yoga\s+\d|loq)\b""", RegexOption.IGNORE_CASE) to "Lenovo",
        Regex("""\b(?:dell|inspiron|latitude|vostro|precision|xps\s+\d|optiplex|alienware)\b""", RegexOption.IGNORE_CASE) to "Dell",
        Regex("""\b(?:asustek|asus|vivobook|zenbook|rog\s+strix|rog\s+zephyrus|tuf\s+gaming|expertbook)\b""", RegexOption.IGNORE_CASE) to "Asus",
        Regex("""\b(?:acer|aspire|nitro\s+\d|predator|swift\s+\d|travelmate|extensa)\b""", RegexOption.IGNORE_CASE) to "Acer",
        Regex("""\b(?:apple|macbook|imac|mac\s+mini)\b""", RegexOption.IGNORE_CASE) to "Apple",
        Regex("""\b(?:micro-star|msi\b|katana|cyborg|stealth|prestige|modern\s+\d{2})\b""", RegexOption.IGNORE_CASE) to "MSI",
        Regex("""\b(?:toshiba|dynabook|satellite|portege|tecra)\b""", RegexOption.IGNORE_CASE) to "Toshiba",
        Regex("""\b(?:samsung|galaxy\s+book)\b""", RegexOption.IGNORE_CASE) to "Samsung",
        Regex("""\b(?:huawei|matebook)\b""", RegexOption.IGNORE_CASE) to "Huawei",
        Regex("""\b(?:sony|vaio)\b""", RegexOption.IGNORE_CASE) to "Sony",
        Regex("""\b(?:gigabyte|aorus|aero\s+\d{2})\b""", RegexOption.IGNORE_CASE) to "Gigabyte",
        Regex("""\b(?:microsoft|surface)\b""", RegexOption.IGNORE_CASE) to "Microsoft",
        Regex("""\b(?:razer|blade\s+\d{2})\b""", RegexOption.IGNORE_CASE) to "Razer",
        Regex("""\b(?:lg\s+gram|lg\s+electronics)\b""", RegexOption.IGNORE_CASE) to "LG",
        Regex("""\b(?:compaq|presario)\b""", RegexOption.IGNORE_CASE) to "Compaq",
        Regex("""\b(?:gateway)\b""", RegexOption.IGNORE_CASE) to "Gateway",
        Regex("""\b(?:xiaomi|redmibook)\b""", RegexOption.IGNORE_CASE) to "Xiaomi"
    )

    private val boardCodePatterns: List<Regex> = listOf(
        // Compal (e.g., LA-K051P, LA-H323P, NBX..., DAH...)
        Regex("""\bLA-[A-Z0-9]{4,6}P?\b""", RegexOption.IGNORE_CASE),
        // LCFC / Lenovo (e.g., NM-D471, NM-C821)
        Regex("""\bNM-[A-Z0-9]{4,6}\b""", RegexOption.IGNORE_CASE),
        // Quanta (e.g., DA0X8AMB6D0, DAG35MB18C0, ZY8)
        Regex("""\bDA0?[A-Z0-9]{2,4}[A-Z0-9]{2}MB[A-Z0-9]{2,4}\b""", RegexOption.IGNORE_CASE),
        // Apple logic board (e.g., 820-00165-A, 820-01598)
        Regex("""\b820-\d{5}(?:-[A-Z0-9]{1,2})?\b""", RegexOption.IGNORE_CASE),
        // Inventec (e.g., 6050A3158801-MB-A02)
        Regex("""\b6050A\d{6,9}(?:-MB-A\d{2})?\b""", RegexOption.IGNORE_CASE),
        // Pegatron / Asus / Clevo / Wistron
        Regex("""\b(?:X\d{3}[A-Z]{1,3}|N\d{3}[A-Z]{1,3})\s*(?:MAIN\s*BOARD|MB)\b""", RegexOption.IGNORE_CASE),
        Regex("""\b(?:BN41|EAX|EBU)\-?[0-9A-Z]{5,9}\b""", RegexOption.IGNORE_CASE),
        Regex("""\b\d{5}-[0-9A-Z]{1,2}\s*(?:448\.|48\.)[0-9A-Z.]+\b""", RegexOption.IGNORE_CASE)
    )

    private val revPattern = Regex(
        """\bREV(?:ISION)?\.?\s*[:#-]?\s*([0-9A-Z]{1,3}(?:\.[0-9A-Z]{1,2})?)\b""",
        RegexOption.IGNORE_CASE
    )

    private val chargerInputPattern = Regex(
        """(?:input|entrada|dc\s*in|rating|power|alimentaci[oó]n)?[^0-9\n]{0,14}(\d{1,2}(?:[.,]\d{1,2})?)\s*V(?:DC|⎓|===|—|==)?\s*[/~\-⎓=+\s]{0,6}(\d{1,2}(?:[.,]\d{1,2})?)\s*A\b""",
        RegexOption.IGNORE_CASE
    )

    private val labeledModelPatterns: List<Regex> = listOf(
        Regex("""(?:model\s*name|nombre\s*de\s*modelo|product\s*name|producto|model\s*no\.?|modelo|reg\s*model|rmn|regulatory\s*model|type|mtm)\s*[:#-]?\s*([A-Z0-9][A-Z0-9\s\-_./()]{2,36})""", RegexOption.IGNORE_CASE)
    )

    private val commercialSeriesPatterns: List<Regex> = listOf(
        Regex("""\b((?:IdeaPad|ThinkPad|ThinkBook|Legion|Yoga|LOQ)\s+[A-Z0-9][A-Z0-9\s\-]{1,24})\b""", RegexOption.IGNORE_CASE),
        Regex("""\b((?:Pavilion|EliteBook|ProBook|Envy|Victus|Omen|ZBook|HP\s+Laptop|HP\s+Notebook)\s+[A-Z0-9][A-Z0-9\s\-]{2,24})\b""", RegexOption.IGNORE_CASE),
        Regex("""\b((?:Inspiron|Latitude|Vostro|Precision|XPS|Alienware)\s+[A-Z0-9][A-Z0-9\s\-]{1,22})\b""", RegexOption.IGNORE_CASE),
        Regex("""\b((?:VivoBook|ZenBook|ExpertBook|ROG\s+\w+|TUF\s+Gaming)\s+[A-Z0-9][A-Z0-9\s\-]{1,22})\b""", RegexOption.IGNORE_CASE),
        Regex("""\b((?:Aspire|Nitro|Predator|Swift|TravelMate|Extensa)\s+[A-Z0-9][A-Z0-9\s\-]{1,22})\b""", RegexOption.IGNORE_CASE),
        Regex("""\b((?:MacBook\s*(?:Air|Pro)?|iMac)\s*(?:A\d{4})?)\b""", RegexOption.IGNORE_CASE),
        Regex("""\b((?:Satellite|MateBook|Galaxy\s+Book|Surface\s+\w+)\s+[A-Z0-9][A-Z0-9\s\-]{1,20})\b""", RegexOption.IGNORE_CASE),
        Regex("""\b(TPN-[A-Z]\d{3}|HSN-[A-Z]\d{2,3}C?|P\d{2,3}[FG]\d{3}|A\d{4}|8[0-3][A-Z0-9]{2}|20[A-Z0-9]{2}|21[A-Z0-9]{2})\b""")
    )

    private val noiseTokenRegex = Regex(
        """^(?:s/?n|sn|serial|fcc|ic\s*id|cmiit|anatel|can\s*ices|mac|uuid|made\s+in|china|vietnam|mexico|ce|ul|rohs|input|output|battery|litio|li-ion|class\s+b).*$""",
        RegexOption.IGNORE_CASE
    )

    suspend fun extractFromBitmap(bitmap: Bitmap): ScannedDeviceInfo = withContext(Dispatchers.IO) {
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        try {
            val image = InputImage.fromBitmap(bitmap, 0)
            val result = recognizer.process(image).await()
            val lines = result.textBlocks
                .flatMap { block -> block.lines }
                .map { it.text.trim() }
                .filter { it.isNotBlank() }
            parseRecognizedLines(lines)
        } finally {
            runCatching { recognizer.close() }
        }
    }

    internal fun parseRecognizedLines(lines: List<String>): ScannedDeviceInfo {
        if (lines.isEmpty()) {
            return ScannedDeviceInfo(
                brand = "",
                model = "",
                motherboardRev = "",
                chargerVoltage = "",
                source = LabelScanSource.MLKIT_OFFLINE
            )
        }

        val fullText = lines.joinToString("\n")
        val brand = detectBrand(fullText)
        val boardRev = detectMotherboardRev(fullText)
        val chargerVoltage = detectChargerVoltage(fullText)
        val model = detectModel(lines, fullText, brand, boardRev)

        return ScannedDeviceInfo(
            brand = brand,
            model = model,
            motherboardRev = boardRev,
            chargerVoltage = chargerVoltage,
            source = LabelScanSource.MLKIT_OFFLINE
        )
    }

    private fun detectBrand(fullText: String): String {
        for ((regex, canonical) in brandAliases) {
            if (regex.containsMatchIn(fullText)) {
                return canonical
            }
        }
        return ""
    }

    private fun detectMotherboardRev(fullText: String): String {
        for (pattern in boardCodePatterns) {
            val match = pattern.find(fullText) ?: continue
            val code = match.value.trim().uppercase(Locale.US)
            val revMatch = revPattern.find(fullText)
            val revSuffix = revMatch?.groupValues?.getOrNull(1)?.trim()?.uppercase(Locale.US)
            return if (!revSuffix.isNullOrBlank() && !code.contains("REV")) {
                "$code Rev $revSuffix"
            } else {
                code
            }
        }
        return ""
    }

    private fun detectChargerVoltage(fullText: String): String {
        val matches = chargerInputPattern.findAll(fullText).toList()
        for (match in matches) {
            val vRaw = match.groupValues.getOrNull(1)?.replace(',', '.') ?: continue
            val aRaw = match.groupValues.getOrNull(2)?.replace(',', '.') ?: continue
            val vVal = vRaw.toDoubleOrNull() ?: continue
            val aVal = aRaw.toDoubleOrNull() ?: continue
            if (vVal in 5.0..28.0 && aVal in 0.5..18.0) {
                return "${vRaw}V ${aRaw}A"
            }
        }
        return ""
    }

    private fun detectModel(
        lines: List<String>,
        fullText: String,
        detectedBrand: String,
        detectedBoard: String
    ): String {
        val candidates = linkedSetOf<String>()

        // 1. Commercial series names
        for (pattern in commercialSeriesPatterns) {
            pattern.findAll(fullText).forEach { m ->
                val cleaned = cleanModelCandidate(m.groupValues.getOrNull(1).orEmpty(), detectedBrand, detectedBoard)
                if (cleaned.isNotBlank()) candidates.add(cleaned)
            }
        }

        // 2. Explicit labeled fields (Model:, Product:, RMN:, Type:, MTM:)
        for (line in lines) {
            for (pattern in labeledModelPatterns) {
                val match = pattern.find(line) ?: continue
                val raw = match.groupValues.getOrNull(1).orEmpty()
                val trimmedBeforeNoise = raw.split(Regex("""\b(?:S/?N|SN|FCC|INPUT|DC|REV|MADE|MFG|DATE)\b""", RegexOption.IGNORE_CASE))
                    .firstOrNull().orEmpty()
                val cleaned = cleanModelCandidate(trimmedBeforeNoise, detectedBrand, detectedBoard)
                if (cleaned.isNotBlank()) candidates.add(cleaned)
            }
        }

        if (candidates.isEmpty()) return ""

        val sorted = candidates.toList()
        val primary = sorted.firstOrNull { it.length >= 5 && it.contains(' ') } ?: sorted.first()
        val secondaryCode = sorted.firstOrNull { cand ->
            cand != primary &&
                cand.length in 4..14 &&
                !primary.contains(cand, ignoreCase = true) &&
                cand.any { it.isDigit() }
        }
        return if (secondaryCode != null) {
            "$primary ($secondaryCode)"
        } else {
            primary
        }
    }

    private fun cleanModelCandidate(raw: String, brand: String, board: String): String {
        var cleaned = raw
            .replace(Regex("""\s+"""), " ")
            .trim(' ', ':', '-', '.', '/', '(', ')')

        if (cleaned.length < 3 || cleaned.length > 42) return ""
        if (noiseTokenRegex.matches(cleaned)) return ""
        if (cleaned.equals(brand, ignoreCase = true)) return ""
        if (board.isNotBlank() && cleaned.equals(board, ignoreCase = true)) return ""
        if (!cleaned.any { it.isDigit() } && !cleaned.any { it.isLetter() }) return ""
        if (cleaned.all { it.isDigit() } && cleaned.length > 7) return "" // Likely serial/barcode number

        // Trim trailing punctuation or single stray letters
        cleaned = cleaned.trimEnd('-', ':', '.', ',')
        return cleaned
    }
}
