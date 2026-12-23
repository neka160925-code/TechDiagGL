package com.example.data

import com.example.model.SchematicTermDef

/**
 * Diccionario offline de siglas de esquemáticos y electrónica de laptops.
 * Permite hacer tocables términos como MOSFET, PWM, LDO, EC, BIOS, PCH, CLR, B+, etc.
 * para mostrar su tarjeta emergente adaptada a Modo Aprendiz o Modo Técnico.
 */
object SchematicGlossaryData {

    val coreQuickAcronyms: List<String> = listOf(
        "MOSFET", "PWM", "LDO", "EC", "BIOS", "PCH", "CLR", "B+"
    )

    val terms: List<SchematicTermDef> = listOf(
        SchematicTermDef(
            acronym = "MOSFET",
            aliases = listOf("MOSFETs", "PQ", "FET"),
            fullName = "Transistor de Efecto de Campo (Llave Electrónica)",
            apprenticeDefinition = "Es una llave de paso electrónica sin partes móviles. Deja pasar o corta la energía según la orden que recibe en su pin Gate (compuerta). En laptops se usan en pares a la entrada para proteger la placa.",
            expertDefinition = "Interruptor semiconductor controlado por tensión Vgs (N-Channel requiere Gate ~+5V a +6V sobre Source; P-Channel conduce con Gate por debajo de Source). En 8 pines SO-8/DFN: 1–3 Source, 4 Gate, 5–8 Drain.",
            typicalMeasurement = "Modo Diodo sin energía: Drain-Source = 0.450V–0.600V en un sentido y OL al invertir; Gate a GND > 0.400V."
        ),
        SchematicTermDef(
            acronym = "PWM",
            aliases = listOf("Buck", "IC Buck"),
            fullName = "Modulación por Ancho de Pulso (Controlador de Fuente)",
            apprenticeDefinition = "Es el chip 'director de orquesta' que abre y cierra MOSFETs miles de veces por segundo para bajar los 19V del cargador a voltajes más bajos y seguros como 3.3V, 5V o 1.0V sin derrochar calor.",
            expertDefinition = "Controlador Buck síncrono que conmuta MOSFETs de alta/baja (o DrMOS) mediante pulsos UGATE/LGATE y realimentación FB/CS para regular rieles ALW, VDDQ o VCore.",
            typicalMeasurement = "Requiere VIN (19V), señal EN (3.3V), alimentación VCC/LDO (5V) y salida estable en bobina PL."
        ),
        SchematicTermDef(
            acronym = "LDO",
            aliases = listOf("VREG3", "VREG5", "LDO3", "LDO5"),
            fullName = "Regulador Lineal de Baja Caída (Fuente Auxiliar Interna)",
            apprenticeDefinition = "Es una mini-fuente sencilla dentro del chip principal que entrega poquita corriente (3.3V o 5V) apenas conectas el cargador para despertar al cerebro de encendido (EC) antes de arrancar las fuentes grandes.",
            expertDefinition = "Regulador lineal integrado en el IC Buck primario (VREG3/VREG5). Suministra corriente limitada (~100 mA) para polarizar lógica interna, EC y BIOS antes de habilitar los canales SMPS principales.",
            typicalMeasurement = "Voltaje DC en pin VREG3 = 3.3V y VREG5 = 5.0V con cargador conectado; en Diodo > 0.300V."
        ),
        SchematicTermDef(
            acronym = "EC",
            aliases = listOf("KBC", "Super I/O", "SIO"),
            fullName = "Embedded Controller (Controlador Embebido / Cerebro de Encendido)",
            apprenticeDefinition = "Es el 'guardia de seguridad' de la laptop. Siempre está despierto con 3.3V revisando si conectaste el cargador, si pulsaste el botón Power, si la tapa está abierta y qué temperatura tiene el equipo.",
            expertDefinition = "Microcontrolador LPC/eSPI (ITE, ENE, Nuvoton, MEC) alimentado por +3.3V_ALW/LDO3. Gestiona ACIN, PWRBTN#, LID_SW#, teclado, ventilador y secuencia RSMRST# -> PBTN_OUT# hacia el PCH.",
            typicalMeasurement = "Alimentación VCC = 3.3V ALW; ACIN = 3.3V con cargador; PWRBTN# cae de 3.3V a 0V al pulsar."
        ),
        SchematicTermDef(
            acronym = "BIOS",
            aliases = listOf("UEFI", "SPI"),
            fullName = "Sistema Básico de Entrada/Salida (Memoria de Arranque)",
            apprenticeDefinition = "Es un chip pequeño de 8 patitas que guarda las 'instrucciones de nacimiento' de la laptop. Cuando presionas encendido, le enseña al procesador cómo revisar la RAM, la pantalla y arrancar Windows.",
            expertDefinition = "Memoria Flash SPI NOR (8 pines SOIC-8/WSON-8) que almacena firmware UEFI, tablas ACPI y región Intel ME/AMD PSP. Opera a 3.3V (sufijo FV/JV) o 1.8V (sufijo FW/JW).",
            typicalMeasurement = "Pin 8 (VCC) = 3.3V o 1.8V según matrícula; Pin 1 (CS#) y Pin 6 (CLK) muestran actividad breve al encender."
        ),
        SchematicTermDef(
            acronym = "PCH",
            aliases = listOf("Chipset", "SoC"),
            fullName = "Platform Controller Hub (Chipset Coordinador)",
            apprenticeDefinition = "Es el 'director de tráfico' que conecta el procesador con los puertos USB, el disco SSD, la red, el audio y el reloj interno. En laptops modernas suele venir integrado junto al CPU en el mismo encapsulado (SoC).",
            expertDefinition = "Hub de plataforma encargado del bloque RTC (cristal 32.768 kHz), buses PCIe/SATA/USB/SPI y máquina de estados ACPI (recibe RSMRST# y PBTN_OUT#; libera PM_SLP_S4#, PM_SLP_S3# y PLT_RST#).",
            typicalMeasurement = "Requiere RTCVCC >= 2.8V, +3.3V_ALW, RSMRST# = 3.3V y cristal de 32.768 kHz oscilando."
        ),
        SchematicTermDef(
            acronym = "CLR",
            aliases = listOf("Shunt", "PR101", "PR301"),
            fullName = "Current Limiting Resistor (Resistencia Sensor de Corriente)",
            apprenticeDefinition = "Es una resistencia grande y plana (suele decir R010 o R020) justo después de los MOSFETs de entrada. Sirve como 'medidor de consumo' para que la placa sepa cuánta corriente está entrando y es el mejor punto para medir si los 19V pasaron la entrada.",
            expertDefinition = "Resistencia shunt de precisión (0.010 Ω – 0.020 Ω) conectada a los pines ACP/ACN del IC Charger. Separa la etapa de entrada de la línea principal B+/VIN.",
            typicalMeasurement = "Voltaje DC: 19.0V–20.0V estables. Modo Diodo sin energía: > 0.350V a GND (0.000V = corto en B+)."
        ),
        SchematicTermDef(
            acronym = "B+",
            aliases = listOf("VIN", "PPBUS_G3H", "19V VIN"),
            fullName = "Línea Principal de Alimentación (Bus Primario 19V)",
            apprenticeDefinition = "Es la 'tubería maestra' que lleva los 19V (o voltaje de batería) a lo largo de toda la placa madre para alimentar a todas las fuentes internas. Si hay una fuga (corto) aquí, toda la laptop se queda muerta.",
            expertDefinition = "Bus primario de distribución de potencia (+19V adaptador / +11–16V batería) posterior a la resistencia CLR que alimenta los drains de alta de todos los conversores Buck secundarios.",
            typicalMeasurement = "Con cargador: 19.0V DC. Sin energía (Modo Diodo, Roja a GND): > 0.350V."
        ),
        SchematicTermDef(
            acronym = "ALW",
            aliases = listOf("3.3V ALW", "5V ALW", "+3.3V_ALW", "+5V_ALW"),
            fullName = "Always-On (Fuentes Siempre Encendidas de 3.3V y 5V)",
            apprenticeDefinition = "Son los voltajes que viven en la placa desde que enchufas el cargador, incluso antes de apretar el botón de encendido. Mantienen vivo el botón Power, el EC y la BIOS.",
            expertDefinition = "Rieles de estado S5 generados por el IC Buck primario (+3.3V_ALW y +5V_ALW). En plataformas recientes las bobinas principales pueden habilitarse tras PWRBTN# mientras los LDOs ya están presentes.",
            typicalMeasurement = "Voltaje DC: +3.3V y +5.0V en sus bobinas. Modo Diodo sin energía: > 0.200V."
        ),
        SchematicTermDef(
            acronym = "VCore",
            aliases = listOf("VRM", "DrMOS", "VCC_CORE"),
            fullName = "Voltaje de Núcleo del Procesador y Etapa VRM",
            apprenticeDefinition = "Es el voltaje bajito (alrededor de 0.8V a 1.2V) pero con mucha fuerza (amperios) que alimenta al cerebro CPU. Como el procesador tiene millones de transistores, su resistencia natural es muy baja y hace pitar el multímetro SIN estar en corto.",
            expertDefinition = "Riel de alta corriente en estado S0 regulado por fases Buck/DrMOS bajo control SVID/PWM habilitado por VR_ON. Impedancia natural típica de 1.5 Ω a 25 Ω según TDP.",
            typicalMeasurement = "Encendida: 0.75V–1.25V DC. Apagada en Ohmios: 2 Ω–25 Ω es normal; < 0.3 Ω indica corto real."
        ),
        SchematicTermDef(
            acronym = "GND",
            aliases = listOf("Tierra", "Masa"),
            fullName = "Ground (Tierra / Referencia 0 Voltios)",
            apprenticeDefinition = "Es el punto de retorno de toda la electricidad (0V), como el desagüe de una tubería. Para medir voltajes siempre apoyas la punta negra del multímetro en una zona metálica de Tierra (como la carcasa de un puerto USB o HDMI).",
            expertDefinition = "Plano de referencia 0V común en la PCB conectado a blindajes de puertos, postes de tornillo con anillo de cobre y terminal negativo del adaptador DC.",
            typicalMeasurement = "0.0 Ω entre cualquier carcasa metálica de puerto y el plano negativo."
        ),
        SchematicTermDef(
            acronym = "eDP",
            aliases = listOf("Backlight", "BL_PWR", "LCD_VDD", "BL_ON"),
            fullName = "Embedded DisplayPort (Conector de Pantalla Interna)",
            apprenticeDefinition = "Es el enchufe donde se conecta el cable plano de la pantalla de la laptop. Lleva tanto los datos de imagen (3.3V) como la energía fuerte de las luces LED traseras (19V Backlight). ¡Nunca lo desconectes con la batería puesta!",
            expertDefinition = "Interfaz diferencial de video hacia el panel LCD. Pines críticos de potencia/control: BL_PWR (19V/VBAT con fusible F1), LCD_VDD (3.3V T-Con), BL_ON/BKLT_EN (3.3V) y BKLT_PWM.",
            typicalMeasurement = "Encendida: BL_PWR = 19V, LCD_VDD = 3.3V, BL_ON = 3.3V, PWM = 2.0V–3.3V."
        ),
        SchematicTermDef(
            acronym = "RSMRST#",
            aliases = listOf("PM_SLP_S3#", "PM_SLP_S4#", "PWRBTN#", "VR_ON", "PGOOD", "PLT_RST#"),
            fullName = "Señales de Secuencia ACPI (Órdenes de Encendido)",
            apprenticeDefinition = "Son mensajes de 'todo listo' que se pasan los chips entre sí en orden. Cuando llevan el símbolo '#' al final significa que se activan al bajar a 0V; las demás se activan al subir a 3.3V.",
            expertDefinition = "Secuencia lógica S5->S3->S0: EC libera RSMRST# (3.3V) al PCH -> tras PWRBTN# (3.3V->0V) PCH sube PM_SLP_S4# (RAM) y PM_SLP_S3# (S0) -> ALL_SYS_PWRGD dispara VR_ON -> VCore -> PLT_RST#.",
            typicalMeasurement = "En estado encendido (S0): RSMRST#, SLP_S4#, SLP_S3#, VR_ON y PLT_RST# deben medir ~3.3V."
        ),
        SchematicTermDef(
            acronym = "ESD",
            aliases = listOf("Antiestática"),
            fullName = "Electrostatic Discharge (Descarga Electrostática)",
            apprenticeDefinition = "Es la chispa invisible de electricidad estática que acumula tu cuerpo al caminar o frotar ropa. Aunque no la sientas, puede quemar chips delicados como la RAM, BIOS o PCH con solo tocarlos.",
            expertDefinition = "Descarga transitoria de alto voltaje (>2 kV) capaz de perforar el óxido de compuerta en MOSFETs CMOS e integrados de baja geometría. Mitigar con pulsera/tapete conectado a tierra.",
            typicalMeasurement = "Descargar tocando chasis metálico a tierra antes de manipular la placa."
        ),
        SchematicTermDef(
            acronym = "ACDET",
            aliases = listOf("REGN", "ACDRV", "ACOK"),
            fullName = "Adapter Detect (Detección de Cargador en IC Charger)",
            apprenticeDefinition = "Es una señal de aviso (alrededor de 2.6V) que le dice al chip de carga: '¡Ey, ya conectaron el cargador correcto!'. Si esa señal falla, los MOSFETs de entrada se quedan cerrados y la placa no recibe 19V.",
            expertDefinition = "Divisor resistivo conectado a VIN que habilita al IC Charger (ej. BQ247xx) cuando supera 2.4V–2.8V, generando REGN (6V) y bomba de carga ACDRV (~25V) hacia los gates de entrada.",
            typicalMeasurement = "ACDET = 2.4V–2.8V DC; REGN = 6.0V DC; ACDRV = ~24V–25V (canal N)."
        ),
        SchematicTermDef(
            acronym = "CMOS",
            aliases = listOf("RTC", "CR2032"),
            fullName = "Memoria de Reloj y Ajustes de BIOS (Pila 3V)",
            apprenticeDefinition = "Es la memoria alimentada por la pila redonda plateada (CR2032) que mantiene la hora y la configuración de la placa. En muchas laptops modernas, si esa pila baja de 2.5V el equipo se niega a encender.",
            expertDefinition = "Circuito RTC (Real Time Clock) alimentado por +3V_RTC desde pila CR2032/batería principal. Mantiene el cristal de 32.768 kHz y registros CMOS del PCH.",
            typicalMeasurement = "Voltaje DC directo en la pila CR2032: >= 2.85V (nueva 3.0V–3.3V)."
        ),
        SchematicTermDef(
            acronym = "VDDQ",
            aliases = listOf("RAM", "DDR4", "DDR5"),
            fullName = "Voltaje Principal de Memoria RAM",
            apprenticeDefinition = "Es la fuente que despierta los módulos de memoria RAM cuando aprietas el botón Power (1.2V en DDR4 o 1.1V en DDR5). Si falta este voltaje, el procesador nunca arranca.",
            expertDefinition = "Riel de estado S3 habilitado por PM_SLP_S4#. DDR3L = 1.35V, DDR4 = 1.20V (con VPP 2.5V y VTT 0.6V), DDR5 = 1.10V (PMIC en módulo).",
            typicalMeasurement = "Encendida: 1.20V (DDR4) o 1.10V (DDR5). Modo Diodo apagada: 0.080V–0.280V."
        ),
        SchematicTermDef(
            acronym = "SMD",
            aliases = listOf("PC", "PL", "PR"),
            fullName = "Surface Mount Device (Componentes de Montaje Superficial)",
            apprenticeDefinition = "Son los componentes diminutos soldados directamente sobre la superficie de la placa madre. En los planos llevan letras: PC/C = capacitor, PL/L = bobina, PR/R = resistencia, PQ = MOSFET.",
            expertDefinition = "Empaquetados sin orificio pasante (0402, 0603, 0805, QFN, BGA) identificados por designadores de esquemático (P = Power section).",
            typicalMeasurement = "Bobina PL: ~0.0 Ω entre extremos. Capacitor PC: nunca debe pitar a tierra en ambos lados en rieles altos."
        ),
        SchematicTermDef(
            acronym = "OCP",
            aliases = listOf("TVS"),
            fullName = "Protección Contra Sobrecorriente (Auto-protección)",
            apprenticeDefinition = "Es como el 'breaker' o pastilla térmica de tu casa: cuando detecta un corto o consumo peligroso en alguna parte de la placa, apaga todo en 1 segundo para evitar que salga humo.",
            expertDefinition = "Over-Current Protection en el IC Charger o controladores Buck secundarios; corta la salida al superar el umbral de corriente sensado en la resistencia CLR o RDS(on).",
            typicalMeasurement = "Síntoma típico: ventilador gira 1–3s o fuente sube de golpe y cae a 0.000A en bucle."
        ),
        SchematicTermDef(
            acronym = "GPT",
            aliases = listOf("EFI", "BitLocker"),
            fullName = "Tabla de Particiones Moderna (UEFI / EFI)",
            apprenticeDefinition = "Es el formato moderno con el que se organizan los discos SSD para Windows 10 y 11. Incluye una partición oculta pequeña llamada EFI (~100 MB) que guarda el archivo de arranque.",
            expertDefinition = "GUID Partition Table requerida por firmware UEFI. El cargador reside en la partición FAT32 ESP/EFI reparable con bcdboot C:\\Windows /s S: /f UEFI.",
            typicalMeasurement = "En diskpart -> list vol: partición FAT32 de 100–260 MB saludable."
        )
    )

    private val lookupMap: Map<String, SchematicTermDef> by lazy {
        buildMap {
            terms.forEach { def ->
                put(def.acronym.uppercase(), def)
                def.aliases.forEach { alias ->
                    put(alias.uppercase(), def)
                }
            }
        }
    }

    /**
     * Expresión regular compilada para detectar siglas tocables dentro de cualquier texto.
     */
    val inlineAcronymRegex: Regex by lazy {
        val tokens = lookupMap.keys
            .filter { it.length >= 2 }
            .sortedByDescending { it.length }
            .map { Regex.escape(it) }
        Regex("""(?<![A-Za-z0-9_])(${tokens.joinToString("|")})(?![A-Za-z0-9_])""")
    }

    fun findByToken(token: String): SchematicTermDef? {
        val normalized = token.trim().uppercase()
        return lookupMap[normalized]
    }

    fun resolveTags(tags: List<String>): List<SchematicTermDef> {
        val seen = linkedSetOf<String>()
        return tags.mapNotNull { tag ->
            val def = findByToken(tag)
            if (def != null && seen.add(def.acronym)) def else null
        }
    }
}
