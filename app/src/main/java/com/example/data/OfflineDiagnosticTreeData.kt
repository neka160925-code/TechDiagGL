package com.example.data

sealed interface DiagnosticTreeNode {
    val id: String
}

data class DiagnosticQuestionNode(
    override val id: String,
    val stageBadge: String,
    val question: String,
    val howToCheck: String,
    val expectedReading: String,
    val yesNextId: String,
    val noNextId: String
) : DiagnosticTreeNode

data class DiagnosticOutcomeNode(
    override val id: String,
    val stageBadge: String,
    val isolatedStage: String,
    val summary: String,
    val probableComponents: List<String>,
    val multimeterVerification: String,
    val nextAction: String,
    val isCriticalShort: Boolean = false
) : DiagnosticTreeNode

object OfflineDiagnosticTreeData {

    const val ROOT_ID = "q_led_charge"

    val nodes: Map<String, DiagnosticTreeNode> = listOf<DiagnosticTreeNode>(
        DiagnosticQuestionNode(
            id = "q_led_charge",
            stageBadge = "ETAPA 1 · ENTRADA DC",
            question = "¿Prende el LED de carga o indicador DC al conectar el cargador?",
            howToCheck = "Conecta el cargador original (o fuente de laboratorio en 19.0V limitada a 1.5A) sin batería primero.",
            expectedReading = "LED encendido/parpadeando; consumo standby normal 0.005A–0.030A.",
            yesNextId = "q_power_button_spin",
            noNextId = "q_19v_after_mosfets"
        ),
        DiagnosticQuestionNode(
            id = "q_19v_after_mosfets",
            stageBadge = "ETAPA 1 · PROTECCIÓN VIN",
            question = "¿Llegan 19V VIN después de los 2 MOSFETs de entrada o en la resistencia Shunt CLR?",
            howToCheck = "Punta negra a GND (carcasa USB/HDMI) y roja en la resistencia grande PR/CLR (R010/R020) cercana al conector DC.",
            expectedReading = "19.0V–20.0V DC estables.",
            yesNextId = "q_alw_rails",
            noNextId = "q_19v_short_vin"
        ),
        DiagnosticQuestionNode(
            id = "q_19v_short_vin",
            stageBadge = "ETAPA 1 · IMPEDANCIA VIN",
            question = "Sin cargador ni batería: ¿La línea 19V VIN / B+ (resistencia CLR) marca corto a tierra?",
            howToCheck = "Multímetro en Modo Diodo (punta ROJA a GND, NEGRA a la CLR) o en Ohmios (Ω).",
            expectedReading = "Normal: > 0.350V (kΩ). Corto real: 0.000V–0.015V (< 5 Ω).",
            yesNextId = "out_short_vin",
            noNextId = "out_input_mosfet_or_charger_ic"
        ),
        DiagnosticQuestionNode(
            id = "q_power_button_spin",
            stageBadge = "ETAPA 2 · ARRANQUE",
            question = "Al pulsar el botón Power, ¿gira el ventilador o sube el consumo por encima de 100 mA?",
            howToCheck = "Observa el ventilador, LEDs de encendido o el amperímetro de la fuente al presionar Power.",
            expectedReading = "Salto de corriente de 0.015A -> 0.250A+ o giro de cooler.",
            yesNextId = "q_fan_turns_off",
            noNextId = "q_alw_rails"
        ),
        DiagnosticQuestionNode(
            id = "q_alw_rails",
            stageBadge = "ETAPA 2 · FUENTES STANDBY",
            question = "¿Están presentes +3.3V_ALW y +5V_ALW en las bobinas primarias?",
            howToCheck = "Con cargador conectado, mide las dos bobinas cercanas al IC Buck primario o Pin 8 del chip BIOS.",
            expectedReading = "+3.3V y +5.0V DC presentes (en modelos modernos 5V puede aparecer tras Power).",
            yesNextId = "q_pwrbtn_drop",
            noNextId = "q_alw_short"
        ),
        DiagnosticQuestionNode(
            id = "q_alw_short",
            stageBadge = "ETAPA 2 · CORTO EN ALW",
            question = "Sin energía: ¿Alguna bobina +3.3V_ALW o +5V_ALW marca corto a tierra en Modo Diodo?",
            howToCheck = "Punta ROJA a GND y NEGRA en cada bobina primaria en Modo Diodo.",
            expectedReading = "Normal: > 0.200V. Corto: < 0.030V (< 10 Ω).",
            yesNextId = "out_short_alw",
            noNextId = "out_primary_buck_ic"
        ),
        DiagnosticQuestionNode(
            id = "q_pwrbtn_drop",
            stageBadge = "ETAPA 3 · DISPARO EC/KBC",
            question = "¿El botón Power tiene 3.3V en reposo y cae a 0V al pulsarlo (y hay 3.0V en pila CMOS)?",
            howToCheck = "Mide el pin PWRBTN# en el botón/conector y el voltaje de la batería CR2032.",
            expectedReading = "3.3V -> 0.0V al presionar; pila CMOS >= 2.8V.",
            yesNextId = "out_ec_or_pch_sleep",
            noNextId = "out_power_button_ec"
        ),
        DiagnosticQuestionNode(
            id = "q_fan_turns_off",
            stageBadge = "ETAPA 3 · PROTECCIÓN S3/S0",
            question = "¿El ventilador gira solo 1–5 segundos y el equipo se apaga o entra en bucle de reinicio?",
            howToCheck = "Observa si los LEDs parpadean y se cortan al instante de intentar subir a S0.",
            expectedReading = "Estable encendido sin apagado súbito.",
            yesNextId = "out_power_loop_ocp",
            noNextId = "q_external_video"
        ),
        DiagnosticQuestionNode(
            id = "q_external_video",
            stageBadge = "ETAPA 4 · SALIDA DE VIDEO",
            question = "¿Da imagen en un monitor externo conectado por HDMI / DisplayPort / USB-C?",
            howToCheck = "Desconecta el flex interno si sospechas corto y prueba por HDMI esperando 15–20s.",
            expectedReading = "Logo de fabricante o BIOS visible en monitor externo.",
            yesNextId = "q_flashlight_lcd",
            noNextId = "q_vcore_present"
        ),
        DiagnosticQuestionNode(
            id = "q_flashlight_lcd",
            stageBadge = "ETAPA 4 · PANEL / BACKLIGHT",
            question = "Iluminando la pantalla interna de lado con una linterna, ¿se distingue imagen tenue sin luz?",
            howToCheck = "Enciende la laptop en un ambiente poco iluminado y acerca la linterna al panel LCD.",
            expectedReading = "Se alcanza a leer el logo o escritorio muy oscuro al fondo.",
            yesNextId = "out_backlight_circuit",
            noNextId = "out_edp_flex_or_panel"
        ),
        DiagnosticQuestionNode(
            id = "q_vcore_present",
            stageBadge = "ETAPA 5 · S3 RAM & S0 VCORE",
            question = "¿Están presentes los voltajes en bobinas de RAM (1.2V/1.1V) y VCore CPU (~0.8V–1.2V)?",
            howToCheck = "Mide las bobinas alrededor del socket/CPU y la bobina cercana a los slots DDR.",
            expectedReading = "RAM: 1.20V DDR4 / 1.10V DDR5; VCore: 0.75V–1.25V.",
            yesNextId = "out_post_bios_hang",
            noNextId = "out_missing_s3_s0_vcore"
        ),

        // RESULTADOS FINALES AISLADOS
        DiagnosticOutcomeNode(
            id = "out_short_vin",
            stageBadge = "DIAGNÓSTICO AISLADO",
            isolatedStage = "Corto Real en Línea Primaria 19V VIN / B+",
            summary = "Existe una derivación directa a tierra en el riel principal de 19V antes o después de la CLR.",
            probableComponents = listOf(
                "Capacitor cerámico SMD (PC) fisurado o en corto en línea B+",
                "MOSFET de alta de VCore/GPU perforado (¡cuidado al inyectar!)",
                "MOSFET de entrada o diodo TVS de protección quemado"
            ),
            multimeterVerification = "Confirma 0.000V–0.015V en CLR. Mide primero los MOSFETs de VCore entre Drain (B+) y Source (bobina CPU): si alguno pita, retíralo antes de inyectar.",
            nextAction = "Inyecta máx. 1.0V–2.0V con límite 2.0A en la CLR y aplica alcohol isopropílico o cámara térmica para localizar el componente que se calienta.",
            isCriticalShort = true
        ),
        DiagnosticOutcomeNode(
            id = "out_input_mosfet_or_charger_ic",
            stageBadge = "DIAGNÓSTICO AISLADO",
            isolatedStage = "Bloqueo en MOSFETs de Entrada o IC de Carga",
            summary = "La línea B+ está sana (sin corto), pero el circuito de entrada bloquea el paso de los 19V hacia la CLR.",
            probableComponents = listOf(
                "Primer o segundo MOSFET de entrada abierto / con fuga",
                "IC de Carga (BQ247xx / ISL887xx) sin señal ACDET o REGN",
                "Conector DC Jack o pin central de identificación (ID/PS_ID) dañado"
            ),
            multimeterVerification = "Mide en el IC de carga: VCC = 19V, ACDET = 2.4V–2.8V, REGN = 6.0V y Gate de los MOSFETs de entrada (~24V–25V si son canal N, ~8V–12V si son canal P).",
            nextAction = "Verifica resistencias divisoras de ACDET; si ACDET y REGN están bien pero el Gate sigue en 0V, revisa si el 2do MOSFET o el IC de carga fallaron."
        ),
        DiagnosticOutcomeNode(
            id = "out_short_alw",
            stageBadge = "DIAGNÓSTICO AISLADO",
            isolatedStage = "Corto en Fuente Standby +3.3V_ALW o +5V_ALW",
            summary = "La fuente primaria se autoprotege porque uno de los rieles Always-On está aterrizado a GND.",
            probableComponents = listOf(
                "Embedded Controller (EC/KBC) en corto interno",
                "Capacitor SMD en línea +3.3V_ALW / +5V_ALW",
                "Chip de red LAN, Audio, controlador USB o PCH en corto"
            ),
            multimeterVerification = "Desuelda la bobina (PL) o abre el jumper (PJ) de la línea dañada para confirmar si el corto viene del IC Buck o del lado de la carga.",
            nextAction = "Inyecta máximo el voltaje nominal del riel (3.3V máx en línea 3.3V, 1.5A) con alcohol o cámara térmica para detectar qué integrado se calienta.",
            isCriticalShort = true
        ),
        DiagnosticOutcomeNode(
            id = "out_primary_buck_ic",
            stageBadge = "DIAGNÓSTICO AISLADO",
            isolatedStage = "Fuente Standby +3.3V_ALW / +5V_ALW Sin Oscilar",
            summary = "No hay corto en las bobinas primarias, pero el IC Buck no genera los voltajes de standby.",
            probableComponents = listOf(
                "IC Buck primario (+3.3V/+5V) sin señal EN / ENTRIP",
                "Regulador interno LDO (VREG3 / VREG5) ausente o caído",
                "MOSFETs integrados o externos de la fuente ALW dañados"
            ),
            multimeterVerification = "Mide VIN (19V) en el IC primario, VREG3 (3.3V), VREG5 (5.0V) y el pin EN/TON.",
            nextAction = "Si hay 19V VIN pero faltan VREG3/VREG5 sin corto en esos pines, reemplaza el IC Buck primario."
        ),
        DiagnosticOutcomeNode(
            id = "out_power_button_ec",
            stageBadge = "DIAGNÓSTICO AISLADO",
            isolatedStage = "Falla de Botón Power, Flex de Teclado o Alimentación EC",
            summary = "La señal de encendido no cae a 0V o la placa carece de condiciones básicas de RTC/EC.",
            probableComponents = listOf(
                "Microswitch de encendido o cinta flex de teclado dañada",
                "Pila CMOS (CR2032) agotada (< 2.5V) bloqueando arranque en Intel/AMD",
                "Sulfatación en conector de teclado o línea PWRBTN#"
            ),
            multimeterVerification = "Haz puente momentáneo directo en el pad PWR_SW/PWRBTN# hacia GND en la placa madre (con multímetro/pinzas finas).",
            nextAction = "Si enciende al puentear en placa, cambia el flex/botón. Si PWRBTN# tiene 0V fijos sin pulsar, revisa capacitor en paralelo o teclado en corto."
        ),
        DiagnosticOutcomeNode(
            id = "out_ec_or_pch_sleep",
            stageBadge = "DIAGNÓSTICO AISLADO",
            isolatedStage = "Placa Trabada Entre S5 y S3 (EC / BIOS / PCH)",
            summary = "Existen 3.3V/5V ALW y el botón cae a 0V, pero la placa no despierta las fuentes secundarias.",
            probableComponents = listOf(
                "Firmware EC o BIOS corrupto impidiendo liberar RSMRST# o PM_SLP_S3#",
                "Cristal oscilador de 32.768 kHz dañado",
                "Sensor Hall de tapa cerrada activado o PCH/SoC con falla"
            ),
            multimeterVerification = "Mide LID_SW# (debe ser 3.3V), RSMRST# (3.3V) y al pulsar Power observa si PM_SLP_S4# y PM_SLP_S3# suben a 3.3V.",
            nextAction = "Desconecta teclado/periféricos, verifica pila CMOS y respalda/reprograma el chip BIOS con programador CH341A respetando 1.8V o 3.3V."
        ),
        DiagnosticOutcomeNode(
            id = "out_power_loop_ocp",
            stageBadge = "DIAGNÓSTICO AISLADO",
            isolatedStage = "Protección OCP / Bucle de Reinicio S3 -> S0",
            summary = "El equipo intenta arrancar pero una fuente secundaria entra en corto o falta una señal PGOOD.",
            probableComponents = listOf(
                "Corto en riel secundario (+1.8V, +1.05V, RAM VDDQ o VCore/GPU)",
                "Transistor/Switch de transferencia (Load Switch) dañado",
                "BIOS corrupta o módulo de memoria RAM defectuoso"
            ),
            multimeterVerification = "Con equipo apagado, mide Modo Diodo en TODAS las bobinas secundarias y pines de salida de los Load Switches.",
            nextAction = "Retira RAM, SSD y Wi-Fi; prueba con una RAM buena conocida. Si persiste el bucle en 2s, busca la bobina que nunca alcanza voltaje o está en corto.",
            isCriticalShort = true
        ),
        DiagnosticOutcomeNode(
            id = "out_backlight_circuit",
            stageBadge = "DIAGNÓSTICO AISLADO",
            isolatedStage = "Falla Exclusiva en Circuito Backlight (Imagen sin Luz)",
            summary = "GPU, CPU, RAM y datos eDP funcionan; únicamente falta la retroiluminación del panel LCD.",
            probableComponents = listOf(
                "Fusible SMD (F1/F2) de 19V BL_PWR abierto junto al conector eDP",
                "Señal BL_ON / BKLT_EN en 0V por sensor Hall o EC",
                "Tiras LED internas de la pantalla o cable flex eDP cortado"
            ),
            multimeterVerification = "¡Desconecta batería antes de tocar el flex! Mide en conector eDP encendido: BL_PWR = 19V, LCD_VDD = 3.3V, BL_ON = 3.3V, PWM = ~2.0–3.3V.",
            nextAction = "Si el fusible está abierto, mide en diodo el lado del panel antes de reemplazarlo para descartar corto en el cable flex o pantalla."
        ),
        DiagnosticOutcomeNode(
            id = "out_edp_flex_or_panel",
            stageBadge = "DIAGNÓSTICO AISLADO",
            isolatedStage = "Falla en Bus de Video eDP / Flex / Pantalla LCD",
            summary = "Hay video externo por HDMI pero el panel interno no muestra ni imagen tenue con linterna.",
            probableComponents = listOf(
                "Cable flex eDP dañado en la bisagra o pines sulfatados",
                "Ausencia de 3.3V LCD_VDD hacia la placa T-Con del display",
                "Panel LCD dañado"
            ),
            multimeterVerification = "Sin batería, inspecciona pines del conector eDP al microscopio y mide continuidad del fusible/switch 3.3V LCD_VDD.",
            nextAction = "Prueba con otro panel LCD o flex eDP compatible; si falta LCD_VDD 3.3V, revisa el MOSFET/switch que lo alimenta y señal PANEL_VDD_EN."
        ),
        DiagnosticOutcomeNode(
            id = "out_missing_s3_s0_vcore",
            stageBadge = "DIAGNÓSTICO AISLADO",
            isolatedStage = "Falla en Etapa S3 (RAM) o S0 (VCore CPU/GPU)",
            summary = "El equipo gira ventiladores pero no genera voltaje de memoria RAM o de núcleo CPU.",
            probableComponents = listOf(
                "IC controlador PWM de VCore sin señal VR_ON (3.3V)",
                "DrMOS o MOSFET de alta/baja de fase VCore dañado",
                "Fuente de memoria RAM (VDDQ 1.2V/1.1V) caída bloqueando ALL_SYS_PWRGD"
            ),
            multimeterVerification = "Mide bobina RAM (1.2V/1.1V); luego mide pin VR_ON y VCC (5V) en el IC PWM del procesador.",
            nextAction = "Si falta RAM, repara esa fuente primero (sin RAM no nace VCore). Si VR_ON = 3.3V pero VCore = 0V, revisa resistencia bootstrap o reemplaza PWM/DrMOS."
        ),
        DiagnosticOutcomeNode(
            id = "out_post_bios_hang",
            stageBadge = "DIAGNÓSTICO AISLADO",
            isolatedStage = "Todos los Voltajes Presentes Sin POST (No Video)",
            summary = "La secuencia eléctrica completa está presente (incluyendo VCore), pero el sistema no completa el POST.",
            probableComponents = listOf(
                "Módulo RAM incompatible, sucio o ranura SO-DIMM con soldadura fría",
                "Chip BIOS corrupto o región Intel ME dañada",
                "Falla térmica/BGA en CPU, PCH o GPU dedicada"
            ),
            multimeterVerification = "Verifica voltaje VCore estable (y leve bajada al inicializar), voltaje VPP 2.5V en RAM y actividad breve SPI en Pin 1/6 de BIOS.",
            nextAction = "Limpia ranuras y prueba RAM conocida en cada slot sin SSD ni batería; si el consumo queda fijo (0.25A–0.45A), respalda y reprograma el chip BIOS."
        )
    ).associateBy { it.id }
}
