package com.example.data

import com.example.model.CircuitFlowStage
import com.example.model.CircuitNodeStatus
import com.example.model.MeasurementGuideStep
import com.example.model.MeterScaleType
import com.example.model.SmdVisualType
import com.example.model.TutorChecklistItem
import com.example.model.TutorFourBlockContent

/**
 * Contenido visual estructurado de 4 Bloques para los 11 módulos (M0–M10) del Curso de Electrónica.
 * Evita muros de texto y guía paso a paso con analogías, diagramas esquemáticos tocables,
 * multímetro vectorial Canvas y checklists interactivos.
 */
object AcademyTutorContentData {

    fun forModule(moduleId: String): TutorFourBlockContent = byModuleId[moduleId] ?: byModuleId.getValue("m0")

    private val byModuleId: Map<String, TutorFourBlockContent> = mapOf(
        "m0" to TutorFourBlockContent(
            simpleExplanationApprentice = "Antes de tocar un solo chip o cable en la placa madre, debemos dejar la laptop 100% libre de energía y electricidad estática (ESD). Desconectar la batería interna primero evita chispazos que queman la pantalla o el procesador.",
            simpleExplanationExpert = "Protocolo ESD y desenergización total de rieles B+/VBAT previos a intervención en PCB. Descargar capacitores de entrada (10s en PWRBTN#) elimina potencial residual en eDP BL_PWR y líneas LDO.",
            analogyTitle = "Analogía eléctrica: Cortar la llave de agua antes de abrir la tubería",
            analogyText = "Abrir una laptop con la batería conectada es como desenroscar una tubería con agua a toda presión: cualquier roce metálico provoca una fuga directa (corto) que inunda y daña los componentes delicados.",
            circuitFlowTitle = "Secuencia Segura Pre-Medición (0V Residuales)",
            circuitFlowSummary = "Toca cada paso para verificar dónde desconectar energía antes de apoyar herramientas.",
            circuitFlowStages = listOf(
                CircuitFlowStage("Cargador AC", "0.00 V", CircuitNodeStatus.ENERGIZED, "Desenchufa el cargador primero.", "TP1", "Sin puntas aún", "Desconectar enchufe DC", "Dejar el cargador conectado mantiene 19V vivos en toda la entrada."),
                CircuitFlowStage("Batería Interna", "DESCONECTAR", CircuitNodeStatus.CHECK_POINT, "Primer cable interno a desconectar.", "TP2", "Chasis GND", "Conector VBAT (0.00V)", "Un tornillo caído con batería conectada quema el fusible eDP o el PCH."),
                CircuitFlowStage("Botón Power 10s", "DESCARGA", CircuitNodeStatus.ENERGIZED, "Vacía capacitores cargados.", "TP3", "GND placa", "Línea B+ CLR (0.00V)", "Capacitores cargados pueden generar chispa al desconectar el flex eDP."),
                CircuitFlowStage("Placa Segura", "LISTA ESD", CircuitNodeStatus.ENERGIZED, "Lista para inspección y Modo Diodo.", "TP4", "Pulsera ESD", "Tocar chasis metálico", "La estática corporal (ESD) perfora RAM, BIOS o MOSFET sin dejar marca visible.")
            ),
            measurementSteps = listOf(
                MeasurementGuideStep(
                    stepNumber = 1,
                    title = "Confirmar 0.00V residuales en la placa antes de desarmar",
                    toolAndSetting = "Multímetro en Voltaje DC (20V)",
                    blackProbePlacement = "Carcasa metálica de puerto USB o HDMI (Tierra/GND).",
                    redProbePlacement = "Conector de batería (pin positivo rojo) o resistencia sensor CLR.",
                    normalReading = "0.00 V – 0.05 V (placa completamente descargada).",
                    faultReading = "> 1.00 V indica que la batería sigue conectada o falta descargar.",
                    safetyWarning = "⚠️ Desconecta cargador y batería interna ANTES de tocar el flex eDP o quitar tornillos.",
                    expertTip = "Verifica VBAT y B+ en 0.00V antes de pasar a Modo Diodo o manipular el conector eDP.",
                    meterScale = MeterScaleType.V_DC_20V,
                    normalLcdValue = "0.00 V",
                    faultLcdValue = "11.42 V",
                    isFaultBeep = false
                )
            ),
            checklistItems = listOf(
                TutorChecklistItem("m0_c1", "Desconecté el cargador y retiré la batería interna primero", "VBAT = 0.00 V"),
                TutorChecklistItem("m0_c2", "Presioné el botón Power 10 segundos para vaciar capacitores", "B+ = 0.00 V"),
                TutorChecklistItem("m0_c3", "Descargué estática ESD tocando metal y separé tornillos por tamaño", "Mesa ordenada")
            ),
            glossaryTags = listOf("ESD", "GND", "B+", "eDP", "MOSFET", "BIOS"),
            featuredSmdComponent = SmdVisualType.EDP_FUSE
        ),

        "m1" to TutorFourBlockContent(
            simpleExplanationApprentice = "Toda reparación se entiende con 3 conceptos: Voltaje (la presión que empuja la energía), Corriente (el flujo real de electricidad que pasa) y Resistencia (qué tanto cuesta que pase). Un corto es una fuga directa a tierra donde la corriente se dispara.",
            simpleExplanationExpert = "Aplicación práctica de Ley de Ohm (V = I·R) y potencia térmica (P = V·I) en diagnóstico con fuente de laboratorio CC/CV. Un corto en B+ colapsa V_out y activa límite de corriente.",
            analogyTitle = "Analogía de agua: Presión (V), Flujo (A) y Fuga Directa (Corto)",
            analogyText = "Imagina una manguera: Voltaje es la presión del agua, Corriente (Amperios) es cuánta agua sale, y Resistencia es qué tan cerrada está la llave. Un cortocircuito es un agujero gigante al desagüe (GND): la presión cae a casi 0V y toda la corriente escapa calentando el punto roto.",
            circuitFlowTitle = "Cargador 19V ➔ MOSFETs ➔ Sensor CLR ➔ B+ ➔ 3.3V/5V",
            circuitFlowSummary = "Toca cada punto de prueba (TP) para ver la presión (Voltaje) normal y qué pasa si hay fuga.",
            circuitFlowStages = listOf(
                CircuitFlowStage("Cargador 19V", "19.0V", CircuitNodeStatus.ENERGIZED, "Fuente de presión principal.", "TP1", "GND (Chasis USB)", "Pin central DC Jack", "Sin 19V en TP1 el problema es el cargador o el conector DC Jack roto."),
                CircuitFlowStage("MOSFETs Entrada", "19.0V", CircuitNodeStatus.ENERGIZED, "Llaves electrónicas de paso.", "TP2", "GND (Chasis USB)", "Salida Drain 2do MOSFET", "Si entran 19V pero salen 0V, los MOSFETs bloquearon el paso por protección."),
                CircuitFlowStage("Sensor CLR", "R010 · 19V", CircuitNodeStatus.CHECK_POINT, "Mide la corriente que entra a B+.", "CLR", "GND (Chasis USB)", "Resistencia grande R010", "Si hay corto adelante, aquí la presión (V) se desploma y el amperaje se dispara."),
                CircuitFlowStage("Línea Principal B+", "19.0V", CircuitNodeStatus.ENERGIZED, "Tubería principal de la placa.", "B+", "GND (Chasis USB)", "Capacitores PC de B+", "Un capacitor en corto aquí aterriza toda la placa a 0V."),
                CircuitFlowStage("Fuentes 3.3V/5V", "3.3V / 5V", CircuitNodeStatus.ENERGIZED, "Bajan la presión para chips delicados.", "PL301", "GND (Chasis USB)", "Bobina primaria 3.3V", "Sin 3.3V ALW la laptop nunca responde al botón de encendido.")
            ),
            measurementSteps = listOf(
                MeasurementGuideStep(
                    stepNumber = 1,
                    title = "Medir la presión de entrada (19V) en la Resistencia Sensor CLR",
                    toolAndSetting = "Multímetro en Voltaje DC (20V) + Fuente a 19.0V / 1.5A",
                    blackProbePlacement = "Carcasa metálica de puerto USB o HDMI (Tierra/GND).",
                    redProbePlacement = "Resistencia grande R010/R020 (CLR) junto a los 2 MOSFETs de entrada.",
                    normalReading = "19.0V – 20.0V estables (consumo en fuente 0.005A – 0.025A).",
                    faultReading = "0.00V o caída a ~1.2V con corriente clavada al límite (corto en B+).",
                    safetyWarning = "⚠️ Limita SIEMPRE tu fuente de laboratorio a 1.5A máximo al probar placas desconocidas.",
                    expertTip = "Si la fuente entra en modo CC (corriente constante) al instante, mide impedancia en CLR antes de volver a alimentar.",
                    meterScale = MeterScaleType.V_DC_20V,
                    normalLcdValue = "19.04 V",
                    faultLcdValue = "0.85 V",
                    isFaultBeep = false
                ),
                MeasurementGuideStep(
                    stepNumber = 2,
                    title = "Comprobar si existe una fuga directa a tierra (Corto en Ω)",
                    toolAndSetting = "Multímetro en Ohmios (Ω)",
                    blackProbePlacement = "Chasis metálico USB/HDMI (Tierra/GND).",
                    redProbePlacement = "Resistencia sensor CLR (línea B+).",
                    normalReading = "Miles de ohmios (kΩ / MΩ) — sin fuga a tierra.",
                    faultReading = "< 5.0 Ω (ej. 0.4 Ω) confirma cortocircuito real en línea 19V B+.",
                    safetyWarning = "⚠️ SIN CARGADOR NI BATERÍA CONECTADOS antes de medir en escala Ohmios (Ω).",
                    expertTip = "Con P = V² / R, inyectar 1.0V sobre 0.5 Ω disipa 2W justo en el componente culpable (localizable con alcohol isopropílico).",
                    meterScale = MeterScaleType.OHMS,
                    normalLcdValue = "48.2 kΩ",
                    faultLcdValue = "0.4 Ω",
                    isFaultBeep = true
                )
            ),
            checklistItems = listOf(
                TutorChecklistItem("m1_c1", "Medí 19.0V estables en TP1 (DC Jack) y en la resistencia CLR", "19.0V DC"),
                TutorChecklistItem("m1_c2", "Confirmé consumo en reposo bajo en fuente de laboratorio", "0.005A – 0.025A"),
                TutorChecklistItem("m1_c3", "Verifiqué sin energía que B+ no tenga resistencia < 5 Ω a GND", "> 10 kΩ")
            ),
            glossaryTags = listOf("CLR", "B+", "MOSFET", "GND", "ALW", "OCP"),
            featuredSmdComponent = SmdVisualType.RESISTOR_CLR
        ),

        "m2" to TutorFourBlockContent(
            simpleExplanationApprentice = "El multímetro es tus ojos en la placa. Con energía usas Voltaje DC (20V). SIN energía usas Modo Diodo (->|-) para saber si un chip está sano o en corto. ¡Cuidado!: el procesador (VCore) pita en Continuidad aunque esté sano.",
            simpleExplanationExpert = "Diferenciación estricta entre cortocircuito real (< 0.015V / < 1 Ω en rieles altos) y baja impedancia natural en VCore/GPU (2–25 Ω). Polarización inversa en Modo Diodo: ROJA a GND, NEGRA al punto.",
            analogyTitle = "Analogía: Por qué pita el procesador sin estar roto",
            analogyText = "Una autopista de 20 carriles (el procesador VCore) deja pasar muchísimo tráfico con poca resistencia. Si pruebas continuidad ahí, pitará como si fuera un corto aunque esté perfecta; por eso siempre medimos en Modo Diodo u Ohmios exactos.",
            circuitFlowTitle = "Mapa de Medición en Modo Diodo (Placa Apagada)",
            circuitFlowSummary = "Toca cada bobina para ver su caída normal en Modo Diodo (Roja a GND, Negra a la bobina).",
            circuitFlowStages = listOf(
                CircuitFlowStage("Entrada B+ CLR", "> 0.350 V", CircuitNodeStatus.ENERGIZED, "Alta caída normal en diodo.", "TP1", "🔴 ROJA en GND · ⚫ NEGRA en CLR", "En Diodo van invertidas: Negra al punto", "0.000V aquí indica corto real en un capacitor o MOSFET de 19V."),
                CircuitFlowStage("Bobina 3.3V ALW", "> 0.220 V", CircuitNodeStatus.CHECK_POINT, "Riel siempre encendido para EC.", "PL301", "🔴 ROJA en GND", "⚫ NEGRA en bobina PL301", "< 0.030V indica corto en el EC, capacitor o chip LAN/USB."),
                CircuitFlowStage("Bobina RAM", "0.10–0.28V", CircuitNodeStatus.ENERGIZED, "Impedancia media normal.", "PL501", "🔴 ROJA en GND", "⚫ NEGRA en bobina RAM", "0.000V indica módulo RAM en corto o capacitor VDDQ dañado."),
                CircuitFlowStage("Bobina VCore CPU", "2–25 Ω OK", CircuitNodeStatus.CHECK_POINT, "Baja impedancia NORMAL (pita).", "PL801", "🔴 ROJA en GND", "⚫ NEGRA en bobina VCore", "No es corto si marca 3–20 Ω; solo 0.0–0.3 Ω es corto grave.")
            ),
            measurementSteps = listOf(
                MeasurementGuideStep(
                    stepNumber = 1,
                    title = "Medir caída de tensión en Bobina +3.3V_ALW (Modo Diodo)",
                    toolAndSetting = "Multímetro en Modo Diodo (->|-)",
                    blackProbePlacement = "Toca la bobina primaria +3.3V_ALW (PL301) — en Modo Diodo la NEGRA mide el punto.",
                    redProbePlacement = "Fija en Tierra/GND (carcasa metálica USB/HDMI) — polarización inversa.",
                    normalReading = "0.220 V – 0.450 V (línea sana, sin fuga).",
                    faultReading = "0.000 V – 0.025 V (corto real a tierra en riel 3.3V ALW).",
                    safetyWarning = "⚠️ PLACA 100% APAGADA: sin cargador ni batería antes de usar Modo Diodo.",
                    expertTip = "Si marca OL (infinito) la pista o bobina está abierta; si marca < 0.030V abre el jumper PJ para aislar IC vs carga.",
                    meterScale = MeterScaleType.DIODE,
                    normalLcdValue = "0.348 V",
                    faultLcdValue = "0.002 V",
                    isFaultBeep = true
                ),
                MeasurementGuideStep(
                    stepNumber = 2,
                    title = "Distinguir Corto Real vs Baja Impedancia en VCore CPU",
                    toolAndSetting = "Multímetro en Ohmios (Ω) — NO usar Continuidad aquí",
                    blackProbePlacement = "Tierra/GND (carcasa metálica USB).",
                    redProbePlacement = "Bobina grande junto al procesador (VCore).",
                    normalReading = "2.0 Ω – 25.0 Ω (baja impedancia NORMAL del CPU).",
                    faultReading = "0.0 Ω – 0.3 Ω (corto franco en DrMOS o CPU).",
                    safetyWarning = "⚠️ Nunca diagnostiques un CPU quemado solo porque el multímetro pitó en Continuidad.",
                    expertTip = "Procesadores Intel/AMD modernos de bajo voltaje pueden medir 1.8 Ω–6 Ω completamente sanos.",
                    meterScale = MeterScaleType.OHMS,
                    normalLcdValue = "8.4 Ω",
                    faultLcdValue = "0.1 Ω",
                    isFaultBeep = true
                )
            ),
            checklistItems = listOf(
                TutorChecklistItem("m2_c1", "Confirmé placa sin batería ni cargador antes de medir en Diodo", "0.00 V"),
                TutorChecklistItem("m2_c2", "Puse punta ROJA en GND y NEGRA en bobina 3.3V ALW", "> 0.220 V"),
                TutorChecklistItem("m2_c3", "Verifiqué VCore en Ohmios (Ω) para no confundir baja impedancia", "2 Ω – 25 Ω")
            ),
            glossaryTags = listOf("ALW", "VCore", "GND", "SMD", "B+", "EC"),
            featuredSmdComponent = SmdVisualType.COIL_INDUCTOR
        ),

        "m3" to TutorFourBlockContent(
            simpleExplanationApprentice = "En la placa madre hay 4 piezas SMD clave: Capacitores (PC, filtran ruido), Bobinas (PL, almacenan energía), Diodos (PD, solo dejan pasar corriente en un sentido) y MOSFETs (PQ, llaves electrónicas de 8 pines).",
            simpleExplanationExpert = "Verificación en placa de PC/PL/PR/PD y MOSFETs SO-8 (1–3 Source, 4 Gate, 5–8 Drain). Un corto Gate-Source (0 Ω) implica revisar el driver PWM antes de reemplazar el MOSFET.",
            analogyTitle = "Analogía: Válvula antirretorno (Diodo) y Llave de paso (MOSFET)",
            analogyText = "Un Diodo es una puerta giratoria de un solo sentido: si la corriente pasa en ambos sentidos, está roto. Un MOSFET es una llave de agua manejada por el pin 4 (Gate): si el agua pasa sola sin abrir la llave, está perforado.",
            circuitFlowTitle = "Ruta de Componentes SMD en Etapa de Potencia",
            circuitFlowSummary = "Toca cada componente SMD para ver qué pines tocar y cómo saber si está perforado.",
            circuitFlowStages = listOf(
                CircuitFlowStage("Capacitor PC", "NO PITA GND", CircuitNodeStatus.CHECK_POINT, "Un lado a línea, otro a GND.", "PC104", "Extremo GND del capacitor", "Extremo línea 19V", "Causa #1 de corto en 19V: pita a tierra en ambos lados."),
                CircuitFlowStage("MOSFET PQ", "0.48V D-S", CircuitNodeStatus.CHECK_POINT, "Pin 1-3 Source, 4 Gate, 5-8 Drain.", "PQ101", "Pines 5-8 (Drain)", "Pines 1-3 (Source)", "Si pita en ambos sentidos entre Drain y Source está perforado."),
                CircuitFlowStage("Diodo PD", "0.28V / OL", CircuitNodeStatus.ENERGIZED, "Conduce solo en un sentido.", "PD201", "Cátodo (banda roja)", "Ánodo (extremo liso)", "0.000V en ambos sentidos = diodo en corto."),
                CircuitFlowStage("Bobina PL", "0.0 Ω L-L", CircuitNodeStatus.ENERGIZED, "Debe tener continuidad extremo a extremo.", "PL301", "Extremo izquierdo PL", "Extremo derecho PL", "Si marca OL entre sus dos extremos, la bobina está partida.")
            ),
            measurementSteps = listOf(
                MeasurementGuideStep(
                    stepNumber = 1,
                    title = "Probar un MOSFET de 8 pines entre Drain y Source",
                    toolAndSetting = "Multímetro en Modo Diodo (->|-)",
                    blackProbePlacement = "Pines 5–8 (Drain) del MOSFET.",
                    redProbePlacement = "Pines 1–3 (Source — lado del punto rojo Pin 1).",
                    normalReading = "0.450 V – 0.600 V en un sentido y OL al invertir puntas.",
                    faultReading = "0.000 V – 0.010 V en ambos sentidos (MOSFET perforado en corto).",
                    safetyWarning = "⚠️ Sin energía. Antes de cambiar un MOSFET roto, mide si el Pin 4 (Gate) también está en corto.",
                    expertTip = "Si Pin 4 (Gate) marca < 10 Ω a Source/GND, el controlador PWM también suele estar dañado.",
                    meterScale = MeterScaleType.DIODE,
                    normalLcdValue = "0.512 V",
                    faultLcdValue = "0.001 V",
                    isFaultBeep = true
                ),
                MeasurementGuideStep(
                    stepNumber = 2,
                    title = "Verificar un Capacitor Cerámico (PC) en busca de corto",
                    toolAndSetting = "Multímetro en Continuidad (🔊)",
                    blackProbePlacement = "Chasis metálico (GND).",
                    redProbePlacement = "Toca primero un extremo del capacitor PC y luego el otro.",
                    normalReading = "Solo UN lado pita a GND; el otro marca OL o > 0.300V.",
                    faultReading = "AMBOS lados pitan a GND (0.000V) = línea en corto.",
                    safetyWarning = "⚠️ Sin batería ni cargador. Recuerda que varios capacitores en paralelo pitarán si uno falla.",
                    expertTip = "No quites capacitores al azar: usa inyección controlada (1V/1.5A) o alcohol isopropílico para hallar el culpable.",
                    meterScale = MeterScaleType.CONTINUITY,
                    normalLcdValue = "OL (1 lado)",
                    faultLcdValue = "0.0 Ω 🔊",
                    isFaultBeep = true
                )
            ),
            checklistItems = listOf(
                TutorChecklistItem("m3_c1", "Identifiqué Pin 1 (Source) y Pin 4 (Gate) en el MOSFET de 8 pines", "1-3 S · 4 G · 5-8 D"),
                TutorChecklistItem("m3_c2", "Probé Drain-Source en ambos sentidos con Modo Diodo", "0.50V / OL"),
                TutorChecklistItem("m3_c3", "Confirmé que un capacitor sano solo pita a tierra en un extremo", "Solo 1 lado GND")
            ),
            glossaryTags = listOf("MOSFET", "SMD", "PWM", "GND", "CLR", "B+"),
            featuredSmdComponent = SmdVisualType.MOSFET_SO8
        ),

        "m4" to TutorFourBlockContent(
            simpleExplanationApprentice = "La energía de una laptop viaja en cascada: entra del Cargador (19V), cruza 2 MOSFETs de seguridad y la Resistencia Sensor (CLR), llena la Línea Principal (B+) y alimenta las Fuentes 3.3V/5V ALW. Si hay un corto en B+, los MOSFETs cierran la puerta.",
            simpleExplanationExpert = "Cadena primaria DC_IN -> PQ1/PQ2 (ACDRV ~25V) -> CLR -> B+ -> IC Buck ALW (LDO3/5 + PL301/PL302). Inyección segura en corto B+: máx 1.0V–2.0V / 2A verificando primero que ningún High-Side VCore esté perforado.",
            analogyTitle = "Analogía: Sistema de compuertas automáticas contra inundación",
            analogyText = "Los 2 MOSFETs de entrada son dos compuertas inteligentes vigiladas por el chip de carga. Si adelante en la tubería principal (B+) hay una fuga a tierra (corto), las compuertas se cierran automáticamente para que no salga humo.",
            circuitFlowTitle = "Cargador 19V ➔ MOSFETs Entrada ➔ Sensor CLR ➔ B+ ➔ 3.3V/5V",
            circuitFlowSummary = "Toca cada bloque (TP1 a TP5) para ver exactamente dónde se detienen los 19V.",
            circuitFlowStages = listOf(
                CircuitFlowStage("Cargador 19V", "19.0V", CircuitNodeStatus.ENERGIZED, "Entrada DC Jack.", "TP1", "GND (Puerto USB)", "Pin positivo DC Jack", "Si falta 19V aquí, prueba otro cargador o revisa el jack roto."),
                CircuitFlowStage("MOSFETs Entrada", "GATE 25V", CircuitNodeStatus.FAULT_STOP, "Aquí se bloquean los 19V si hay falla.", "TP2", "GND (Puerto USB)", "Pin 4 (Gate) y Drain 2do MOSFET", "Sin señal ACDET (2.6V) o con corto en B+, el Gate cae a 0V y bloquea."),
                CircuitFlowStage("Resistencia Sensor", "CLR 19V", CircuitNodeStatus.CHECK_POINT, "Frontera hacia toda la placa.", "CLR", "GND (Puerto USB)", "Resistencia R010/R020", "0V aquí sin corto = falla de entrada. 0.000V en Diodo = corto en B+."),
                CircuitFlowStage("Línea Principal B+", "19.0V B+", CircuitNodeStatus.NO_POWER, "Alimenta todas las fuentes internas.", "TP4", "GND (Puerto USB)", "Capacitores PC en línea B+", "Corto aquí apaga el cargador o bloquea los MOSFETs de entrada."),
                CircuitFlowStage("Fuentes 3.3V/5V", "3.3V / 5V", CircuitNodeStatus.NO_POWER, "Alimentan EC, BIOS y botón Power.", "PL301", "GND (Puerto USB)", "Bobinas +3.3V_ALW y +5V_ALW", "Sin B+ nunca nacen los 3.3V/5V de standby.")
            ),
            measurementSteps = listOf(
                MeasurementGuideStep(
                    stepNumber = 1,
                    title = "Rastrear dónde se cortan los 19V (Jack ➔ MOSFETs ➔ CLR)",
                    toolAndSetting = "Multímetro en Voltaje DC (20V)",
                    blackProbePlacement = "Carcasa metálica de puerto USB/HDMI (GND).",
                    redProbePlacement = "Toca TP1 (Jack), luego entre los 2 MOSFETs y finalmente la resistencia CLR.",
                    normalReading = "19.0V presentes en los tres puntos.",
                    faultReading = "19.0V en TP1 pero 0.00V en la CLR (etapa bloqueada).",
                    safetyWarning = "⚠️ Sostén la punta roja firme sin resbalar entre pines contiguos de los MOSFETs.",
                    expertTip = "Si falta 19V en CLR sin corto, mide en el IC Charger: VCC = 19V, ACDET = 2.4–2.8V y REGN = 6.0V.",
                    meterScale = MeterScaleType.V_DC_20V,
                    normalLcdValue = "19.02 V",
                    faultLcdValue = "0.00 V",
                    isFaultBeep = false
                ),
                MeasurementGuideStep(
                    stepNumber = 2,
                    title = "Confirmar si el bloqueo es por corto en B+ (Modo Diodo)",
                    toolAndSetting = "Multímetro en Modo Diodo (->|-)",
                    blackProbePlacement = "Resistencia sensor CLR (línea B+).",
                    redProbePlacement = "Tierra/GND (carcasa USB/HDMI).",
                    normalReading = "> 0.350 V (línea B+ sana; revisar MOSFETs o IC Charger).",
                    faultReading = "0.000 V – 0.015 V (corto real en B+; localizar con alcohol e inyección 1.0V/1.5A).",
                    safetyWarning = "⚠️ SIN CARGADOR NI BATERÍA. ¡Jamás inyectes 19V si un MOSFET de CPU está perforado!",
                    expertTip = "Antes de inyectar en B+, mide continuidad entre B+ y las bobinas de VCore/GPU para descartar High-Side perforado.",
                    meterScale = MeterScaleType.DIODE,
                    normalLcdValue = "0.465 V",
                    faultLcdValue = "0.001 V",
                    isFaultBeep = true
                )
            ),
            checklistItems = listOf(
                TutorChecklistItem("m4_c1", "Medí 19V en entrada y después del 2do MOSFET (CLR)", "19.0V DC"),
                TutorChecklistItem("m4_c2", "Comprobé impedancia de línea B+ sin energía en Modo Diodo", "> 0.350 V"),
                TutorChecklistItem("m4_c3", "Verifiqué +3.3V_ALW y +5V_ALW presentes en bobinas primarias", "3.3V y 5.0V")
            ),
            glossaryTags = listOf("MOSFET", "CLR", "B+", "ACDET", "ALW", "LDO", "EC"),
            featuredSmdComponent = SmdVisualType.CAPACITOR_MLCC
        ),

        "m5" to TutorFourBlockContent(
            simpleExplanationApprentice = "Cuando presionas el botón Power ocurre una conversación ordenada entre chips (Secuencia ACPI): el EC avisa al PCH, el PCH enciende la RAM (S3) y luego autoriza el voltaje del procesador VCore (S0). Las siglas con '#' se activan al bajar a 0V.",
            simpleExplanationExpert = "Transición ACPI S5 -> S3 -> S0: LDO3/ALW -> RSMRST# (3.3V) -> PWRBTN# (3.3V->0V) -> PM_SLP_S4# (RAM VDDQ) -> PM_SLP_S3# -> ALL_SYS_PWRGD -> VR_ON -> VCore -> PLT_RST#.",
            analogyTitle = "Analogía: Lista de despegue de un avión",
            analogyText = "El piloto (EC) no enciende las turbinas (VCore) hasta que cada estación confirme 'OK': 1) Combustible listo (3.3V/5V ALW), 2) Botón pulsado (PWRBTN#), 3) Memoria lista (RAM S3), 4) Señal VR_ON al motor CPU (S0).",
            circuitFlowTitle = "Secuencia de Encendido (S5 ➔ S3 ➔ S0)",
            circuitFlowSummary = "Toca cada señal en el diagrama para ver qué voltaje indica que el avión avanzó de etapa.",
            circuitFlowStages = listOf(
                CircuitFlowStage("3.3V ALW (S5)", "3.3V", CircuitNodeStatus.ENERGIZED, "Despierta al EC y botón Power.", "PL301", "GND placa", "Bobina 3.3V ALW", "Sin 3.3V ALW la secuencia jamás inicia."),
                CircuitFlowStage("EC · RSMRST#", "3.3V", CircuitNodeStatus.ENERGIZED, "EC indica al PCH que la energía es estable.", "TP_EC", "GND placa", "Pin RSMRST# / PWRBTN#", "Si PWRBTN# no cae a 0V al pulsar, falla el botón o flex."),
                CircuitFlowStage("PCH · SLP_S4#", "3.3V", CircuitNodeStatus.CHECK_POINT, "Ordena encender memoria RAM (S3).", "TP_S4", "GND placa", "Señal PM_SLP_S4#", "Si queda en 0V tras pulsar Power, revisar pila CMOS, BIOS o PCH."),
                CircuitFlowStage("RAM VDDQ (S3)", "1.2V/1.1V", CircuitNodeStatus.CHECK_POINT, "Alimenta módulos DDR4/DDR5.", "PL_RAM", "GND placa", "Bobina junto a slots RAM", "Sin RAM VDDQ nunca aparece ALL_SYS_PWRGD ni VCore."),
                CircuitFlowStage("VR_ON ➔ VCore", "0.95V S0", CircuitNodeStatus.NO_POWER, "Última etapa: despierta CPU.", "PL_CPU", "GND placa", "Pin VR_ON (3.3V) y Bobina VCore", "VR_ON=3.3V sin VCore apunta al IC PWM o DrMOS.")
            ),
            measurementSteps = listOf(
                MeasurementGuideStep(
                    stepNumber = 1,
                    title = "Comprobar caída del botón Power (PWRBTN#: 3.3V ➔ 0V)",
                    toolAndSetting = "Multímetro en Voltaje DC (20V)",
                    blackProbePlacement = "Chasis metálico USB/HDMI (GND).",
                    redProbePlacement = "Pin del botón Power (PWRBTN#) mientras lo presionas 1 segundo.",
                    normalReading = "3.30V en reposo y cae a 0.00V exactos al presionar.",
                    faultReading = "0.00V fijos (botón en corto) o no baja de 3.3V (switch roto).",
                    safetyWarning = "⚠️ Usa punta fina para no hacer puente accidental entre pines del conector de teclado.",
                    expertTip = "Verifica también pila CMOS CR2032 (>= 2.85V) y LID_SW# = 3.3V.",
                    meterScale = MeterScaleType.V_DC_20V,
                    normalLcdValue = "3.30 V->0V",
                    faultLcdValue = "0.00 V fijo",
                    isFaultBeep = false
                ),
                MeasurementGuideStep(
                    stepNumber = 2,
                    title = "Confirmar Voltaje de RAM (S3) y VCore CPU (S0)",
                    toolAndSetting = "Multímetro en Voltaje DC (20V)",
                    blackProbePlacement = "Tierra/GND (carcasa metálica).",
                    redProbePlacement = "Bobina de RAM (1.2V DDR4 / 1.1V DDR5) y luego bobina VCore junto al CPU.",
                    normalReading = "RAM: 1.20V / 1.10V; VCore CPU: 0.80V – 1.20V.",
                    faultReading = "0.00V en VCore con ventilador girando (falta VR_ON o falla PWM).",
                    safetyWarning = "⚠️ Ten el disipador montado sobre el CPU al encender para evitar sobrecalentamiento.",
                    expertTip = "Si RAM=1.2V y VCore=0V, mide pin VR_ON del controlador PWM: 3.3V culpa al PWM/DrMOS; 0V culpa a etapas previas.",
                    meterScale = MeterScaleType.V_DC_20V,
                    normalLcdValue = "1.02 V",
                    faultLcdValue = "0.00 V",
                    isFaultBeep = false
                )
            ),
            checklistItems = listOf(
                TutorChecklistItem("m5_c1", "Verifiqué PWRBTN# cayendo de 3.3V a 0V al pulsar encendido", "3.3V ➔ 0.0V"),
                TutorChecklistItem("m5_c2", "Comprobé pila CMOS >= 2.85V y voltaje de RAM presente (S3)", "1.2V / 1.1V"),
                TutorChecklistItem("m5_c3", "Medí VR_ON (3.3V) y VCore en bobina de CPU (S0)", "0.8V – 1.2V")
            ),
            glossaryTags = listOf("EC", "PCH", "RSMRST#", "PWM", "VDDQ", "VCore", "BIOS"),
            featuredSmdComponent = SmdVisualType.MOSFET_SO8
        ),

        "m6" to TutorFourBlockContent(
            simpleExplanationApprentice = "Cambiar un puerto USB-C o HDMI roto requiere calor controlado y paciencia: nunca jales el puerto a la fuerza o arrancarás las pistas de cobre. Tras soldar el nuevo, siempre medimos sus pines en Modo Diodo antes de enchufar corriente.",
            simpleExplanationExpert = "Rework SMD seguro con aleación SnBi 138 °C en anclajes, aire 370–390 °C (flujo 35–40%), protección Kapton/aluminio y validación post-soldadura en diodo de VBUS, CC1/CC2 y D+/D-.",
            analogyTitle = "Analogía: Despegar hielo sin romper el vidrio",
            analogyText = "Si tiras de un puerto mientras el estaño sigue duro, es como arrancar hielo pegado a un vidrio delicado: te llevas las pistas de cobre pegadas. El flux y la aleación de baja fusión derriten el hielo parejo para que salga sin esfuerzo.",
            circuitFlowTitle = "Verificación Post-Soldadura Puerto USB-C",
            circuitFlowSummary = "Toca cada línea del puerto USB-C para validar que no dejaste ningún puente oculto antes de conectar.",
            circuitFlowStages = listOf(
                CircuitFlowStage("Anclajes GND", "0.0 Ω GND", CircuitNodeStatus.ENERGIZED, "Sujeción mecánica firme.", "SHIELD", "GND placa", "Carcasa puerto USB-C", "Soldadura fría aquí hace que el puerto se rompa a la semana."),
                CircuitFlowStage("Línea VBUS", "> 0.350 V", CircuitNodeStatus.CHECK_POINT, "Entrada 5V a 20V del cargador.", "TP_VBUS", "🔴 ROJA a GND", "⚫ NEGRA en pad VBUS", "0.000V aquí indica puente con GND: NO conectes el cargador."),
                CircuitFlowStage("Pines CC1 / CC2", "SIMÉTRICOS", CircuitNodeStatus.CHECK_POINT, "Negocian subir de 5V a 20V PD.", "CC1/CC2", "🔴 ROJA a GND", "⚫ NEGRA en CC1 y CC2", "Si CC1 o CC2 marca OL o corto, el cargador se queda clavado en 5V."),
                CircuitFlowStage("Datos D+ / D-", "0.45–0.70V", CircuitNodeStatus.ENERGIZED, "Comunicación USB.", "D+/D-", "🔴 ROJA a GND", "⚫ NEGRA en D+ y D-", "Valores disparejos indican pin sin soldar o en puente.")
            ),
            measurementSteps = listOf(
                MeasurementGuideStep(
                    stepNumber = 1,
                    title = "Verificar ausencia de corto en VBUS y simetría CC1/CC2",
                    toolAndSetting = "Multímetro en Modo Diodo (->|-)",
                    blackProbePlacement = "Pines VBUS, CC1 y CC2 (usa breakout USB-C o pads junto al puerto).",
                    redProbePlacement = "Carcasa metálica del puerto USB-C (GND).",
                    normalReading = "VBUS > 0.350V; CC1 y CC2 casi idénticos (~0.450V – 0.650V).",
                    faultReading = "0.000V (puente de estaño a tierra) u OL (pin levantado/sin soldar).",
                    safetyWarning = "⚠️ NO conectes el cargador después de soldar hasta medir VBUS, CC1 y CC2 en Modo Diodo.",
                    expertTip = "Usa cinta Kapton + aluminio sobre conectores plásticos cercanos; aire a 380 °C / 40% flujo tras mezclar Sn63/Pb37.",
                    meterScale = MeterScaleType.DIODE,
                    normalLcdValue = "0.540 V",
                    faultLcdValue = "0.000 V",
                    isFaultBeep = true
                )
            ),
            checklistItems = listOf(
                TutorChecklistItem("m6_c1", "Protegí plásticos vecinos con cinta Kapton y rebajé estaño en anclajes", "Sin pads levantados"),
                TutorChecklistItem("m6_c2", "Medí VBUS en Modo Diodo descartando corto a GND", "> 0.350 V"),
                TutorChecklistItem("m6_c3", "Confirmé lecturas simétricas en CC1/CC2 y D+/D-", "Valores pares")
            ),
            glossaryTags = listOf("SMD", "GND", "MOSFET", "OCP", "B+"),
            featuredSmdComponent = SmdVisualType.USBC_PORT
        ),

        "m7" to TutorFourBlockContent(
            simpleExplanationApprentice = "El chip BIOS (8 patitas) guarda las instrucciones de arranque. Si todos los voltajes están bien pero no da video, puede estar corrupto. ¡Regla vital!: revisa si trabaja a 1.8V o 3.3V antes de conectarlo al programador CH341A o lo quemarás.",
            simpleExplanationExpert = "Diagnóstico y reprogramación SPI NOR con CH341A: validar VCC en Pin 8 (3.3V FV/JV vs 1.8V FW/JW con adaptador reductor), doble respaldo .bin verificado y limpieza de región Intel ME (Clean ME).",
            analogyTitle = "Analogía: Libro de instrucciones y voltaje exacto",
            analogyText = "La BIOS es el manual de arranque de la laptop. Si una página se borra durante una actualización, la laptop enciende luces pero no sabe qué hacer. Conectar un chip de 1.8V directo a 3.3V es como enchufar un foco de 110V a 220V: se quema al instante.",
            circuitFlowTitle = "Alimentación y Bus SPI del Chip BIOS (8 Pines)",
            circuitFlowSummary = "Toca Pin 1, Pin 4 y Pin 8 para ubicar su función exacta antes de desoldar o programar.",
            circuitFlowStages = listOf(
                CircuitFlowStage("Fuente ALW/LDO", "3.3V / 1.8V", CircuitNodeStatus.ENERGIZED, "Alimenta al chip BIOS.", "TP_VCC", "GND placa", "Pin 8 (VCC) del chip BIOS", "Si Pin 8 marca 0V, el problema es eléctrico, no de archivo .bin."),
                CircuitFlowStage("BIOS Pin 8 (VCC)", "1.8V o 3.3V", CircuitNodeStatus.CHECK_POINT, "Define si usar adaptador 1.8V.", "PIN 8", "Pin 4 (GND) del chip", "Pin 8 (esquina opuesta a Pin 1)", "Conectar chip 1.8V (FW/JW) sin adaptador quema la memoria flash."),
                CircuitFlowStage("Pin 1 CS# / Pin 6 CLK", "DATOS SPI", CircuitNodeStatus.CHECK_POINT, "Comunicación con EC/PCH.", "PIN 1/6", "GND placa", "Pin 1 (punto rojo) y Pin 6", "Sin actividad SPI o archivo corrupto deja consumo fijo 0.30A sin video."),
                CircuitFlowStage("Respaldo CH341A", "2x .BIN OK", CircuitNodeStatus.ENERGIZED, "Leer 2 veces y comparar.", "CH341A", "Pin 1 alineado a rojo", "Zócalo + adaptador 1.8V si aplica", "Borrar sin respaldo pierde clave Windows, seriales y región Intel ME.")
            ),
            measurementSteps = listOf(
                MeasurementGuideStep(
                    stepNumber = 1,
                    title = "Identificar si el chip BIOS trabaja a 1.8V o 3.3V (Pin 8)",
                    toolAndSetting = "Multímetro en Voltaje DC (20V)",
                    blackProbePlacement = "Pin 4 del chip BIOS o carcasa metálica (GND).",
                    redProbePlacement = "Pin 8 (esquina opuesta al punto rojo del Pin 1) con placa energizada.",
                    normalReading = "3.30 V (chip estándar FV/JV) o 1.80 V (chip moderno FW/JW).",
                    faultReading = "0.00 V (falta fuente ALW o resistencia de alimentación abierta).",
                    safetyWarning = "⚠️ SI MIDE 1.8V (matrícula FW/JW): es OBLIGATORIO usar adaptador reductor 1.8V en el CH341A.",
                    expertTip = "Si tras flashear tarda 25s en dar imagen o se apaga exacto a los 30 min, limpia la región Intel ME.",
                    meterScale = MeterScaleType.V_DC_20V,
                    normalLcdValue = "1.80 V",
                    faultLcdValue = "0.00 V",
                    isFaultBeep = false
                )
            ),
            checklistItems = listOf(
                TutorChecklistItem("m7_c1", "Verifiqué en Pin 8 y datasheet si el chip es 1.8V o 3.3V", "1.8V / 3.3V"),
                TutorChecklistItem("m7_c2", "Desoldé el chip y guardé 2 lecturas .bin idénticas de respaldo", "Backup verificado"),
                TutorChecklistItem("m7_c3", "Verifiqué arranque rápido sin apagado a los 30 min (Clean ME)", "POST OK")
            ),
            glossaryTags = listOf("BIOS", "EC", "PCH", "LDO", "ALW", "CMOS"),
            featuredSmdComponent = SmdVisualType.BIOS_SPI_8PIN
        ),

        "m8" to TutorFourBlockContent(
            simpleExplanationApprentice = "Cuando cae líquido en una laptop, el enemigo real no es el agua sino encenderla mojada: la electricidad crea óxido verde (sulfatación) que se come las pistas de cobre en segundos. Primero fotografiamos, limpiamos con alcohol isopropílico >=99%, secamos y recién medimos.",
            simpleExplanationExpert = "Rescate de placa con derrame: desenergización inmediata, documentación fotográfica, limpieza IPA >=99% + secado 100 °C, verificación en Modo Diodo de todas las bobinas y reconstrucción de pistas con hilo esmaltado + máscara UV.",
            analogyTitle = "Analogía: Óxido acelerado por electricidad (Electrólisis)",
            analogyText = "El agua con minerales actúa como puentes invisibles entre cables de 19V y Tierra. Si enchufas el cargador, la electricidad hierve esos puentes y disuelve el cobre como ácido en pocos segundos.",
            circuitFlowTitle = "Protocolo Visual de Rescate por Derrame",
            circuitFlowSummary = "Toca cada paso para seguir el orden seguro antes de volver a aplicar energía.",
            circuitFlowStages = listOf(
                CircuitFlowStage("1. Sin Energía", "0.00 V", CircuitNodeStatus.FAULT_STOP, "Retira batería y pila CMOS ya.", "TP1", "No conectar fuente", "Desconectar batería y CR2032", "Encender para 'probar si sirve' destruye pistas y el PCH."),
                CircuitFlowStage("2. Foto + IPA 99%", "LIMPIEZA", CircuitNodeStatus.CHECK_POINT, "Foto antes de cepillar sulfato.", "TP2", "Alcohol IPA >=99%", "Cepillo antiestático + secado", "Sin foto olvidas qué capacitor o resistencia tenía corrosión."),
                CircuitFlowStage("3. Modo Diodo", "SIN CORTOS", CircuitNodeStatus.CHECK_POINT, "Mide B+ y bobinas secas.", "TP3", "🔴 ROJA a GND", "⚫ NEGRA en CLR y bobinas", "Un capacitor sulfatado queda con fuga y quema al energizar."),
                CircuitFlowStage("4. Fuente 19V/1A", "< 0.025 A", CircuitNodeStatus.ENERGIZED, "Primera prueba con límite 1A.", "TP4", "Límite 1.0A", "Observar consumo standby", "Consumo > 0.050A en reposo revela fuga oculta bajo algún IC.")
            ),
            measurementSteps = listOf(
                MeasurementGuideStep(
                    stepNumber = 1,
                    title = "Medir capacitores y pistas sulfatadas tras limpiar y secar",
                    toolAndSetting = "Multímetro en Modo Diodo (->|-)",
                    blackProbePlacement = "Cada capacitor SMD gris/opaco en la zona donde cayó líquido.",
                    redProbePlacement = "Tierra/GND (carcasa metálica USB).",
                    normalReading = "Un lado GND (0.000V) y el otro lado > 0.250V; pistas con continuidad < 1 Ω.",
                    faultReading = "Ambos extremos en 0.000V (corto) o pista comida marcando OL.",
                    safetyWarning = "⚠️ NUNCA conectes cargador ni batería hasta confirmar secado 100% y cero cortos en bobinas.",
                    expertTip = "Resolda con flux fresco cualquier pad opaco/gris; si una pista se cortó, puentea con alambre 0.1 mm + máscara UV.",
                    meterScale = MeterScaleType.DIODE,
                    normalLcdValue = "0.410 V",
                    faultLcdValue = "0.003 V",
                    isFaultBeep = true
                )
            ),
            checklistItems = listOf(
                TutorChecklistItem("m8_c1", "Retiré batería, pila CMOS y fotografié zonas sulfatadas", "Evidencia lista"),
                TutorChecklistItem("m8_c2", "Limpié con alcohol isopropílico >=99% y sequé al 100%", "Placa seca"),
                TutorChecklistItem("m8_c3", "Verifiqué B+ y bobinas sin corto en Modo Diodo antes de dar energía", "0 cortos")
            ),
            glossaryTags = listOf("ESD", "SMD", "B+", "GND", "CMOS", "OCP"),
            featuredSmdComponent = SmdVisualType.CAPACITOR_MLCC
        ),

        "m9" to TutorFourBlockContent(
            simpleExplanationApprentice = "Si alumbras la pantalla de lado con la linterna del celular y ves el logo muy oscuro al fondo, la laptop SÍ da video: solo fallan las luces LED traseras (Backlight). Casi siempre es un fusible diminuto de 19V quemado junto al conector eDP.",
            simpleExplanationExpert = "Aislamiento de circuito Backlight en conector eDP: BL_PWR (19V/VBAT vía fusible F1), LCD_VDD (3.3V T-Con), BL_ON/BKLT_EN (3.3V desde EC/Hall) y BKLT_PWM (~2.0–3.3V).",
            analogyTitle = "Analogía: Televisor encendido con la lámpara trasera apagada",
            analogyText = "Una pantalla LCD funciona como un vitral con una linterna detrás. La imagen (3.3V) dibuja el vitral y el Backlight (19V) enciende la linterna. Si se funde el fusible de 19V, el dibujo sigue ahí pero a oscuras.",
            circuitFlowTitle = "Circuito de Pantalla eDP y Backlight (19V + 3.3V)",
            circuitFlowSummary = "Toca el fusible F1 y los pines eDP para ver exactamente dónde medir sin quemar la pantalla.",
            circuitFlowStages = listOf(
                CircuitFlowStage("Línea B+ 19V", "19.0V", CircuitNodeStatus.ENERGIZED, "Alimenta el backlight.", "TP1", "GND placa", "Entrada del Fusible F1", "Sin 19V en entrada F1, revisar línea B+."),
                CircuitFlowStage("Fusible F1 eDP", "0.0 Ω / 19V", CircuitNodeStatus.FAULT_STOP, "Se abre al tocar flex con batería puesta.", "F1", "Extremo entrada F1", "Extremo salida hacia eDP", "Si F1 mide OL (abierto), no llegan 19V a las luces LED."),
                CircuitFlowStage("Pin BL_ON", "3.3V", CircuitNodeStatus.CHECK_POINT, "Orden de encender luz trasera.", "BL_ON", "GND placa", "Pin BL_ON en conector eDP", "Si marca 0V con imagen de fondo, revisa el sensor Hall de tapa."),
                CircuitFlowStage("Panel LCD LED", "ILUMINADO", CircuitNodeStatus.NO_POWER, "Requiere BL_PWR + BL_ON + PWM.", "eDP", "GND placa", "LCD_VDD (3.3V) + PWM", "Si los 4 voltajes están OK, las tiras LED del panel fallaron.")
            ),
            measurementSteps = listOf(
                MeasurementGuideStep(
                    stepNumber = 1,
                    title = "Probar el Fusible SMD de Backlight (F1) en Continuidad",
                    toolAndSetting = "Multímetro en Continuidad (🔊)",
                    blackProbePlacement = "Un extremo del fusible F1 (junto al conector eDP).",
                    redProbePlacement = "El otro extremo del mismo fusible F1.",
                    normalReading = "Pita y marca 0.0 Ω – 0.3 Ω (fusible sano).",
                    faultReading = "No pita y marca OL (fusible quemado/abierto).",
                    safetyWarning = "⚠️ ¡DESCONECTA LA BATERÍA antes de desconectar o conectar el cable flex eDP!",
                    expertTip = "Si F1 está abierto, mide en Modo Diodo el lado del panel contra GND (> 0.350V) antes de poner fusible nuevo.",
                    meterScale = MeterScaleType.CONTINUITY,
                    normalLcdValue = "0.1 Ω 🔊",
                    faultLcdValue = "OL (Abierto)",
                    isFaultBeep = false
                ),
                MeasurementGuideStep(
                    stepNumber = 2,
                    title = "Verificar los 19V BL_PWR y 3.3V BL_ON con pantalla conectada",
                    toolAndSetting = "Multímetro en Voltaje DC (20V)",
                    blackProbePlacement = "Carcasa metálica USB (GND).",
                    redProbePlacement = "Pin BL_PWR (19V) y luego pin BL_ON (3.3V) en la parte trasera del conector eDP.",
                    normalReading = "BL_PWR = 19.0V (o VBAT ~12V); BL_ON = 3.30V.",
                    faultReading = "BL_PWR = 0V (fusible F1) o BL_ON = 0V (sensor Hall/EC).",
                    safetyWarning = "⚠️ Mide con extremo pulso en el conector eDP encendido para no cruzar pines de 19V con datos de 3.3V.",
                    expertTip = "Confirma también LCD_VDD = 3.3V y BKLT_PWM entre 2.0V y 3.3V.",
                    meterScale = MeterScaleType.V_DC_20V,
                    normalLcdValue = "19.01 V",
                    faultLcdValue = "0.00 V",
                    isFaultBeep = false
                )
            ),
            checklistItems = listOf(
                TutorChecklistItem("m9_c1", "Hice prueba de linterna confirmando imagen tenue sin luz", "Imagen visible"),
                TutorChecklistItem("m9_c2", "Desconecté batería antes de revisar flex eDP y fusible F1", "0V en placa"),
                TutorChecklistItem("m9_c3", "Verifiqué F1 (0.1 Ω), BL_PWR (19V) y BL_ON (3.3V)", "Backlight OK")
            ),
            glossaryTags = listOf("eDP", "B+", "EC", "PWM", "GND"),
            featuredSmdComponent = SmdVisualType.EDP_FUSE
        ),

        "m10" to TutorFourBlockContent(
            simpleExplanationApprentice = "Cuando un equipo no arranca Windows, primero revisa si el SSD/disco está sano físicamente antes de pasar comandos reparadores. Si el disco está sano y solo se dañó el arranque moderno (UEFI/GPT), se repara en 2 minutos sin borrar archivos.",
            simpleExplanationExpert = "Triaje de almacenamiento (SMART 05/C5/C6), preservación ante degradación física (clonación sectorial sin chkdsk), reconstrucción de partición ESP FAT32 con bcdboot y validación de protectores BitLocker/TPM.",
            analogyTitle = "Analogía: Índice arrancado vs. libro mojado",
            analogyText = "Un arranque UEFI dañado es solo el índice roto de un libro intacto (se reescribe con bcdboot). Un disco con sectores dañados (05/C5/C6) es un libro que se deshace: pasarle chkdsk encima rompe las páginas antes de fotocopiarlas.",
            circuitFlowTitle = "Flujo de Arranque UEFI / GPT y Seguridad de Datos",
            circuitFlowSummary = "Toca cada bloque para comprobar salud del disco, clave BitLocker y partición EFI.",
            circuitFlowStages = listOf(
                CircuitFlowStage("1. Salud SMART", "AZUL OK", CircuitNodeStatus.CHECK_POINT, "Revisar 05/C5/C6 primero.", "SMART", "CrystalDiskInfo / BIOS", "Atributos 05, C5 y C6 = 0", "Si marca Riesgo/Malo: respalda primero, NUNCA uses chkdsk /f /r."),
                CircuitFlowStage("2. BitLocker TPM", "CLAVE 48d", CircuitNodeStatus.CHECK_POINT, "Verificar antes de tocar BIOS.", "TPM", "CMD: manage-bde", "Protectors -get C:", "Actualizar BIOS o cambiar placa bloquea el disco sin clave de 48 dígitos."),
                CircuitFlowStage("3. Partición EFI", "FAT32 100MB", CircuitNodeStatus.FAULT_STOP, "Aquí vive el cargador UEFI.", "EFI", "diskpart -> list vol", "Asignar letra S: a FAT32", "Si falta o se daña, Windows lanza error 0xc000000f o pantalla azul."),
                CircuitFlowStage("4. bcdboot UEFI", "REPARADO", CircuitNodeStatus.ENERGIZED, "Reconstruye archivos de arranque.", "BOOT", "WinRE Shift+F10", "bcdboot C:\\Windows /s S: /f UEFI", "Restaura el arranque de Windows sin tocar archivos del cliente.")
            ),
            measurementSteps = listOf(
                MeasurementGuideStep(
                    stepNumber = 1,
                    title = "Confirmar alimentación 3.3V del puerto M.2 NVMe si el SSD no aparece",
                    toolAndSetting = "Multímetro en Voltaje DC (20V)",
                    blackProbePlacement = "Tornillo o chasis metálico (GND).",
                    redProbePlacement = "Capacitor de filtro de entrada 3.3V junto al conector M.2 NVMe.",
                    normalReading = "3.30 V estables al encender el equipo.",
                    faultReading = "0.00 V (Switch de carga 3.3V SSD dañado o fusible abierto).",
                    safetyWarning = "⚠️ Nunca desconectes ni atornilles un SSD M.2 con la batería conectada.",
                    expertTip = "Si hay 3.3V y el disco aparece en BIOS pero lanza 0x7B, revisa modo AHCI vs Intel VMD antes de reparar EFI.",
                    meterScale = MeterScaleType.V_DC_20V,
                    normalLcdValue = "3.31 V",
                    faultLcdValue = "0.00 V",
                    isFaultBeep = false
                )
            ),
            checklistItems = listOf(
                TutorChecklistItem("m10_c1", "Confirmé estado SMART sano (05/C5/C6 en 0) antes de reparar", "Disco saludable"),
                TutorChecklistItem("m10_c2", "Verifiqué si BitLocker está activo antes de tocar BIOS/TPM", "Clave verificada"),
                TutorChecklistItem("m10_c3", "Ubicada partición EFI FAT32 (~100MB) y ejecutado bcdboot UEFI", "Arranque restaurado")
            ),
            glossaryTags = listOf("GPT", "BIOS", "PCH", "GND", "ALW"),
            featuredSmdComponent = SmdVisualType.BIOS_SPI_8PIN
        )
    )
}
