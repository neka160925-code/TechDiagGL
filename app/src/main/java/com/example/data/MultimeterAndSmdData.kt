package com.example.data

import java.text.DecimalFormat
import kotlin.math.pow

data class SmdDecodeResult(
    val inputCode: String,
    val formattedValue: String,
    val rawOhms: Double?,
    val formula: String,
    val systemType: String,
    val workshopNote: String,
    val isValid: Boolean
)

data class RailMultimeterReference(
    val id: String,
    val chipLabel: String,
    val railTitle: String,
    val dcVoltage: String,
    val dcCheckCondition: String,
    val diodeDrop: String,
    val normalOhmsRange: String,
    val realShortThreshold: String,
    val clarification: String,
    val isNaturallyLowImpedance: Boolean = false
)

object MultimeterAndSmdData {

    private val eia96BaseValues = mapOf(
        1 to 100, 2 to 102, 3 to 105, 4 to 107, 5 to 110, 6 to 113, 7 to 115, 8 to 118,
        9 to 121, 10 to 124, 11 to 127, 12 to 130, 13 to 133, 14 to 137, 15 to 140, 16 to 143,
        17 to 147, 18 to 150, 19 to 154, 20 to 158, 21 to 162, 22 to 165, 23 to 169, 24 to 174,
        25 to 178, 26 to 182, 27 to 187, 28 to 191, 29 to 196, 30 to 200, 31 to 205, 32 to 210,
        33 to 215, 34 to 221, 35 to 226, 36 to 232, 37 to 237, 38 to 243, 39 to 249, 40 to 255,
        41 to 261, 42 to 267, 43 to 274, 44 to 280, 45 to 287, 46 to 294, 47 to 301, 48 to 309,
        49 to 316, 50 to 324, 51 to 332, 52 to 340, 53 to 348, 54 to 357, 55 to 365, 56 to 374,
        57 to 383, 58 to 392, 59 to 402, 60 to 412, 61 to 422, 62 to 432, 63 to 442, 64 to 453,
        65 to 464, 66 to 475, 67 to 487, 68 to 499, 69 to 511, 70 to 523, 71 to 536, 72 to 549,
        73 to 562, 74 to 576, 75 to 590, 76 to 604, 77 to 619, 78 to 634, 79 to 649, 80 to 665,
        81 to 681, 82 to 698, 83 to 715, 84 to 732, 85 to 750, 86 to 768, 87 to 787, 88 to 806,
        89 to 825, 90 to 845, 91 to 866, 92 to 887, 93 to 909, 94 to 931, 95 to 953, 96 to 976
    )

    private val eia96Multipliers = mapOf(
        'Z' to 0.001,
        'Y' to 0.01, 'R' to 0.01,
        'X' to 0.1, 'S' to 0.1,
        'A' to 1.0,
        'B' to 10.0, 'H' to 10.0,
        'C' to 100.0,
        'D' to 1000.0,
        'E' to 10000.0,
        'F' to 100000.0
    )

    fun decodeSmdResistorCode(rawInput: String): SmdDecodeResult {
        val code = rawInput.trim().uppercase().replace(" ", "")
        if (code.isEmpty()) {
            return SmdDecodeResult(
                inputCode = "",
                formattedValue = "— Ω",
                rawOhms = null,
                formula = "Escribe un código SMD (ej: 103, 4R7, 000, 1002, 01C).",
                systemType = "Esperando entrada",
                workshopNote = "Compatible con códigos 3 dígitos, 4 dígitos (1%), R/K/M, 000 (Jumper) y EIA-96.",
                isValid = false
            )
        }

        // 1. Jumper 0 Ohm: 0, 00, 000, 0000
        if (code.matches(Regex("^0{1,4}$"))) {
            return SmdDecodeResult(
                inputCode = code,
                formattedValue = "0 Ω (Puente / Jumper)",
                rawOhms = 0.0,
                formula = "Resistencia de puente ~0.00 Ω",
                systemType = "Jumper SMD 0 Ω",
                workshopNote = "Se comporta como fusible de paso o puente de configuración en placa madre. Debe pitar en continuidad (~0.0–0.4 Ω).",
                isValid = true
            )
        }

        // 2. Notación con R, K o M como punto decimal: 4R7, R010, R10, 2K2, 1M5
        val rkmRegex = Regex("""^(\d*)([RKM])(\d+)$""")
        val rkmMatch = rkmRegex.find(code)
        if (rkmMatch != null) {
            val left = rkmMatch.groupValues[1].ifEmpty { "0" }
            val unitChar = rkmMatch.groupValues[2]
            val right = rkmMatch.groupValues[3]
            val numeric = "$left.$right".toDoubleOrNull()
            if (numeric != null) {
                val multiplier = when (unitChar) {
                    "K" -> 1_000.0
                    "M" -> 1_000_000.0
                    else -> 1.0
                }
                val ohms = numeric * multiplier
                val unitDesc = when (unitChar) {
                    "R" -> "Notación R = punto decimal (Ω)"
                    "K" -> "Notación K = punto decimal (kΩ)"
                    else -> "Notación M = punto decimal (MΩ)"
                }
                val note = if (ohms <= 0.2) {
                    "Resistencia Shunt / sensora de corriente (ej. CLR de entrada 19V o batería). Normal medir ~0.0 Ω en escala de ohmios común."
                } else {
                    "Valor bajo/intermedio común en líneas de señal, Gate de MOSFET o protección."
                }
                return SmdDecodeResult(
                    inputCode = code,
                    formattedValue = formatOhms(ohms),
                    rawOhms = ohms,
                    formula = "$numeric ${if (unitChar == "R") "Ω" else "${unitChar}Ω"} = ${formatPlainOhms(ohms)}",
                    systemType = unitDesc,
                    workshopNote = note,
                    isValid = true
                )
            }
        }

        // 3. Formato 3 dígitos EIA estándar (ej. 103 -> 10 * 10^3 = 10 kΩ)
        if (code.matches(Regex("^\\d{3}$"))) {
            val base = code.substring(0, 2).toInt()
            val exp = code.substring(2, 3).toInt()
            val ohms = base * 10.0.pow(exp)
            val note = when {
                ohms >= 1_000_000 -> "Resistencia de alto valor (pull-up RTC / divisor de voltaje de muy bajo consumo)."
                ohms in 1000.0..100000.0 -> "Muy común como pull-up (BIOS, I2C/SMBus, PWRBTN#, señales #) o divisor feedback PWM."
                else -> "Valor bajo típico en serie con compuertas Gate, líneas de datos o amortiguadores."
            }
            return SmdDecodeResult(
                inputCode = code,
                formattedValue = formatOhms(ohms),
                rawOhms = ohms,
                formula = "$base × 10^$exp = ${formatPlainOhms(ohms)}",
                systemType = "Código EIA 3 dígitos (5%)",
                workshopNote = note,
                isValid = true
            )
        }

        // 4. Formato 4 dígitos EIA precisión 1% (ej. 1002 -> 100 * 10^2 = 10 kΩ)
        if (code.matches(Regex("^\\d{4}$"))) {
            val base = code.substring(0, 3).toInt()
            val exp = code.substring(3, 4).toInt()
            val ohms = base * 10.0.pow(exp)
            return SmdDecodeResult(
                inputCode = code,
                formattedValue = formatOhms(ohms),
                rawOhms = ohms,
                formula = "$base × 10^$exp = ${formatPlainOhms(ohms)}",
                systemType = "Código EIA 4 dígitos (1% precisión)",
                workshopNote = "Resistencia de precisión (1%), usada en divisores de feedback VCore/Buck y detección ACDET.",
                isValid = true
            )
        }

        // 5. Código EIA-96 (2 dígitos 01..96 + letra multiplicadora, 1%) ej. 01C = 100 * 100 = 10 kΩ
        if (code.matches(Regex("^\\d{2}[A-Z]$"))) {
            val key = code.substring(0, 2).toIntOrNull()
            val multChar = code[2]
            val baseVal = key?.let { eia96BaseValues[it] }
            val multVal = eia96Multipliers[multChar]
            if (baseVal != null && multVal != null) {
                val ohms = baseVal * multVal
                return SmdDecodeResult(
                    inputCode = code,
                    formattedValue = formatOhms(ohms),
                    rawOhms = ohms,
                    formula = "Tabla EIA-96 [$key -> $baseVal] × $multVal ($multChar) = ${formatPlainOhms(ohms)}",
                    systemType = "Código EIA-96 (1% miniatura 0603)",
                    workshopNote = "Usado en resistencias SMD 0603 de precisión; las letras R/S/X/Y/Z dividen el valor base.",
                    isValid = true
                )
            }
        }

        return SmdDecodeResult(
            inputCode = code,
            formattedValue = "Código no reconocido",
            rawOhms = null,
            formula = "Usa formatos: 3 dígitos (103), 4 dígitos (1002), decimal R/K/M (4R7, R010), 000 o EIA-96 (01C).",
            systemType = "Formato inválido",
            workshopNote = "Si el componente es negro sin texto puede ser una bobina/ferrita FB, o si es marrón claro liso es un capacitor SMD.",
            isValid = false
        )
    }

    private fun formatOhms(ohms: Double): String {
        val df = DecimalFormat("#.###")
        return when {
            ohms >= 1_000_000.0 -> "${df.format(ohms / 1_000_000.0)} MΩ"
            ohms >= 1_000.0 -> "${df.format(ohms / 1_000.0)} kΩ"
            else -> "${df.format(ohms)} Ω"
        }
    }

    private fun formatPlainOhms(ohms: Double): String {
        val df = DecimalFormat("#,###.###")
        return "${df.format(ohms)} Ω"
    }

    val multimeterReferences: List<RailMultimeterReference> = listOf(
        RailMultimeterReference(
            id = "vin_19v",
            chipLabel = "19V VIN",
            railTitle = "19V VIN / B+ (Entrada Principal y CLR)",
            dcVoltage = "19.0V – 20.0V DC",
            dcCheckCondition = "Con cargador conectado (punta negra a GND, roja en CLR o Drain del 2do MOSFET).",
            diodeDrop = "0.350V – 0.580V",
            normalOhmsRange = "10 kΩ – MΩ",
            realShortThreshold = "< 0.020V (< 5 Ω)",
            clarification = "La línea principal de 19V nunca tiene baja impedancia natural. Cualquier lectura por debajo de 0.100V en modo diodo (o < 50 Ω) indica capacitor SMD en fuga/corto o MOSFET perforado.",
            isNaturallyLowImpedance = false
        ),
        RailMultimeterReference(
            id = "alw_3_5",
            chipLabel = "3.3V/5V ALW",
            railTitle = "+3.3V_ALW y +5V_ALW (Fuentes Standby)",
            dcVoltage = "+3.30V / +5.05V DC",
            dcCheckCondition = "Con cargador conectado en las 2 bobinas primarias (en laptops modernas 5V puede habilitarse al pulsar Power).",
            diodeDrop = "0.180V – 0.420V (3.3V) | 0.250V – 0.480V (5V)",
            normalOhmsRange = "300 Ω – kΩ",
            realShortThreshold = "< 0.030V (< 10 Ω)",
            clarification = "3.3V_ALW alimenta al EC, BIOS y PCH standby. Si mide < 0.050V en diodo, suele ser capacitor cerámico en corto o el chip EC/KBC dañado.",
            isNaturallyLowImpedance = false
        ),
        RailMultimeterReference(
            id = "ram_ddr",
            chipLabel = "RAM DDR4/5",
            railTitle = "RAM DDR4 (1.20V) / DDR5 (1.10V VDDQ)",
            dcVoltage = "1.20V (DDR4) | 1.10V (DDR5) | 1.35V (DDR3L)",
            dcCheckCondition = "En estado S3/S0 al encender; recuerda que en DDR5 el voltaje principal de 1.1V se regula dentro del propio módulo (PMIC).",
            diodeDrop = "0.060V – 0.240V (sin módulos insertados)",
            normalOhmsRange = "25 Ω – 250 Ω",
            realShortThreshold = "< 0.008V (< 2 Ω)",
            clarification = "Con módulos RAM puestos la impedancia baja ligeramente; retira los sticks antes de declarar corto en la bobina de RAM. Lectura normal sin RAM > 0.080V.",
            isNaturallyLowImpedance = true
        ),
        RailMultimeterReference(
            id = "bios_spi",
            chipLabel = "BIOS 1.8V/3.3V",
            railTitle = "Chip BIOS SPI (1.8V FW/JW vs 3.3V FV/JV)",
            dcVoltage = "1.80V DC o 3.30V DC (Pin 8 VCC)",
            dcCheckCondition = "Mide Pin 8 (VCC) respecto a Pin 4 (GND) con cargador conectado. Nunca exceder su voltaje nominal con CH341A.",
            diodeDrop = "0.250V – 0.500V (Pin 8 VCC)",
            normalOhmsRange = "> 500 Ω",
            realShortThreshold = "< 0.030V (< 15 Ω)",
            clarification = "Si Pin 8 marca 0.000V en diodo, el propio chip BIOS o la línea 1.8V/3.3V que lo alimenta están aterrizados. Mide también pines CS# (1), DO (2), CLK (6), DI (5).",
            isNaturallyLowImpedance = false
        ),
        RailMultimeterReference(
            id = "vcore_cpu",
            chipLabel = "VCore CPU",
            railTitle = "VCore CPU / iGPU (Bobinas del Procesador)",
            dcVoltage = "0.75V – 1.25V DC (en S0)",
            dcCheckCondition = "Solo aparece al llegar al estado S0 (VR_ON = 3.3V). Oscila dinámicamente según carga del procesador.",
            diodeDrop = "0.004V – 0.035V",
            normalOhmsRange = "1.5 Ω – 25 Ω",
            realShortThreshold = "0.000V – 0.001V (0.0 Ω – 0.3 Ω)",
            clarification = "¡TRAMPA CLÁSICA! Un CPU moderno de alta corriente tiene entre 1.5 Ω y 20 Ω de resistencia natural y HARÁ PITAR el multímetro en continuidad SIN estar dañado. Usa escala de Ohmios (200 Ω) o Modo Diodo fino: 0.012V (8 Ω) es sano; 0.000V (0.1 Ω exactos descontando puntas) es corto real en DrMOS/CPU.",
            isNaturallyLowImpedance = true
        )
    )
}
