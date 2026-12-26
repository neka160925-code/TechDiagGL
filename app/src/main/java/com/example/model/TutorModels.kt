package com.example.model

enum class CircuitNodeStatus {
    ENERGIZED,
    CHECK_POINT,
    FAULT_STOP,
    NO_POWER
}

/**
 * Escala exacta a la que debe apuntar la perilla del multímetro vectorial Canvas.
 */
enum class MeterScaleType(
    val label: String,
    val shortDialCode: String,
    val dialAngleDeg: Float,
    val powerMustBeOff: Boolean,
    val standardLabel: String = label,
    val standardDialCode: String = shortDialCode
) {
    V_DC_20V("V⎓ 20V", "V⎓", -135f, false, "20V⎓ DC", "20V⎓"),
    CONTINUITY("Continuidad 🔊", "🔊", -90f, true, "Continuidad 🔊", "🔊"),
    DIODE("Diodo ->|-", "->|-", -45f, true, "Diodo ->|-", "->|-"),
    OHMS("Ohmios Ω", "Ω", 0f, true, "Ohmios 200 Ω", "200Ω")
}

/**
 * Componente SMD destacado para la tarjeta lado a lado: Dibujo físico en placa (Pin 1 en rojo) vs Símbolo electrónico.
 */
enum class SmdVisualType(
    val shortLabel: String,
    val componentName: String,
    val pcbCode: String,
    val pin1Rule: String,
    val symbolRule: String
) {
    MOSFET_SO8(
        shortLabel = "MOSFET 8 Pines",
        componentName = "MOSFET de Potencia (SO-8 / DFN)",
        pcbCode = "PQ101",
        pin1Rule = "Punto rojo/bisel indica Pin 1 (Source). Pines 1-3 = Source, Pin 4 = Gate, Pines 5-8 = Drain.",
        symbolRule = "Compuerta (G) aislada + diodo interno entre Source (S) y Drain (D)."
    ),
    CAPACITOR_MLCC(
        shortLabel = "Capacitor SMD",
        componentName = "Capacitor Cerámico MLCC (Sin polaridad)",
        pcbCode = "PC104",
        pin1Rule = "Cuerpo café/beige con tapas plateadas. Un lado va a la línea (rojo) y el opuesto a GND.",
        symbolRule = "Dos placas paralelas iguales; bloquea DC y filtra ruido hacia tierra."
    ),
    DIODE_SCHOTTKY(
        shortLabel = "Diodo Schottky",
        componentName = "Diodo Rectificador / Protección TVS",
        pcbCode = "PD201",
        pin1Rule = "Banda/raya marcada en rojo indica el CÁTODO (-). El extremo liso es el ÁNODO (+).",
        symbolRule = "Triángulo (Ánodo +) apuntando hacia barra vertical (Cátodo -)."
    ),
    COIL_INDUCTOR(
        shortLabel = "Bobina SMD",
        componentName = "Inductor / Bobina de Potencia (PL)",
        pcbCode = "PL301",
        pin1Rule = "Cubo gris oscuro (ej. 1R0 / 2R2). Punto rojo marca entrada de fase; continuidad ~0 Ω entre lados.",
        symbolRule = "Arcos en espiral con núcleo; almacena energía magnética en fuentes Buck."
    ),
    RESISTOR_CLR(
        shortLabel = "Sensor CLR",
        componentName = "Resistencia Shunt Sensor de Corriente",
        pcbCode = "PR101 (R010)",
        pin1Rule = "Resistencia ancha negra/verde marcada R010 o R020. Pin 1/lado rojo entra desde 2do MOSFET hacia B+.",
        symbolRule = "Zigzag/rectángulo de muy bajo valor (0.010 Ω) con derivación sensora."
    ),
    BIOS_SPI_8PIN(
        shortLabel = "Chip BIOS SPI",
        componentName = "Memoria Flash BIOS SPI (SOIC-8)",
        pcbCode = "U_BIOS (25Q64)",
        pin1Rule = "Punto/muesca en rojo indica Pin 1 (CS#). Pin 4 = GND y Pin 8 (esquina opuesta) = VCC 1.8V/3.3V.",
        symbolRule = "Bloque IC de 8 pines con reloj CLK (Pin 6), datos DI/DO y alimentación VCC (Pin 8)."
    ),
    EDP_FUSE(
        shortLabel = "Fusible Backlight",
        componentName = "Fusible SMD de Protección eDP (19V)",
        pcbCode = "F1 (P / K)",
        pin1Rule = "Cuerpo blanco/verde muy pequeño junto al conector eDP. Entrada 19V (rojo) hacia salida BL_PWR.",
        symbolRule = "Línea en S dentro de rectángulo; se abre si hay corto en pantalla/flex."
    ),
    USBC_PORT(
        shortLabel = "Puerto USB-C",
        componentName = "Receptáculo USB-C (VBUS, CC1/CC2, D+/D-)",
        pcbCode = "J_USBC1",
        pin1Rule = "4 anclajes gruesos a GND; Pin A1/rojo marca inicio de hilera VBUS y CC1/CC2 de negociación PD.",
        symbolRule = "Conector blindado con pares diferenciales D+/D-, línea VBUS (5V-20V) y canales CC."
    )
}

/**
 * Un bloque interactivo y punto de prueba dentro del diagrama esquemático Canvas (Bloque 2).
 */
data class CircuitFlowStage(
    val label: String,
    val voltageTag: String,
    val status: CircuitNodeStatus,
    val shortNote: String,
    val testPointCode: String = "TP",
    val blackProbeLocation: String = "GND (chasis metálico USB/HDMI)",
    val redProbeLocation: String = "Punto de prueba indicado",
    val faultDiagnosis: String = "Si falta señal aquí, la energía no avanza a la etapa siguiente."
)

/**
 * Un paso práctico numerado de medición en mesa (Bloque 3) acompañado del multímetro vectorial Canvas.
 */
data class MeasurementGuideStep(
    val stepNumber: Int,
    val title: String,
    val toolAndSetting: String,
    val blackProbePlacement: String,
    val redProbePlacement: String,
    val normalReading: String,
    val faultReading: String,
    val safetyWarning: String,
    val expertTip: String = "",
    val meterScale: MeterScaleType = MeterScaleType.V_DC_20V,
    val normalLcdValue: String = "19.04 V",
    val faultLcdValue: String = "0.00 V",
    val isFaultBeep: Boolean = false
)

/**
 * Casilla marcable del checklist interactivo de comprobación (Bloque 4).
 */
data class TutorChecklistItem(
    val id: String,
    val label: String,
    val expectedCheck: String
)

/**
 * Estructura pedagógica unificada de 4 bloques visuales usada tanto en cada módulo
 * del curso como en cada paso/falla del Diagnóstico Guiado.
 */
data class TutorFourBlockContent(
    val simpleExplanationApprentice: String,
    val simpleExplanationExpert: String,
    val analogyTitle: String,
    val analogyText: String,
    val circuitFlowTitle: String,
    val circuitFlowSummary: String,
    val circuitFlowStages: List<CircuitFlowStage>,
    val measurementSteps: List<MeasurementGuideStep>,
    val checklistItems: List<TutorChecklistItem>,
    val glossaryTags: List<String> = emptyList(),
    val featuredSmdComponent: SmdVisualType = SmdVisualType.MOSFET_SO8
)

/**
 * Definición rápida de una sigla de esquemático para el glosario tocable.
 */
data class SchematicTermDef(
    val acronym: String,
    val aliases: List<String> = emptyList(),
    val fullName: String,
    val apprenticeDefinition: String,
    val expertDefinition: String,
    val typicalMeasurement: String
)
