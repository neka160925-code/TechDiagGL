package com.example.data

import com.example.model.CircuitFlowStage
import com.example.model.CircuitNodeStatus
import com.example.model.MeasurementGuideStep
import com.example.model.MeterScaleType
import com.example.model.SmdVisualType
import com.example.model.TutorChecklistItem
import com.example.model.TutorFourBlockContent

/**
 * Contenido visual estructurado de 4 Bloques para CADA pregunta y CADA diagnóstico aislado
 * del Árbol de Diagnóstico Guiado Offline (OfflineDiagnosticTreeData).
 */
object DiagnosticTreeTutorData {

    fun forQuestion(node: DiagnosticQuestionNode): TutorFourBlockContent {
        return questionMap[node.id] ?: buildFallbackQuestion(node)
    }

    fun forOutcome(node: DiagnosticOutcomeNode): TutorFourBlockContent {
        return outcomeMap[node.id] ?: buildFallbackOutcome(node)
    }

    private fun laptopPowerChain(
        activeIndex: Int,
        isFaultAtActive: Boolean = false,
        customFaultNote: String = "Aquí se detuvo la energía en este diagnóstico."
    ): List<CircuitFlowStage> {
        fun statusFor(idx: Int): CircuitNodeStatus = when {
            idx < activeIndex -> CircuitNodeStatus.ENERGIZED
            idx == activeIndex -> if (isFaultAtActive) CircuitNodeStatus.FAULT_STOP else CircuitNodeStatus.CHECK_POINT
            else -> CircuitNodeStatus.NO_POWER
        }

        return listOf(
            CircuitFlowStage(
                label = "Cargador 19V",
                voltageTag = "19.0V",
                status = statusFor(0),
                shortNote = "Entrada principal DC Jack.",
                testPointCode = "TP1",
                blackProbeLocation = "GND (Chasis puerto USB)",
                redProbeLocation = "Pin positivo del conector DC Jack",
                faultDiagnosis = if (activeIndex == 0) customFaultNote else "Sin 19V en TP1 el problema es el cargador o el conector DC Jack."
            ),
            CircuitFlowStage(
                label = "MOSFETs Entrada",
                voltageTag = "Gate 25V",
                status = statusFor(1),
                shortNote = "Llaves electrónicas protectoras PQ1/PQ2.",
                testPointCode = "TP2",
                blackProbeLocation = "GND (Chasis puerto USB)",
                redProbeLocation = "Drain del 2do MOSFET de entrada",
                faultDiagnosis = if (activeIndex == 1) customFaultNote else "Bloquean el paso si falta ACDET o hay corto adelante."
            ),
            CircuitFlowStage(
                label = "Sensor CLR",
                voltageTag = "R010 · B+",
                status = statusFor(2),
                shortNote = "Resistencia shunt hacia Línea Principal B+.",
                testPointCode = "CLR",
                blackProbeLocation = "GND (Chasis puerto USB)",
                redProbeLocation = "Resistencia grande R010/R020 (CLR)",
                faultDiagnosis = if (activeIndex == 2) customFaultNote else "0V aquí sin corto = falla entrada; 0.000V en diodo = corto en B+."
            ),
            CircuitFlowStage(
                label = "Fuentes 3.3/5V",
                voltageTag = "3.3V / 5V",
                status = statusFor(3),
                shortNote = "Bobinas siempre encendidas ALW (S5).",
                testPointCode = "PL301",
                blackProbeLocation = "GND (Chasis puerto USB)",
                redProbeLocation = "Bobinas primarias +3.3V_ALW y +5V_ALW",
                faultDiagnosis = if (activeIndex == 3) customFaultNote else "Sin 3.3V ALW el botón Power y el EC permanecen apagados."
            ),
            CircuitFlowStage(
                label = "EC / BIOS",
                voltageTag = "3.3V Lóg.",
                status = statusFor(4),
                shortNote = "Disparo de encendido y lectura SPI.",
                testPointCode = "U_EC",
                blackProbeLocation = "GND (Chasis puerto USB)",
                redProbeLocation = "Pin PWRBTN# y Pin 8 BIOS",
                faultDiagnosis = if (activeIndex == 4) customFaultNote else "Si el botón no cae a 0V o la BIOS falla, no despiertan RAM ni CPU."
            ),
            CircuitFlowStage(
                label = "RAM / VCore",
                voltageTag = "1.2V / 1.0V",
                status = statusFor(5),
                shortNote = "Etapas finales S3 (RAM) y S0 (CPU/Video).",
                testPointCode = "PL_CPU",
                blackProbeLocation = "GND (Chasis puerto USB)",
                redProbeLocation = "Bobina RAM (1.2V) y bobina VCore (~1.0V)",
                faultDiagnosis = if (activeIndex == 5) customFaultNote else "Sin RAM o VCore el ventilador gira pero no hay video ni POST."
            )
        )
    }

    private val questionMap: Map<String, TutorFourBlockContent> = mapOf(
        "q_led_charge" to TutorFourBlockContent(
            simpleExplanationApprentice = "Primero comprobamos si la placa está 'despierta' al recibir corriente del cargador. El LED de carga indica que la energía entró bien y el chip controlador (EC) la detectó.",
            simpleExplanationExpert = "Verificación inicial de entrada DC_IN y consumo en reposo S5 (5–30 mA). Confirma detección ACIN hacia EC sin protección OCP inmediata.",
            analogyTitle = "Analogía: Comprobar si llegó luz al medidor de la casa",
            analogyText = "Antes de revisar cuartos internos, miramos el foco indicador de entrada: si prende, sabemos que hay presión (19V) entrando; si está apagado, revisaremos las llaves de entrada (MOSFETs).",
            circuitFlowTitle = "Paso 1 del Flujo: Entrada 19V y Respuesta Inicial",
            circuitFlowSummary = "Estamos revisando TP1 (Cargador 19V). Toca cualquier punto para ver cómo probarlo.",
            circuitFlowStages = laptopPowerChain(activeIndex = 0),
            measurementSteps = listOf(
                MeasurementGuideStep(
                    stepNumber = 1,
                    title = "Confirmar voltaje del cargador y LED de entrada",
                    toolAndSetting = "Multímetro en Voltaje DC (20V) o Fuente Lab 19.0V / 1.5A",
                    blackProbePlacement = "Chasis metálico de puerto USB/HDMI (GND).",
                    redProbePlacement = "Pin central positivo del DC Jack en la placa madre (TP1).",
                    normalReading = "19.0V–20.0V estables y LED encendido (consumo 0.005A–0.030A).",
                    faultReading = "LED apagado, 0.00V en entrada o consumo 0.000A / clavado al límite.",
                    safetyWarning = "⚠️ Desconecta la batería interna primero para aislar si el fallo viene del cargador o de la batería.",
                    expertTip = "Si usas fuente de laboratorio, vigila si entra en CC (corto inmediato) o marca 0.000A (bloqueo entrada).",
                    meterScale = MeterScaleType.V_DC_20V,
                    normalLcdValue = "19.05 V",
                    faultLcdValue = "0.00 V"
                )
            ),
            checklistItems = listOf(
                TutorChecklistItem("dt_q1_1", "Probé sin batería conectada y con cargador verificado", "19.0V en cargador"),
                TutorChecklistItem("dt_q1_2", "Observé si el LED de carga encendió o parpadeó", "LED / consumo anotado")
            ),
            glossaryTags = listOf("B+", "MOSFET", "CLR", "EC", "GND"),
            featuredSmdComponent = SmdVisualType.RESISTOR_CLR
        ),

        "q_19v_after_mosfets" to TutorFourBlockContent(
            simpleExplanationApprentice = "Como el LED no prendió, vamos a ver si los 19V lograron cruzar los 2 MOSFETs de seguridad hasta la Resistencia Sensor (CLR). Ese es el punto central que divide la entrada del resto de la placa.",
            simpleExplanationExpert = "Medición de B+ en resistencia shunt CLR (PR101/R010) posterior a PQ1/PQ2. Determina si el bloqueo ocurre en etapa charger/entrada o en fuentes ALW.",
            analogyTitle = "Analogía: Revisar después de las dos compuertas de seguridad",
            analogyText = "Si el agua llega a la entrada pero no pasa después de las dos compuertas (MOSFETs), significa que una compuerta está cerrada por protección o rota.",
            circuitFlowTitle = "Verificando Cruce: MOSFETs Entrada ➔ Sensor CLR",
            circuitFlowSummary = "Toca TP2 y CLR en el diagrama para ver exactamente dónde apoyar tus puntas.",
            circuitFlowStages = laptopPowerChain(activeIndex = 2),
            measurementSteps = listOf(
                MeasurementGuideStep(
                    stepNumber = 1,
                    title = "Medir 19V DC en la Resistencia Sensor (CLR)",
                    toolAndSetting = "Multímetro en Voltaje DC (20V)",
                    blackProbePlacement = "Carcasa metálica USB o HDMI (Tierra/GND).",
                    redProbePlacement = "Cualquiera de los extremos metálicos de la resistencia grande R010/R020 (CLR).",
                    normalReading = "19.0V – 20.0V estables (la entrada está sana).",
                    faultReading = "0.00V – 0.80V (los 19V se detuvieron antes de la CLR).",
                    safetyWarning = "⚠️ Sostén la punta roja con pulso firme; no toques dos componentes distintos a la vez.",
                    expertTip = "Si hay 19V en el 1er MOSFET pero 0V en CLR, el siguiente paso OBLIGATORIO es medir impedancia en Modo Diodo sin energía.",
                    meterScale = MeterScaleType.V_DC_20V,
                    normalLcdValue = "19.02 V",
                    faultLcdValue = "0.00 V"
                )
            ),
            checklistItems = listOf(
                TutorChecklistItem("dt_q2_1", "Ubiqué la resistencia sensor CLR (R010/R020) cerca de la entrada", "CLR localizada"),
                TutorChecklistItem("dt_q2_2", "Medí Voltaje DC con punta negra en GND y roja en CLR", "19V o 0V confirmado")
            ),
            glossaryTags = listOf("MOSFET", "CLR", "B+", "ACDET", "GND"),
            featuredSmdComponent = SmdVisualType.MOSFET_SO8
        ),

        "q_19v_short_vin" to TutorFourBlockContent(
            simpleExplanationApprentice = "No llegaron 19V a la CLR. Ahora desconectamos TODO y revisamos si hay una fuga directa a tierra (corto) en la Línea Principal B+, porque un corto hace que los MOSFETs se cierren para proteger la placa.",
            simpleExplanationExpert = "Prueba de impedancia en bus primario B+ (CLR a GND) en Modo Diodo polarización inversa para distinguir cortocircuito en B+ vs bloqueo de entrada/ACDET.",
            analogyTitle = "Analogía: Buscar si hay una tubería rota antes de abrir la llave",
            analogyText = "Si el tubo principal (B+) tiene un agujero directo al desagüe (GND), el medidor en Modo Diodo caerá a 0.000V y pitará confirmando un corto real.",
            circuitFlowTitle = "Buscando Corto en Línea Principal B+ (Placa Apagada)",
            circuitFlowSummary = "Toca CLR para ver la colocación invertida de puntas en Modo Diodo.",
            circuitFlowStages = laptopPowerChain(activeIndex = 2, isFaultAtActive = true, customFaultNote = "Sin 19V aquí: verificando si B+ está en corto a GND."),
            measurementSteps = listOf(
                MeasurementGuideStep(
                    stepNumber = 1,
                    title = "Medir impedancia a tierra en la resistencia CLR (Modo Diodo)",
                    toolAndSetting = "Multímetro en Modo Diodo (->|-)",
                    blackProbePlacement = "Resistencia sensor CLR (línea B+) — en Diodo la NEGRA mide el punto.",
                    redProbePlacement = "Chasis metálico USB/HDMI (Tierra/GND).",
                    normalReading = "> 0.350 V (sin corto en B+; el problema está en la entrada).",
                    faultReading = "0.000 V – 0.015 V 🔊 (CORTO REAL en la línea principal 19V B+).",
                    safetyWarning = "⚠️ DESCONECTA CARGADOR Y BATERÍA COMPLETAMENTE antes de usar Modo Diodo.",
                    expertTip = "Confirma también en Ohmios: < 5 Ω valida corto franco en B+.",
                    meterScale = MeterScaleType.DIODE,
                    normalLcdValue = "0.460 V",
                    faultLcdValue = "0.001 V",
                    isFaultBeep = true
                )
            ),
            checklistItems = listOf(
                TutorChecklistItem("dt_q3_1", "Desconecté cargador y batería completamente", "Placa sin energía"),
                TutorChecklistItem("dt_q3_2", "Medí CLR en Modo Diodo (Roja a GND, Negra a CLR)", "> 0.350V o Corto")
            ),
            glossaryTags = listOf("CLR", "B+", "GND", "MOSFET", "SMD"),
            featuredSmdComponent = SmdVisualType.CAPACITOR_MLCC
        ),

        "q_alw_rails" to TutorFourBlockContent(
            simpleExplanationApprentice = "Ya confirmamos que los 19V entraron bien. Ahora verificamos las Fuentes Siempre Encendidas (+3.3V y +5V ALW) en sus dos bobinas grandes: sin ellas el botón de encendido y el chip EC no tienen vida.",
            simpleExplanationExpert = "Medición de rieles standby S5 (+3.3V_ALW y +5V_ALW) en bobinas primarias PL301/PL302 (o LDO VREG3/VREG5 si el Buck habilita bobinas tras PWRBTN#).",
            analogyTitle = "Analogía: Los transformadores internos de bajo voltaje",
            analogyText = "Los chips inteligentes (EC y BIOS) se quemarían con 19V. Las fuentes ALW son dos reductores que bajan esa presión de 19V a 3.3V y 5V suaves para mantener vivo el cerebro de encendido.",
            circuitFlowTitle = "Etapa S5: Verificando Fuentes +3.3V y +5V ALW",
            circuitFlowSummary = "Toca PL301 para ver las bobinas de standby y qué ocurre si faltan.",
            circuitFlowStages = laptopPowerChain(activeIndex = 3),
            measurementSteps = listOf(
                MeasurementGuideStep(
                    stepNumber = 1,
                    title = "Medir +3.3V y +5.0V DC en las dos bobinas primarias",
                    toolAndSetting = "Multímetro en Voltaje DC (20V)",
                    blackProbePlacement = "Carcasa metálica USB/HDMI (Tierra/GND).",
                    redProbePlacement = "Cada una de las dos bobinas cuadradas grandes cercanas al IC Buck primario (PL301/PL302).",
                    normalReading = "+3.30V en una bobina y +5.00V en la otra (o 3.3V en Pin 8 de BIOS).",
                    faultReading = "0.00V en ambas bobinas (fuente standby detenida o en corto).",
                    safetyWarning = "⚠️ Mide en la parte metálica lateral de la bobina sin hacer cortocircuito con pines vecinos.",
                    expertTip = "En laptops modernas el riel 5V puede aparecer solo tras pulsar Power; confirma al menos +3.3V_ALW o VREG3/VREG5.",
                    meterScale = MeterScaleType.V_DC_20V,
                    normalLcdValue = "3.31 V",
                    faultLcdValue = "0.00 V"
                )
            ),
            checklistItems = listOf(
                TutorChecklistItem("dt_q4_1", "Ubiqué las dos bobinas primarias cerca del IC Buck (PL)", "Bobinas ubicadas"),
                TutorChecklistItem("dt_q4_2", "Medí Voltaje DC en ambas bobinas con cargador conectado", "3.3V / 5.0V o 0V")
            ),
            glossaryTags = listOf("ALW", "LDO", "PWM", "EC", "BIOS"),
            featuredSmdComponent = SmdVisualType.COIL_INDUCTOR
        ),

        "q_alw_short" to TutorFourBlockContent(
            simpleExplanationApprentice = "Faltan los 3.3V o 5V ALW. Apagamos todo y medimos en Modo Diodo si alguna de esas dos bobinas tiene fuga directa a tierra (corto), para saber si el chip fuente está roto o si solo se está protegiendo.",
            simpleExplanationExpert = "Descarte de cortocircuito en bobinas primarias PL301/PL302 (+3.3V_ALW / +5V_ALW) mediante Modo Diodo en polarización inversa.",
            analogyTitle = "Analogía: ¿Se rompió el regulador o se tapó la salida?",
            analogyText = "Si el agua no sale del regulador de 3.3V, revisamos si la tubería de salida tiene una fuga gigante a tierra (corto). Si está en corto, el regulador se apaga solo para no quemarse.",
            circuitFlowTitle = "Comprobando Corto en Bobinas 3.3V / 5V ALW",
            circuitFlowSummary = "Toca PL301 en el esquema para ver la medición en Modo Diodo sin energía.",
            circuitFlowStages = laptopPowerChain(activeIndex = 3, isFaultAtActive = true, customFaultNote = "Sin 3.3V/5V: midiendo si hay corto a tierra en bobinas ALW."),
            measurementSteps = listOf(
                MeasurementGuideStep(
                    stepNumber = 1,
                    title = "Medir Modo Diodo en las bobinas de 3.3V y 5V",
                    toolAndSetting = "Multímetro en Modo Diodo (->|-)",
                    blackProbePlacement = "Extremo metálico de la bobina +3.3V_ALW y luego +5V_ALW.",
                    redProbePlacement = "Chasis metálico USB/HDMI (Tierra/GND).",
                    normalReading = "> 0.200 V en ambas bobinas (sin corto; falla el IC Buck).",
                    faultReading = "< 0.030 V 🔊 (CORTO REAL en la línea de 3.3V o 5V ALW).",
                    safetyWarning = "⚠️ PLACA SIN CARGADOR NI BATERÍA antes de tocar las bobinas en Modo Diodo.",
                    expertTip = "Si marca corto, levanta la bobina o abre el jumper PJ para saber si el corto está del lado del IC Buck o del lado del EC/carga.",
                    meterScale = MeterScaleType.DIODE,
                    normalLcdValue = "0.335 V",
                    faultLcdValue = "0.004 V",
                    isFaultBeep = true
                )
            ),
            checklistItems = listOf(
                TutorChecklistItem("dt_q5_1", "Desconecté cargador y batería por completo", "0V en placa"),
                TutorChecklistItem("dt_q5_2", "Medí bobinas 3.3V y 5V en Modo Diodo (Roja a GND)", "> 0.200V o Corto")
            ),
            glossaryTags = listOf("ALW", "PWM", "LDO", "EC", "GND"),
            featuredSmdComponent = SmdVisualType.COIL_INDUCTOR
        ),

        "q_vcore_present" to TutorFourBlockContent(
            simpleExplanationApprentice = "El equipo enciende luces y ventilador pero no muestra imagen. Mediremos las bobinas finales de memoria RAM y del procesador (VCore) para saber si falta energía interna o si ya tiene todo y está trabado en BIOS/RAM.",
            simpleExplanationExpert = "Verificación de transición S3 (RAM VDDQ 1.2V/1.1V) y S0 (VCore CPU 0.75–1.25V) para discriminar falla eléctrica VRM vs fallo de inicialización POST/BIOS/RAM.",
            analogyTitle = "Analogía: Motor encendido pero sin arrancar la marcha",
            analogyText = "Los ventiladores girando significan que el tablero prendió. Ahora medimos si realmente le llegó combustible a la memoria RAM (1.2V) y al motor principal CPU (VCore ~1.0V).",
            circuitFlowTitle = "Etapa Final S3 (RAM) y S0 (VCore CPU)",
            circuitFlowSummary = "Toca PL_CPU para verificar voltajes finales con el equipo encendido.",
            circuitFlowStages = laptopPowerChain(activeIndex = 5),
            measurementSteps = listOf(
                MeasurementGuideStep(
                    stepNumber = 1,
                    title = "Medir Voltaje DC en bobina de RAM y bobinas de VCore CPU",
                    toolAndSetting = "Multímetro en Voltaje DC (20V)",
                    blackProbePlacement = "Chasis metálico USB/HDMI (Tierra/GND).",
                    redProbePlacement = "Bobina cercana a la memoria RAM y luego bobinas grandes junto al procesador.",
                    normalReading = "RAM: 1.20V (DDR4) / 1.10V (DDR5) y VCore: 0.75V – 1.25V.",
                    faultReading = "0.00V en RAM o 0.00V en VCore (secuencia detenida antes de S0).",
                    safetyWarning = "⚠️ Deja el disipador puesto sobre el CPU mientras mides con el equipo encendido.",
                    expertTip = "Si RAM está presente pero VCore = 0V, revisa señal VR_ON (3.3V) en el IC PWM del procesador.",
                    meterScale = MeterScaleType.V_DC_20V,
                    normalLcdValue = "0.96 V",
                    faultLcdValue = "0.00 V"
                )
            ),
            checklistItems = listOf(
                TutorChecklistItem("dt_q6_1", "Medí voltaje en bobina de RAM con equipo encendido", "1.2V / 1.1V"),
                TutorChecklistItem("dt_q6_2", "Medí voltaje en bobinas VCore junto al CPU", "0.75V – 1.25V")
            ),
            glossaryTags = listOf("VCore", "VDDQ", "PWM", "BIOS", "RSMRST#"),
            featuredSmdComponent = SmdVisualType.MOSFET_SO8
        )
    )

    private val outcomeMap: Map<String, TutorFourBlockContent> = mapOf(
        "out_short_vin" to TutorFourBlockContent(
            simpleExplanationApprentice = "¡Encontramos la falla! Hay un componente roto haciendo una fuga directa a tierra (corto) en la tubería principal de 19V (B+). Por seguridad, la placa bloquea el cargador para no quemarse.",
            simpleExplanationExpert = "Cortocircuito franco en bus B+/VIN posterior a CLR. Antes de inyectar tensión, descartar MOSFET High-Side de VCore/GPU perforado (continuidad B+ a bobinas CPU/GPU).",
            analogyTitle = "Analogía: Fuga directa al desagüe en la tubería maestra",
            analogyText = "Al inyectar poquita presión controlada (solo 1.0V a 1.5A), la fuga se delata calentando únicamente el capacitor o MOSFET roto y evaporando alcohol isopropílico al instante.",
            circuitFlowTitle = "Falla Aislada: Corto en Línea Principal 19V (B+)",
            circuitFlowSummary = "La energía se detiene por protección debido al corto en B+. Toca CLR para ver la técnica segura.",
            circuitFlowStages = laptopPowerChain(activeIndex = 2, isFaultAtActive = true, customFaultNote = "CORTO REAL en B+: un capacitor PC o MOSFET aterriza los 19V a GND."),
            measurementSteps = listOf(
                MeasurementGuideStep(
                    stepNumber = 1,
                    title = "Descartar MOSFET de CPU perforado ANTES de inyectar voltaje",
                    toolAndSetting = "Multímetro en Continuidad (🔊) — Placa SIN energía",
                    blackProbePlacement = "Resistencia sensor CLR (Línea B+).",
                    redProbePlacement = "Toca cada bobina de VCore (CPU) y GPU.",
                    normalReading = "No pita (OL / cientos de ohmios) — seguro para inyectar 1.0V.",
                    faultReading = "Pita (~0.0 Ω) = MOSFET de alta de CPU perforado (¡NO inyectes en B+!).",
                    safetyWarning = "⚠️ ¡PASO CRÍTICO!: Si B+ pita contra una bobina del CPU, retirar ese MOSFET ANTES de inyectar.",
                    expertTip = "Si un High-Side DrMOS está en corto, inyectar voltaje en B+ llega directo al silicio del CPU.",
                    meterScale = MeterScaleType.CONTINUITY,
                    normalLcdValue = "OL (Seguro)",
                    faultLcdValue = "0.2 Ω 🔊",
                    isFaultBeep = true
                ),
                MeasurementGuideStep(
                    stepNumber = 2,
                    title = "Localizar el componente caliente con inyección controlada (1.0V / 1.5A)",
                    toolAndSetting = "Fuente de Laboratorio a 1.0V máx. / Límite 1.5A–2.0A + Alcohol IPA",
                    blackProbePlacement = "Pinza negra de la fuente en Tierra/GND (poste de tornillo).",
                    redProbePlacement = "Pinza roja en la resistencia sensor CLR tras humedecer capacitores con IPA.",
                    normalReading = "Un solo capacitor PC o MOSFET evapora el alcohol al instante.",
                    faultReading = "Si nada entibia, sube lentamente a 1.5V–2.0A máximo sin pasar de 2V.",
                    safetyWarning = "⚠️ NUNCA inyectes 19V directo sobre un corto: máximo 1.0V–2.0V y límite 2A.",
                    expertTip = "Retira el capacitor PC culpable y re-mide Modo Diodo en CLR: debe subir inmediatamente sobre > 0.350V.",
                    meterScale = MeterScaleType.DIODE,
                    normalLcdValue = "0.455 V OK",
                    faultLcdValue = "0.001 V",
                    isFaultBeep = true
                )
            ),
            checklistItems = listOf(
                TutorChecklistItem("out_vin_1", "Verifiqué que NO hay continuidad entre CLR (B+) y bobinas VCore", "OL seguro"),
                TutorChecklistItem("out_vin_2", "Inyecté máx 1.0V / 1.5A y localicé el componente caliente", "Componente ubicado"),
                TutorChecklistItem("out_vin_3", "Retiré el componente dañado y confirmé > 0.350V en Modo Diodo", "Corto eliminado")
            ),
            glossaryTags = listOf("B+", "CLR", "MOSFET", "VCore", "SMD", "GND"),
            featuredSmdComponent = SmdVisualType.CAPACITOR_MLCC
        ),

        "out_input_mosfet_or_charger_ic" to TutorFourBlockContent(
            simpleExplanationApprentice = "¡Buenas noticias!: la placa principal NO está en corto. El problema está solo en la 'puerta de entrada': los 2 MOSFETs de entrada no se abren porque falta la orden del chip de carga (ACDET/REGN) o uno de los MOSFETs se dañó.",
            simpleExplanationExpert = "Bus B+ sin corto (> 0.350V) con 0V en CLR. Auditar IC Charger (BQ247xx/ISL887xx): VCC = 19V, ACDET = 2.4–2.8V, REGN = 6.0V y voltaje de Gate ACDRV (~25V en N-Ch).",
            analogyTitle = "Analogía: Portero sin señal para abrir la puerta",
            analogyText = "El edificio adentro está perfecto, pero el portero (IC de carga) no recibió la señal de 'cargador válido' (ACDET ~2.6V) y dejó cerradas las dos puertas de entrada (MOSFETs).",
            circuitFlowTitle = "Falla Aislada: Bloqueo en MOSFETs de Entrada / IC Carga",
            circuitFlowSummary = "La energía llega a TP1 pero se detiene exactamente en TP2 (MOSFETs).",
            circuitFlowStages = laptopPowerChain(activeIndex = 1, isFaultAtActive = true, customFaultNote = "Gate cerrado: revisar ACDET (2.6V), REGN (6V) y MOSFETs PQ1/PQ2."),
            measurementSteps = listOf(
                MeasurementGuideStep(
                    stepNumber = 1,
                    title = "Medir señal ACDET y REGN en el IC de Carga",
                    toolAndSetting = "Multímetro en Voltaje DC (20V)",
                    blackProbePlacement = "Chasis metálico USB/HDMI (GND).",
                    redProbePlacement = "Pin ACDET y Pin REGN del chip de carga (cerca de los MOSFETs de entrada).",
                    normalReading = "ACDET = 2.4V – 2.8V y REGN = 6.0V.",
                    faultReading = "ACDET < 2.4V (resistencia divisora abierta) o REGN = 0V (IC Charger dañado).",
                    safetyWarning = "⚠️ Usa punta fina aguja para no unir dos pines contiguos del chip QFN de carga.",
                    expertTip = "Si ACDET y REGN están bien pero el Gate (Pin 4) de PQ1/PQ2 mide 0V, revisa fuga Drain-Source en el 2do MOSFET.",
                    meterScale = MeterScaleType.V_DC_20V,
                    normalLcdValue = "2.62 V",
                    faultLcdValue = "0.00 V"
                )
            ),
            checklistItems = listOf(
                TutorChecklistItem("out_in_1", "Confirmé 19V en VCC del IC de carga", "19.0V DC"),
                TutorChecklistItem("out_in_2", "Medí ACDET (2.4V–2.8V) y REGN (6.0V)", "Señales verificadas"),
                TutorChecklistItem("out_in_3", "Probé ambos MOSFETs de entrada en Modo Diodo sin energía", "0.45V–0.60V / OL")
            ),
            glossaryTags = listOf("MOSFET", "ACDET", "CLR", "B+", "LDO"),
            featuredSmdComponent = SmdVisualType.MOSFET_SO8
        ),

        "out_backlight_circuit" to TutorFourBlockContent(
            simpleExplanationApprentice = "Tu laptop funciona bien por dentro (CPU, RAM y video OK): únicamente falta la luz LED trasera de la pantalla (Backlight). En la mayoría de los casos se quemó el fusible F1 de 19V junto al conector eDP.",
            simpleExplanationExpert = "Falla aislada a etapa Backlight eDP: verificar continuidad del fusible F1 (BL_PWR 19V), impedancia en lado panel (> 0.350V) y presencia de BL_ON (3.3V) y BKLT_PWM.",
            analogyTitle = "Analogía: Foco fundido con la imagen funcionando",
            analogyText = "Al alumbrar con linterna viste la imagen al fondo; eso confirma que el cerebro trabaja perfecto y solo hay que restaurar los 19V o la señal de encendido de las luces LED.",
            circuitFlowTitle = "Falla Aislada: Circuito Backlight eDP",
            circuitFlowSummary = "Toca F1 y BL_ON para comprobar el fusible sin quemar el conector.",
            circuitFlowStages = listOf(
                CircuitFlowStage("Video GPU/CPU", "HDMI OK", CircuitNodeStatus.ENERGIZED, "Procesador y datos OK.", "HDMI", "Monitor externo", "Imagen confirmada", "No es falla de RAM ni BIOS."),
                CircuitFlowStage("Fusible F1 19V", "REVISAR", CircuitNodeStatus.FAULT_STOP, "Causa #1 de pantalla oscura.", "F1", "Extremo 1 de F1", "Extremo 2 de F1", "Fusible abierto corta los 19V hacia los LEDs del panel."),
                CircuitFlowStage("Pin BL_ON", "3.3V", CircuitNodeStatus.CHECK_POINT, "Habilitación desde EC/Hall.", "BL_ON", "GND placa", "Pin BL_ON en conector eDP", "Si es 0V, revisa el sensor Hall de tapa cerrada."),
                CircuitFlowStage("LEDs Panel LCD", "SIN LUZ", CircuitNodeStatus.NO_POWER, "Iluminación trasera.", "eDP", "GND placa", "Flex eDP / Panel", "Si F1 y BL_ON están bien, el panel LCD tiene LEDs dañados.")
            ),
            measurementSteps = listOf(
                MeasurementGuideStep(
                    stepNumber = 1,
                    title = "Comprobar el Fusible F1 junto al conector eDP",
                    toolAndSetting = "Multímetro en Continuidad (🔊) — SIN BATERÍA",
                    blackProbePlacement = "Un extremo del fusible F1.",
                    redProbePlacement = "El otro extremo del fusible F1.",
                    normalReading = "Pita (0.0 Ω – 0.3 Ω) = fusible sano.",
                    faultReading = "OL (no pita) = fusible abierto; cambiar tras revisar que no haya corto en flex/panel.",
                    safetyWarning = "⚠️ DESCONECTA BATERÍA Y CARGADOR antes de tocar o desconectar el cable flex eDP.",
                    expertTip = "Antes de cambiar F1, mide en Modo Diodo el lado salida hacia GND: debe superar 0.350V.",
                    meterScale = MeterScaleType.CONTINUITY,
                    normalLcdValue = "0.1 Ω 🔊",
                    faultLcdValue = "OL"
                )
            ),
            checklistItems = listOf(
                TutorChecklistItem("out_bl_1", "Desconecté batería antes de manipular el conector eDP", "0V seguros"),
                TutorChecklistItem("out_bl_2", "Probé continuidad del fusible F1 de 19V", "Sano o abierto"),
                TutorChecklistItem("out_bl_3", "Verifiqué ausencia de corto en lado panel antes de reemplazar F1", "> 0.350 V")
            ),
            glossaryTags = listOf("eDP", "B+", "EC", "PWM", "GND"),
            featuredSmdComponent = SmdVisualType.EDP_FUSE
        )
    )

    private fun buildFallbackQuestion(node: DiagnosticQuestionNode): TutorFourBlockContent {
        val stageIdx = when {
            node.stageBadge.contains("ETAPA 1") -> 1
            node.stageBadge.contains("ETAPA 2") -> 3
            node.stageBadge.contains("ETAPA 3") -> 4
            else -> 5
        }
        val usesDiode = node.howToCheck.contains("Diodo", ignoreCase = true) ||
            node.question.contains("corto", ignoreCase = true)
        return TutorFourBlockContent(
            simpleExplanationApprentice = "Vamos a comprobar esta etapa puntual (${node.stageBadge}) para descartar si la energía fluye bien hasta aquí o si se detuvo antes.",
            simpleExplanationExpert = "${node.stageBadge}: validación directa de punto de control para aislar el bloque con fallo antes de intervenir componentes.",
            analogyTitle = "Analogía: Descarte por tramos en la tubería",
            analogyText = "En lugar de desarmar todo al azar, probamos una llave a la vez: si la lectura es normal avanzamos al siguiente tramo; si falla, ya sabemos exactamente en qué etapa trabajar.",
            circuitFlowTitle = "Flujo Actual: ${node.stageBadge}",
            circuitFlowSummary = "Toca el punto activo del diagrama para ver dónde colocar la punta negra y la punta roja.",
            circuitFlowStages = laptopPowerChain(activeIndex = stageIdx),
            measurementSteps = listOf(
                MeasurementGuideStep(
                    stepNumber = 1,
                    title = "Realizar comprobación de ${node.stageBadge}",
                    toolAndSetting = if (usesDiode) "Multímetro en Modo Diodo (->|-)" else "Multímetro en Voltaje DC (20V)",
                    blackProbePlacement = if (usesDiode) "Punto/bobina bajo prueba (Modo Diodo invertido)." else "Chasis metálico USB/HDMI (Tierra/GND).",
                    redProbePlacement = if (usesDiode) "Chasis metálico USB/HDMI (Tierra/GND)." else node.howToCheck,
                    normalReading = node.expectedReading,
                    faultReading = "Lectura en 0.00V, ausencia de reacción o corto a tierra.",
                    safetyWarning = if (usesDiode) "⚠️ Desconecta cargador y batería antes de medir en Modo Diodo." else "⚠️ Mantén pulso firme con punta fina para evitar puentes accidentales.",
                    expertTip = node.howToCheck,
                    meterScale = if (usesDiode) MeterScaleType.DIODE else MeterScaleType.V_DC_20V,
                    normalLcdValue = if (usesDiode) "0.340 V" else "3.30 V",
                    faultLcdValue = "0.00 V",
                    isFaultBeep = usesDiode
                )
            ),
            checklistItems = listOf(
                TutorChecklistItem("dt_${node.id}_1", "Preparé el multímetro en la escala exacta indicada", if (usesDiode) "Modo Diodo" else "Voltaje DC 20V"),
                TutorChecklistItem("dt_${node.id}_2", "Realicé la medición y comparé contra la lectura normal", node.expectedReading.take(36))
            ),
            glossaryTags = listOf("MOSFET", "ALW", "EC", "BIOS", "PCH", "VCore"),
            featuredSmdComponent = if (stageIdx <= 2) SmdVisualType.MOSFET_SO8 else SmdVisualType.COIL_INDUCTOR
        )
    }

    private fun buildFallbackOutcome(node: DiagnosticOutcomeNode): TutorFourBlockContent {
        val stageIdx = when {
            node.id.contains("vin") || node.id.contains("mosfet") -> 1
            node.id.contains("alw") || node.id.contains("buck") -> 3
            node.id.contains("ec") || node.id.contains("power_button") || node.id.contains("loop") -> 4
            else -> 5
        }
        val isShort = node.isCriticalShort
        return TutorFourBlockContent(
            simpleExplanationApprentice = node.summary,
            simpleExplanationExpert = "${node.isolatedStage}: ${node.summary} Componentes prioritarios: ${node.probableComponents.firstOrNull().orEmpty()}.",
            analogyTitle = "Analogía: Falla aislada en una sola habitación",
            analogyText = if (isShort) {
                "Al aislar el corto a esta única etapa, ya no necesitas buscar en toda la placa: solo revisa los componentes sospechosos de este bloque con energía controlada."
            } else {
                "Las etapas anteriores están sanas; enfoca tu multímetro únicamente en las señales de este bloque para encontrar el componente que no responde."
            },
            circuitFlowTitle = "Energía Detenida en: ${node.isolatedStage}",
            circuitFlowSummary = "El bloque en rojo indica exactamente dónde se detuvo la secuencia eléctrica.",
            circuitFlowStages = laptopPowerChain(
                activeIndex = stageIdx,
                isFaultAtActive = true,
                customFaultNote = node.summary
            ),
            measurementSteps = listOf(
                MeasurementGuideStep(
                    stepNumber = 1,
                    title = "Confirmar componente sospechoso con multímetro",
                    toolAndSetting = if (isShort) "Multímetro en Modo Diodo (->|-)" else "Multímetro en Voltaje DC (20V)",
                    blackProbePlacement = if (isShort) "Bobina o línea sospechosa de esta etapa." else "Chasis metálico USB/HDMI (Tierra/GND).",
                    redProbePlacement = if (isShort) "Chasis metálico USB/HDMI (Tierra/GND)." else node.multimeterVerification,
                    normalReading = if (isShort) "> 0.250 V tras aislar o retirar el componente dañado." else "Voltajes nominales de la etapa presentes y estables.",
                    faultReading = if (isShort) "0.000 V – 0.025 V 🔊 (corto confirmado en esta etapa)." else "0.00 V o señal habilitadora ausente.",
                    safetyWarning = if (isShort) "⚠️ SIN CARGADOR NI BATERÍA en Modo Diodo; al inyectar jamás superes el voltaje nominal del riel." else "⚠️ Revisa primero alimentación del IC antes de cambiar chips o flashear.",
                    expertTip = node.nextAction,
                    meterScale = if (isShort) MeterScaleType.DIODE else MeterScaleType.V_DC_20V,
                    normalLcdValue = if (isShort) "0.380 V" else "3.30 V",
                    faultLcdValue = if (isShort) "0.002 V" else "0.00 V",
                    isFaultBeep = isShort
                )
            ),
            checklistItems = node.probableComponents.mapIndexed { idx, comp ->
                TutorChecklistItem(
                    id = "out_${node.id}_$idx",
                    label = "Revisar: $comp",
                    expectedCheck = "Descartado / Reemplazado"
                )
            },
            glossaryTags = listOf("MOSFET", "PWM", "LDO", "EC", "BIOS", "PCH"),
            featuredSmdComponent = when {
                node.id.contains("bios") || node.id.contains("post") -> SmdVisualType.BIOS_SPI_8PIN
                node.id.contains("edp") || node.id.contains("backlight") -> SmdVisualType.EDP_FUSE
                isShort -> SmdVisualType.CAPACITOR_MLCC
                else -> SmdVisualType.MOSFET_SO8
            }
        )
    }
}
