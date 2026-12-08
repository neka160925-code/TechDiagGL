package com.example.data

import com.example.model.AcademyModule

object OfflineAcademyData {
    val modules: List<AcademyModule> = listOf(
        AcademyModule(
            id = "m0",
            code = "M0",
            title = "Primeros Pasos y Seguridad en Taller",
            subtitle = "Herramientas esenciales, protección antiestática (ESD) y orden seguro de desarme.",
            durationLabel = "15 min · Base Segura",
            sections = listOf(
                "1. Kit de herramientas esenciales en mesa" to
                    "• Multímetro digital confiable (preferible True RMS con Modo Diodo y Continuidad rápida) + puntas finas tipo aguja.\n" +
                    "• Destornilladores de precisión magnetizados (PH00, PH0, Torx T5) y mapa magnético para tornillos.\n" +
                    "• Espátulas plásticas (spudger) para palanca suave y flex; nunca uses destornilladores metálicos cerca de conectores.\n" +
                    "• Alcohol isopropílico (>= 99%) y cepillo antiestático para limpieza sin dejar residuos conductores.",
                "2. Protección Antiestática (ESD) real" to
                    "• El cuerpo humano acumula miles de voltios de electricidad estática imperceptibles al tacto, capaces de dañar RAM, chips BIOS o PCH/CPU al instante.\n" +
                    "• Usa pulsera o tapete antiestático conectado a tierra; antes de tocar una placa madre, descarga tu mano tocando el chasis metálico del banco o una parte metálica conectada.\n" +
                    "• Sujeta memorias RAM, SSD y tarjetas madre siempre por los bordes, evitando tocar contactos dorados o pines de integrados.",
                "3. Orden seguro de desarme paso a paso" to
                    "1. Apaga el equipo por completo (no solo suspensión) y desconecta el cargador y periféricos USB.\n" +
                    "2. Retira la tapa inferior organizando cada tornillo por tamaño/ubicación (un tornillo largo en un poste corto perfora la placa o levanta pistas internas).\n" +
                    "3. ¡REGLA DE ORO!: Desconecta SIEMPRE la batería interna como primer paso antes de tocar ventiladores, RAM, SSD o cable de pantalla eDP.\n" +
                    "4. Mantén presionado el botón Power durante 10 segundos tras quitar la batería para descargar capacitores.\n" +
                    "5. Haz inspección visual con buena luz/lupa antes de conectar el multímetro o encender."
            ),
            keyRules = listOf(
                "Desconecta cargador y batería interna ANTES de tocar cualquier flex, RAM o conector eDP.",
                "Usa mapa o charola magnética para no intercambiar tornillos largos por cortos.",
                "Descarga la estática tocando metal antes de manipular componentes electrónicos sensibles."
            ),
            practiceTopicPrompt = "Módulo M0 (Primeros pasos, herramientas y seguridad ESD): plantea un escenario realista de desarme de laptop donde el técnico debe decidir el orden seguro antes de desconectar pantalla eDP, limpiar polvo o retirar tornillos.",
            technicalWarning = "Jamás desconectes el cable flex de pantalla (eDP) o manipules tornillos sobre la placa mientras la batería interna siga conectada: un chispazo mínimo quema el fusible de backlight o el procesador.",
            measurementPoint = "Inspección inicial sin energía: batería desconectada + botón Power presionado 10s -> 0.00V residuales en riel principal antes de medir o desarmar."
        ),
        AcademyModule(
            id = "m1",
            code = "M1",
            title = "Voltaje, Corriente, Resistencia y Ley de Ohm",
            subtitle = "Fundamentos eléctricos reales aplicados a fuentes de laptop y desktop.",
            durationLabel = "15 min · Base",
            sections = listOf(
                "1. Qué es cada magnitud en mesa" to
                    "• Voltaje (V): Fuerza o presión eléctrica entre dos puntos (ej. 19.0V del cargador respecto a GND).\n" +
                    "• Corriente (I, Amperios/mA): Flujo real de electrones que consume la placa (ej. 15 mA en standby vs 1.8 A encendida).\n" +
                    "• Resistencia (R, Ohmios Ω): Oposición al paso de corriente. En una placa sana, la línea de 19V tiene kΩ/MΩ a tierra; un corto franco tiene < 5 Ω.",
                "2. Ley de Ohm y Potencia en diagnóstico" to
                    "• V = I × R   |   I = V / R   |   R = V / I   |   Potencia P = V × I.\n" +
                    "Ejemplo práctico: Si una línea de 3.3V tiene una resistencia anormal de 10 Ω a tierra, al encender intentará consumir I = 3.3 / 10 = 0.33 A (330 mA) y disipará P = 3.3 × 0.33 = 1.09 W, calentando el componente dañado.",
                "3. Fuente de laboratorio como radar" to
                    "Configura 19.0V y limita corriente (ej. 2.0A para probar o 1.0A al buscar cortos). Si al conectar la fuente el voltaje cae a 1.2V y la corriente se clava en el límite (CC activo), existe un corto en la línea de entrada."
            ),
            keyRules = listOf(
                "Voltaje se mide en paralelo (punta negra a GND, roja al punto).",
                "Un corto circuito derrumba el voltaje y dispara el amperaje.",
                "P = V × I explica por qué un capacitor de 19V en corto se calienta con solo 1V inyectado."
            ),
            practiceTopicPrompt = "Módulo M1 (Voltaje, Corriente, Resistencia y Ley de Ohm): plantea un caso con fuente de laboratorio donde el voltaje cae y la corriente se limita, o un divisor de voltaje en entrada.",
            technicalWarning = "Limita siempre la corriente en tu fuente de laboratorio (1.0A–1.5A) al alimentar placas desconocidas para evitar quemar pistas o capas internas del PCB.",
            measurementPoint = "DC Jack / Resistencia Shunt CLR (PR101/PR301): 19.0V DC en standby; consumo normal en reposo 0.005A–0.025A (5–25 mA)."
        ),
        AcademyModule(
            id = "m2",
            code = "M2",
            title = "Uso Profesional del Multímetro",
            subtitle = "Voltaje DC, Continuidad, Modo Diodo y diferencia crítica: Corto vs Baja Impedancia.",
            durationLabel = "20 min · Esencial",
            sections = listOf(
                "1. Voltaje DC (Con energía)" to
                    "Punta negra fija en GND (carcasa metálica del puerto HDMI/USB). Mide siempre en escala 20V DC o Auto. Verifica secuencia: cargador -> salida 2do MOSFET -> bobinas 3.3V/5V ALW -> botón Power.",
                "2. Continuidad vs Modo Diodo (SIN energía)" to
                    "• Continuidad pita por debajo de ~30-50 Ω. Útil para fusibles, pistas y cables flex.\n" +
                    "• Modo Diodo (polarización inversa: ROJA a GND, NEGRA al pin/bobina) mide la caída de tensión interna en milivoltios (mV o 0.xxx V). Es la prueba reina para detectar chips quemados o líneas abiertas (OL).",
                "3. Corto Real vs Baja Impedancia Normal" to
                    "¡Error clásico de principiante! Una bobina de VCore (CPU) o GPU tiene resistencia natural de 1.5 Ω a 15 Ω (0.004V – 0.025V en diodo) y hará pitar el modo continuidad SIN estar en corto.\n" +
                    "• Línea 19V VIN: debe medir > 0.350 V en diodo (si marca 0.000V = CORTO).\n" +
                    "• Línea 3.3V ALW: > 0.200 V.\n" +
                    "• Línea VCore CPU: 2 Ω – 25 Ω es normal; 0.0 Ω – 0.3 Ω sí es sospecha grave."
            ),
            keyRules = listOf(
                "Modo Diodo y Continuidad SIEMPRE se hacen sin batería ni cargador.",
                "En Modo Diodo en placa madre: punta ROJA a GND y punta NEGRA al componente.",
                "Nunca diagnostiques un corto en VCore solo porque pita el multímetro en continuidad."
            ),
            practiceTopicPrompt = "Módulo M2 (Uso profesional del multímetro): plantea mediciones en modo diodo, ohmios y continuidad en distintas bobinas (19V, 3.3V ALW, VCore) para evaluar si el alumno distingue corto real de baja impedancia.",
            technicalWarning = "Nunca midas Modo Diodo, Continuidad ni Ohmios con el cargador o la batería conectados: dañarás el multímetro y falsearás lecturas.",
            measurementPoint = "Bobina +3.3V_ALW (PL301): > 0.200V en Modo Diodo (punta ROJA a GND). Bobina VCore: 2 Ω–25 Ω es baja impedancia normal, no corto."
        ),
        AcademyModule(
            id = "m3",
            code = "M3",
            title = "Medición de Componentes SMD en Placa",
            subtitle = "Nomenclatura PC, PL, PR, diodos Schottky y prueba de MOSFETs N/P.",
            durationLabel = "25 min · Componentes",
            sections = listOf(
                "1. Código de serigrafía en esquemáticos" to
                    "• PC / C: Condensadores cerámicos (filtros). Nunca deben tener continuidad entre ambos extremos (salvo en líneas de muy baja impedancia como VCore). Si un PC de la línea 19V pita a tierra en ambos lados, retíralo para confirmar.\n" +
                    "• PL / L: Bobinas/Inductores. Deben marcar ~0.0 Ω entre sus dos pines y conectan etapas (ej. salida del PWM a la carga).\n" +
                    "• PR / R: Resistencias y shunts (ej. PR301 = 0.010 Ω sensor de corriente CLR). Se miden en Ω.",
                "2. Diodos y Diodos Schottky" to
                    "En modo diodo fuera de placa: punta roja al Ánodo (+) y negra al Cátodo (banda/raya) marca 0.15V–0.35V (Schottky) o 0.5V–0.7V (Silicio); al invertir puntas marca OL. Si pita en ambos sentidos está en corto.",
                "3. Prueba rápida de MOSFETs (PQ)" to
                    "Los MOSFETs de laptop suelen tener 8 pines (1-3 Source, 4 Gate, 5-8 Drain). Con la placa sin energía:\n" +
                    "• Mide entre Drain (5-8) y Source (1-3): en modo diodo marca ~0.45V-0.60V en un sentido y OL en el otro.\n" +
                    "• Mide Gate (4) contra Source y Drain: nunca debe haber corto (0 Ω) hacia el Gate. Si Drain-Source pita en ambos sentidos, el MOSFET está perforado."
            ),
            keyRules = listOf(
                "Un capacitor SMD fisurado o ennegrecido es la causa #1 de cortos en la línea 19V B+.",
                "Una bobina (PL) permite aislar un circuito: al levantarla o abrir el jumper PJ, sabes de qué lado está el corto.",
                "Si Gate-Source de un MOSFET marca 0 Ω, el IC controlador PWM conectado a ese Gate también suele dañarse."
            ),
            practiceTopicPrompt = "Módulo M3 (Medición de componentes SMD: PC, PL, PR, diodos y MOSFETs): plantea lecturas entre Drain, Source y Gate de un MOSFET o un capacitor PC en paralelo en placa.",
            technicalWarning = "Si un MOSFET tiene corto entre Gate (Pin 4) y Drain/Source, no coloques el repuesto sin revisar antes el IC PWM que maneja ese Gate o lo volverá a perforar.",
            measurementPoint = "MOSFET PQ (8 pines): Drain (Pines 5–8) a Source (Pines 1–3) = ~0.450V–0.600V en diodo en un sentido y OL en el inverso; Gate (Pin 4) a GND > 0.400V."
        ),
        AcademyModule(
            id = "m4",
            code = "M4",
            title = "Líneas de Energía en Laptops y Detección de Cortos",
            subtitle = "Ruta desde 19V VIN y 3.3V/5V ALW hasta EC, VCore e inyección térmica.",
            durationLabel = "30 min · Placa Madre",
            sections = listOf(
                "1. Mapa de rieles principales" to
                    "• 19V VIN / B+: Alimenta todos los conversores Buck (fuentes de poder internas). Pasa por 2 MOSFETs de entrada y la resistencia CLR.\n" +
                    "• +3.3V_ALW y +5V_ALW: Nacen del IC Buck primario. Alimentan al EC (Embedded Controller), chip BIOS y botón Power.\n" +
                    "• EC (KBC/Super I/O): El cerebro de encendido. Verifica cargador (ACIN), batería y botón Power antes de habilitar las fuentes secundarias.",
                "2. Por qué se bloquean los 2 MOSFETs de entrada" to
                    "Si el cargador entrega 19V en el primer MOSFET pero hay 0V después del segundo MOSFET, puede ser: (a) corto en la línea B+ haciendo que el IC de carga corte el gate, o (b) MOSFET de entrada abierto / IC de carga sin señal ACDET (~2.4V-2.8V).",
                "3. Técnica segura de inyección de voltaje" to
                    "¡NUNCA inyectes 19V en una línea de 3.3V o 1.0V (quemarás el CPU)!\n" +
                    "1. Confirma en modo diodo que la línea está en corto (<0.015V).\n" +
                    "2. Ajusta la fuente al voltaje MÁXIMO de esa línea (o 1.0V si no estás seguro) y limita a 1.5A–2.5A.\n" +
                    "3. Aplica alcohol isopropílico o usa cámara térmica: el capacitor o MOSFET culpable evaporará el alcohol al instante."
            ),
            keyRules = listOf(
                "Jamás inyectes más voltaje del nominal de la línea en prueba.",
                "Si hay corto en B+ y un MOSFET de alta de VCore se puso en corto, inyectar 19V en B+ puede llegar directo al CPU.",
                "Siempre revisa primero el pin ACDET y REGN del IC de carga antes de cambiar MOSFETs."
            ),
            practiceTopicPrompt = "Módulo M4 (Líneas de energía en laptops 19V VIN, 3.3V/5V ALW, EC, VCore y detección de cortos): plantea una falla en MOSFETs de entrada, CLR o corto en B+/ALW con lecturas de fuente.",
            technicalWarning = "Prohibido inyectar 19V en rieles secundarios (3.3V, 1.8V, RAM o VCore): destruirás instantáneamente el PCH o el procesador integrado.",
            measurementPoint = "IC de carga BQ247xx: Pin ACDET = 2.4V–2.8V, Pin REGN = 6.0V, salida 2do MOSFET / CLR = 19.0V VIN; bobinas ALW = +3.3V y +5.0V."
        ),
        AcademyModule(
            id = "m5",
            code = "M5",
            title = "Lectura de Esquemáticos y Secuencia ACPI (S5, S3, S0)",
            subtitle = "Cómo leer señales activas en bajo (#), RSMRST#, SLP_S3# y Power Good.",
            durationLabel = "30 min · Avanzado",
            sections = listOf(
                "1. Nomenclatura vital en esquemáticos" to
                    "• El símbolo # o _N o * al final (ej. PWRBTN#, PM_SLP_S3#) significa ACTIVO EN BAJO (0V = activo/disparado; 3.3V = reposo).\n" +
                    "• Sin # (ej. VR_ON, ALL_SYS_PWRGD, EN) significa ACTIVO EN ALTO (3.3V = encendido; 0V = apagado).",
                "2. Estados ACPI paso a paso" to
                    "• G3 (Mechanical Off): Solo pila CMOS (RTC 3.0V) y algo de energía al conectar cargador.\n" +
                    "• S5 (Soft Off / Standby): Ya existen +3.3V_ALW y +5V_ALW. El EC espera que pulses Power.\n" +
                    "• S3 (Suspend to RAM): Al pulsar Power, el EC envía PBTN_OUT# al PCH/SoC y recibe PM_SLP_S4# -> enciende la fuente de memoria RAM (VDDQ 1.2V/1.1V).\n" +
                    "• S0 (Encendido pleno): El PCH libera PM_SLP_S3# -> encienden fuentes de 1.8V/1.05V -> EC o controlador activa VR_ON -> nace VCore -> nace PGOOD -> arranca POST/BIOS.",
                "3. Cómo ubicar dónde se traba una placa que enciende sin video" to
                    "Si tienes 3.3V ALW y RAM (S3), pero falta VCore (S0): mide el pin VR_ON del IC PWM de CPU. Si VR_ON = 3.3V pero no hay VCore, falla el IC PWM o un DrMOS. Si VR_ON = 0V, falta alguna señal previa (ALL_SYS_PWRGD o PM_SLP_S3#)."
            ),
            keyRules = listOf(
                "Señales terminadas en # se activan al caer a 0V (nivel lógico bajo).",
                "Si falta VCore, mide primero si llega la señal habilitadora VR_ON antes de culpar al CPU.",
                "Una sola fuente secundaria sin su señal PGOOD detiene toda la secuencia hacia S0."
            ),
            practiceTopicPrompt = "Módulo M5 (Lectura de esquemáticos y señales S5, S3, S0): plantea una placa estancada entre S5->S3 o S3->S0 con valores de RSMRST#, PM_SLP_S3#, VR_ON y bobinas.",
            technicalWarning = "Mide las señales lógicas (#) con punta fina sin resbalar entre pines contiguos del EC o QFN: un puente accidental con la punta roja puede apagar o dañar la línea.",
            measurementPoint = "Secuencia EC/PCH: PWRBTN# cae 3.3V -> 0V al pulsar; RSMRST# = 3.3V; PM_SLP_S4# / PM_SLP_S3# = 3.3V (S0); VR_ON = 3.3V -> nace VCore (~0.8V–1.2V)."
        ),
        AcademyModule(
            id = "m6",
            code = "M6",
            title = "Soldadura y Rework SMD (Puertos y Conectores)",
            subtitle = "Perfiles térmicos, flux, cinta Kapton y reemplazo de USB-C / HDMI / DC Jack sin dañar pistas.",
            durationLabel = "30 min · Microsoldadura",
            sections = listOf(
                "1. Perfiles de temperatura y flujo de aire" to
                    "• Cautín: 330 °C – 360 °C para soldadura con plomo (Sn63/Pb37); 360 °C – 385 °C para aleación libre de plomo (SAC305).\n" +
                    "• Estación de aire caliente: 360 °C – 400 °C con flujo de aire moderado (35%–45%) para no volar resistencias SMD vecinas.\n" +
                    "• Usa siempre flux de buena calidad (Amtech/Kingbo no-clean) y protege conectores plásticos, flex y chips BGA cercanos con cinta Kapton + cinta de aluminio.",
                "2. Técnica segura para USB-C, HDMI y DC Jack" to
                    "1. Aplica aleación de bajo punto de fusión (Bismuto 138 °C) o estaño 63/37 en los pines de anclaje gruesos para rebajar la soldadura original de fábrica.\n" +
                    "2. Calienta uniformemente con aire en círculos hasta que el estaño brille líquido; NUNCA jales el puerto con pinzas si aún ofrece resistencia (eso arranca los pads).\n" +
                    "3. Limpia los orificios pasantes con malla desoldadora + flux sin raspar la placa, verifica cada pad de datos (D+/D-/TX/RX/CC) al microscopio y suelda el puerto nuevo."
            ),
            keyRules = listOf(
                "Si el conector no sale suavemente, falta calor o aleación en los anclajes: jamás hagas palanca.",
                "La cinta Kapton resiste hasta ~300–400 °C temporalmente, pero combina con lámina metálica cerca de plásticos.",
                "Tras soldar un USB-C, mide SIEMPRE en modo diodo las líneas CC1, CC2, D+, D- y VBUS antes de conectar corriente."
            ),
            practiceTopicPrompt = "Módulo M6 (Soldadura y Rework SMD): plantea un problema al cambiar un puerto USB-C o HDMI (ej. corto en VBUS tras soldar, pad levantado en CC1 o conector plástico derretido) y cómo resolverlo.",
            technicalWarning = "Jamás hagas palanca ni jales un puerto USB-C o HDMI antes de que todo el estaño esté 100% líquido: arrancarás los pads de datos y pistas internas.",
            measurementPoint = "Puerto USB-C post-soldadura (Modo Diodo, ROJA a GND): VBUS > 0.350V; CC1 y CC2 simétricos (~0.450V–0.650V); D+ y D- iguales entre sí (~0.450V–0.700V)."
        ),
        AcademyModule(
            id = "m7",
            code = "M7",
            title = "Programación de BIOS / EC con CH341A",
            subtitle = "Chips SPI de 1.8V vs 3.3V, respaldo .bin confiable y limpieza de región Intel ME.",
            durationLabel = "25 min · Firmware",
            sections = listOf(
                "1. Cuándo reprogramar el chip BIOS" to
                    "Sospecha de BIOS corrupta cuando todas las bobinas esenciales (3.3V/5V ALW, RAM, incluso VCore) están presentes, el equipo consume fijo entre 0.25A–0.45A sin oscilar, o falla tras un corte de luz durante Windows Update / BIOS Update.",
                "2. Regla CRÍTICA: 1.8V vs 3.3V" to
                    "El programador CH341A entrega 3.3V (a veces hasta 5V en pines de datos si no está modificado). Muchos chips modernos (ej. Winbond 25Q64FW / 25Q128JW) trabajan a 1.8V:\n" +
                    "• Si conectas un chip de 1.8V directo a 3.3V puedes quemarlo al instante.\n" +
                    "• Usa SIEMPRE el adaptador reductor de 1.8V y verifica la hoja de datos (datasheet) de la matrícula exacta antes de leer/escribir.",
                "3. Respaldo .bin y Región Intel ME" to
                    "• Desolda el chip de la placa (evita errores de lectura por pinzas flojas o alimentación parásita al PCH).\n" +
                    "• Lee el chip original DOS veces y compara que ambos archivos .bin sean idénticos byte a byte.\n" +
                    "• Si tras flashear un dump descargado la laptop tarda 20–30 segundos en dar video o se apaga exactamente a los 30 minutos, debes limpiar la región Intel ME (Clean ME) usando Intel FIT / ME Analyzer."
            ),
            keyRules = listOf(
                "NUNCA borres ni escribas un chip BIOS sin guardar primero una copia original verificada.",
                "Confirma en el datasheet si el sufijo indica 1.8V (FW/JW/U) o 3.3V (FV/JV/Q).",
                "Apagado exacto a los 30 minutos o demora de 20s en video = región Intel ME sucia o incompatible."
            ),
            practiceTopicPrompt = "Módulo M7 (Programación BIOS/EC con CH341A): plantea un caso con chip 25Q64FW (1.8V) o un equipo que tarda 25 segundos en dar video / se apaga a los 30 min tras flashear BIOS.",
            technicalWarning = "No conectes chips SPI de 1.8V (ej. 25Q64FW / 25Q128JW) directamente al CH341A de 3.3V sin adaptador reductor de 1.8V o quemarás la memoria flash.",
            measurementPoint = "Pin 8 (VCC) del chip BIOS en placa: 3.3V o 1.8V según matrícula; Pin 1 (CS#) y Pin 6 (CLK) muestran actividad SPI breve al presionar Power."
        ),
        AcademyModule(
            id = "m8",
            code = "M8",
            title = "Equipos Mojados y Sulfatación",
            subtitle = "Protocolo de rescate, limpieza química, rastreo de corrosión y reconstrucción de pistas.",
            durationLabel = "25 min · Rescate",
            sections = listOf(
                "1. Primeros auxilios en placa húmeda" to
                    "¡Prohibido encender o conectar el cargador para 'ver si prende'! La electrólisis con 19V destruye pistas y pines de cobre en segundos.\n" +
                    "1. Desarma el equipo completo, retira batería principal, pila CMOS, RAM y SSD.\n" +
                    "2. Toma fotos de alta resolución de todas las zonas con sulfatación verde/blanca antes de limpiar (para saber qué componentes estaban afectados).",
                "2. Limpieza y rastreo bajo microscopio" to
                    "• Limpia con alcohol isopropílico >=99% y cepillo antiestático suave (o tina ultrasónica con líquido dieléctrico).\n" +
                    "• Seca completamente con aire tibio (100 °C) antes de medir.\n" +
                    "• Revisa pines de condensadores y resistencias de pull-up cerca de donde cayó líquido: si un extremo está gris/oscuro y sin brillo, resolda con flux o reemplaza el componente (un capacitor sulfatado suele tener fugas ocultas).",
                "3. Reconstrucción de pistas y vías" to
                    "Raspa suavemente la máscara antisoldante hasta ver cobre brillante, estaña la pista sana, tiende un puente con alambre esmaltado (0.05–0.1 mm), sella con máscara UV curada con luz ultravioleta y verifica continuidad de punta a punta."
            ),
            keyRules = listOf(
                "Nunca energices una placa con humedad o sulfatación visible.",
                "Fotografía las áreas corroídas ANTES de cepillar para no perder la pista de la falla.",
                "Mide en modo diodo todas las bobinas después de secar y antes de conectar la fuente de laboratorio."
            ),
            practiceTopicPrompt = "Módulo M8 (Equipos mojados y sulfatación): plantea una laptop con derrame de líquido cerca del IC de carga o conector de teclado, con pad corroído y fuga de corriente en standby.",
            technicalWarning = "No conectes cargador ni batería a un equipo mojado antes de limpiar y secar al 100%: la electrólisis con 19V destruye pistas y vías en segundos.",
            measurementPoint = "Capacitores SMD alrededor de zonas sulfatadas: verifica ambos extremos a GND en Modo Diodo y consumo en standby <= 0.025A tras secado."
        ),
        AcademyModule(
            id = "m9",
            code = "M9",
            title = "Diagnóstico de Pantalla y Circuito Backlight",
            subtitle = "Prueba de linterna, pines eDP (BL_PWR, LCD_VDD, BL_ON, PWM) y fusibles de backlight.",
            durationLabel = "25 min · Video y Panel",
            sections = listOf(
                "1. Prueba de linterna (Video sin luz vs Sin video)" to
                    "Ilumina la pantalla LCD de lado con la linterna del teléfono mientras el equipo está encendido. Si logras ver tenue el logo o escritorio de Windows, la GPU, CPU, RAM y datos eDP funcionan: la falla está exclusivamente en el circuito de iluminación (Backlight).",
                "2. Pines esenciales del conector eDP (SIEMPRE sin batería al desconectar)" to
                    "¡Regla de oro: desconecta la batería ANTES de tocar el cable flex eDP! Un falso contacto con 19V presentes quema el fusible de backlight o el SoC/CPU.\n" +
                    "• BL_PWR / LED_VDD: 19V (o VBAT ~12V) protegidos por un fusible SMD (F1/F2) cerca del conector.\n" +
                    "• LCD_VDD: 3.3V para alimentar la electrónica T-Con del panel.\n" +
                    "• BL_ON / BKLT_EN: 3.3V de habilitación enviados por el EC/PCH.\n" +
                    "• PWM / BKLT_PWM: señal de control de brillo (~3.3V promedio).",
                "3. Cómo reparar Backlight apagado" to
                    "1. Mide continuidad en el fusible SMD de 19V junto al conector eDP.\n" +
                    "2. Si el fusible está abierto, mide en modo diodo el lado del conector hacia GND para asegurar que el cable flex o pantalla no estén en corto antes de cambiar el fusible.\n" +
                    "3. Si hay 19V pero falta BL_ON (0V), revisa el sensor Hall de tapa cerrada (imán del bisel/palmrest)."
            ),
            keyRules = listOf(
                "Desconecta SIEMPRE la batería antes de conectar o desconectar el flex eDP.",
                "Imagen tenue con linterna = falla de Backlight (fusible 19V, BL_ON, PWM o tiras LED del panel).",
                "Un sensor Hall de tapa cerrada en corto deja BL_ON en 0V aunque haya video."
            ),
            practiceTopicPrompt = "Módulo M9 (Diagnóstico de pantalla y circuito Backlight): plantea una laptop que da imagen por HDMI y se ve tenue con linterna en la pantalla, entregando voltajes medidos en el conector eDP (BL_PWR, LCD_VDD, BL_ON, PWM).",
            technicalWarning = "Desconecta SIEMPRE cargador y batería interna antes de manipular el cable flex eDP: un roce con 19V presentes quema el fusible de backlight o el SoC.",
            measurementPoint = "Conector eDP (con pantalla conectada y encendida): BL_PWR = 19V (o VBAT ~12V), LCD_VDD = 3.3V, BL_ON = 3.3V, BKLT_PWM = ~2.0V–3.3V."
        ),
        AcademyModule(
            id = "m10",
            code = "M10",
            title = "Recuperación de Datos y Arranque UEFI/GPT",
            subtitle = "Respaldo seguro en discos degradados, reparación EFI con bcdboot y BitLocker.",
            durationLabel = "25 min · Almacenamiento",
            sections = listOf(
                "1. Respaldo seguro en discos con fallas" to
                    "Si CrystalDiskInfo marca estado 'Riesgo' o 'Malo' (atributos 05 Reasignados, C5 Pendientes, C6 No Corregibles) o un HDD hace ruidos mecánicos:\n" +
                    "• NO ejecutes chkdsk /f /r ni formateos encima (estresan el cabezal/controlador y destruyen datos).\n" +
                    "• Extrae primero los archivos críticos del cliente o realiza una clonación sector a sector (ddrescue) hacia un disco sano.",
                "2. Reparación de arranque UEFI / GPT sin perder archivos" to
                    "Cuando la unidad está sana pero el arranque EFI está dañado (bucle o error 0xc000000f):\n" +
                    "1. Inicia desde USB de Windows -> Shift+F10 -> diskpart.\n" +
                    "2. list disk -> select disk 0 -> list vol (ubica el volumen FAT32 de ~100MB llamado EFI/Sistema).\n" +
                    "3. select vol X -> assign letter=S -> exit.\n" +
                    "4. Ejecuta: bcdboot C:\\Windows /s S: /f UEFI.",
                "3. Precaución crítica con BitLocker" to
                    "Muchos equipos modernos traen cifrado BitLocker/Device Encryption activo ligado al TPM.\n" +
                    "Antes de actualizar BIOS, cambiar placa madre o desactivar Secure Boot/TPM, solicita o verifica la clave de recuperación de 48 dígitos del cliente (manage-bde -protectors -get C:)."
            ),
            keyRules = listOf(
                "En discos degradados: respalda primero, diagnostica o repara lógica después.",
                "La partición EFI en GPT siempre es FAT32 (~100-260 MB) y se repara con bcdboot.",
                "Verifica si BitLocker está activo antes de flashear BIOS o resetear TPM."
            ),
            practiceTopicPrompt = "Módulo M10 (Recuperación de datos y arranque UEFI/GPT): plantea un equipo que no arranca Windows con disco GPT, posibles sectores C5 o partición EFI dañada y BitLocker activo.",
            technicalWarning = "No ejecutes chkdsk /f /r ni formateos en discos con sectores reasignados (05/C5/C6) o chasquidos mecánicos; tampoco actualices BIOS sin verificar clave BitLocker.",
            measurementPoint = "Consola WinRE: list vol (partición EFI = FAT32 ~100–260 MB) + bcdboot C:\\Windows /s S: /f UEFI + manage-bde -protectors -get C:."
        )
    )
}
