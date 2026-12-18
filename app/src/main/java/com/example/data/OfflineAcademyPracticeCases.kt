package com.example.data

import com.example.model.PracticeEvaluationResult
import com.example.model.SavedPracticeCase

/**
 * Banco local de casos prácticos reales por módulo (3 casos por módulo, M0–M10 + respaldo genérico).
 * Se usa automáticamente en "Modo rápido local" cuando Gemini excede 8s o devuelve error 429.
 */
object OfflineAcademyPracticeCases {

    private val casesByModule: Map<String, List<SavedPracticeCase>> = mapOf(
        "m0" to listOf(
            SavedPracticeCase(
                moduleId = "m0",
                equipmentAndSymptom = "Laptop Lenovo IdeaPad 3 llega para cambio de pantalla con la batería interna aún conectada.",
                measurements = listOf(
                    "Batería interna: 11.4V presentes en placa",
                    "Pin BL_PWR del conector eDP: 11.4V en standby",
                    "Cargador: desconectado, pero botón Power no descargado"
                ),
                question = "¿Qué debes hacer ANTES de desconectar el cable flex eDP y qué riesgo evitas?",
                referenceSolution = "Desconecta primero la batería interna y mantén pulsado Power 10 segundos para descargar capacitores. Sin eso, un chispazo al mover el flex quema el fusible de backlight o el SoC/CPU.",
                expectedKeywords = listOf("bateria", "descarg", "power", "fusible", "backlight", "corto", "chispazo"),
                isLocalFastMode = true
            ),
            SavedPracticeCase(
                moduleId = "m0",
                equipmentAndSymptom = "Al rearmar una HP Pavilion 15, el técnico coloca un tornillo largo de la bisagra en un poste corto bajo el palmrest.",
                measurements = listOf(
                    "Tapa inferior: bulto leve en el plástico junto al touchpad",
                    "Consumo tras armar: salta a 1.8A fijo y se apaga",
                    "Inspección visual: marca circular hundida sobre pistas del PCB"
                ),
                question = "¿Qué daño ocurrió por no clasificar tornillos y cómo prevenirlo en mesa?",
                referenceSolution = "El tornillo largo perforó capas internas del PCB generando un cortocircuito en pistas internas. Siempre usa mapa magnético de tornillos para respetar largo y ubicación exacta.",
                expectedKeywords = listOf("tornillo", "perfor", "pista", "corto", "mapa", "magnet", "largo"),
                isLocalFastMode = true
            ),
            SavedPracticeCase(
                moduleId = "m0",
                equipmentAndSymptom = "Cambio de módulo RAM DDR4 en PC gamer sobre alfombra sin pulsera antiestática; tras instalarla el equipo ya no da video.",
                measurements = listOf(
                    "LED DRAM en placa madre: encendido fijo",
                    "Contactos dorados de la RAM: tocados directamente con los dedos",
                    "Voltaje VDDQ en slot: 1.20V presente y estable"
                ),
                question = "¿Cuál es la causa más probable de daño instantáneo y qué protocolo ESD faltó?",
                referenceSolution = "Descarga electrostática (ESD) o grasa en contactos. Siempre descarga estática tocando chasis metálico/tapete ESD, sujeta la RAM solo por los bordes y limpia contactos con alcohol isopropílico >=99%.",
                expectedKeywords = listOf("esd", "estatica", "borde", "pulsera", "alcohol", "chasis", "contacto"),
                isLocalFastMode = true
            )
        ),
        "m1" to listOf(
            SavedPracticeCase(
                moduleId = "m1",
                equipmentAndSymptom = "Placa Dell Inspiron conectada a fuente de laboratorio ajustada a 19.0V y límite de 1.5A; no enciende.",
                measurements = listOf(
                    "Voltaje en pantalla de fuente al conectar: cae de 19.0V a 0.9V",
                    "Corriente en fuente: clavada en 1.50A con indicador CC encendido",
                    "Resistencia línea VIN (B+) a GND sin energía: 0.6 Ω"
                ),
                question = "¿Qué indica la caída de voltaje con CC activo y qué potencia está disipando la falla?",
                referenceSolution = "Hay un cortocircuito franco en la línea principal de 19V (B+). Por P = V × I, disipa ~1.35W (0.9V × 1.5A), suficiente para calentar el capacitor o MOSFET en corto y ubicarlo con alcohol isopropílico.",
                expectedKeywords = listOf("corto", "19v", "b+", "vin", "calienta", "potencia", "capacitor", "mosfet"),
                isLocalFastMode = true
            ),
            SavedPracticeCase(
                moduleId = "m1",
                equipmentAndSymptom = "Laptop Asus X515 no carga ni enciende; el cargador entrega 19.2V en vacío pero la fuente marca 0.000A.",
                measurements = listOf(
                    "DC Jack pin central: 19.2V DC",
                    "Resistencia shunt CLR (PR101): 0.00V en ambos lados",
                    "Divisor resistivo ACDET (PR105/PR106): 0.00V (esperado 2.6V)"
                ),
                question = "¿Qué componente del divisor o entrada está bloqueando el paso y qué ley explica ACDET?",
                referenceSolution = "La Ley de Ohm en un divisor de voltaje genera ~2.6V en ACDET para habilitar el IC de carga. Si PR105 (resistencia superior a 19V) está abierta o el primer MOSFET está abierto, no pasa energía al CLR.",
                expectedKeywords = listOf("divisor", "acdet", "abierta", "resistencia", "mosfet", "entrada", "clr"),
                isLocalFastMode = true
            ),
            SavedPracticeCase(
                moduleId = "m1",
                equipmentAndSymptom = "Línea secundaria +3.3V_ALW en laptop HP se calienta al conectar el cargador sin pulsar encendido.",
                measurements = listOf(
                    "Resistencia de bobina +3.3V_ALW a GND: 11 Ω",
                    "Voltaje medido en la bobina con cargador: 3.30V",
                    "Consumo extra calculado (I = V / R): 0.30A (300 mA)"
                ),
                question = "¿Es normal ese consumo en standby y cuánta potencia (P = V × I) disipa la fuga?",
                referenceSolution = "No es normal (standby sano es 5–25 mA). Con 300 mA en 3.3V la fuga disipa ~1.0W (3.3V × 0.3A), indicando un capacitor con fuga, EC o regulador LDO parcialmente en corto.",
                expectedKeywords = listOf("fuga", "standby", "1w", "0.99", "ec", "capacitor", "corto", "normal"),
                isLocalFastMode = true
            )
        ),
        "m2" to listOf(
            SavedPracticeCase(
                moduleId = "m2",
                equipmentAndSymptom = "Técnico mide bobina de VCore en laptop Intel i5 con el multímetro en continuidad y pita; cree que el CPU está en corto.",
                measurements = listOf(
                    "Bobina PL701 (VCore) en Ohmios: 6.8 Ω a GND",
                    "Bobina PL701 en Modo Diodo (ROJA a GND): 0.011V",
                    "Bobina PL301 (+3.3V_ALW) en Modo Diodo: 0.310V"
                ),
                question = "¿Existe realmente un cortocircuito en VCore o es un error de interpretación?",
                referenceSolution = "No hay corto en VCore: 6.8 Ω es baja impedancia completamente normal en líneas de CPU/GPU y hace pitar el modo continuidad (<30–50 Ω). Un corto real en VCore suele ser < 0.5 Ω.",
                expectedKeywords = listOf("baja impedancia", "normal", "no hay corto", "cpu", "vcore", "pita", "continuidad"),
                isLocalFastMode = true
            ),
            SavedPracticeCase(
                moduleId = "m2",
                equipmentAndSymptom = "Placa madre Acer Aspire sin encender; se mide en Modo Diodo sin batería ni cargador con punta ROJA a GND.",
                measurements = listOf(
                    "Resistencia CLR (19V VIN): 0.440V",
                    "Bobina +5V_ALW (PL402): 0.380V",
                    "Bobina +3.3V_ALW (PL401): 0.002V (0.8 Ω a GND)"
                ),
                question = "¿Qué riel presenta un corto real y qué paso seguro harías para aislar de qué lado está?",
                referenceSolution = "La línea +3.3V_ALW está en corto franco (0.002V / 0.8 Ω; normal > 0.200V). Levanta un extremo de PL401 o abre el jumper PJ401 para ver si el corto está del lado del IC Buck o de la carga (EC/capacitores).",
                expectedKeywords = listOf("3.3v", "alw", "corto", "pl401", "bobina", "jumper", "aislar", "levantar"),
                isLocalFastMode = true
            ),
            SavedPracticeCase(
                moduleId = "m2",
                equipmentAndSymptom = "Conector USB-A en laptop Dell dejó de detectar memorias pero sí entrega 5V de carga.",
                measurements = listOf(
                    "Pin VBUS (+5V) en Voltaje DC: 5.04V",
                    "Pin D+ en Modo Diodo (ROJA a GND): 0.540V",
                    "Pin D- en Modo Diodo (ROJA a GND): OL (circuito abierto)"
                ),
                question = "¿Qué significa la lectura OL en D- y qué componente en serie revisarías primero?",
                referenceSolution = "OL indica línea abierta/interrumpida entre el puerto USB y el PCH/SoC. Revisa una pista cortada, pin desoldado en el conector USB o una bobina choke/resistencia ESD de datos abierta en la línea D-.",
                expectedKeywords = listOf("abiert", "ol", "d-", "pista", "bobina", "choke", "conector", "desold"),
                isLocalFastMode = true
            )
        ),
        "m3" to listOf(
            SavedPracticeCase(
                moduleId = "m3",
                equipmentAndSymptom = "Placa Lenovo con corto en 19V B+; al inspeccionar se sospecha del MOSFET de alta PQ501 (8 pines) de la fuente de RAM.",
                measurements = listOf(
                    "PQ501 Drain (pines 5-8) a Source (pines 1-3) en diodo: 0.001V en ambos sentidos",
                    "PQ501 Gate (pin 4) a Source: 0.003V (1.1 Ω)",
                    "Bobina de salida RAM (PL501) a GND: 0.004V"
                ),
                question = "¿Qué daño tiene PQ501 y por qué NO debes soldar solo el MOSFET nuevo y encender?",
                referenceSolution = "PQ501 está perforado en Drain-Source y también en Gate-Source. Como el Gate está en corto, el IC controlador PWM conectado al pin 4 casi seguro se dañó y quemará el MOSFET nuevo (o enviará 19V a la RAM). Cambia MOSFET y revisa/cambia el IC PWM.",
                expectedKeywords = listOf("mosfet", "perforado", "corto", "gate", "pwm", "ic", "controlador", "ram"),
                isLocalFastMode = true
            ),
            SavedPracticeCase(
                moduleId = "m3",
                equipmentAndSymptom = "Al medir un banco de 4 capacitores cerámicos (PC101–PC104) junto al IC de carga en línea 19V, todos pitan a GND en ambos lados.",
                measurements = listOf(
                    "PC101, PC102, PC103 y PC104: 0.002V en ambos terminales",
                    "Inspección visual: PC103 presenta microfisura oscura en un extremo",
                    "Al retirar PC103: la línea B+ sube a 0.455V en Modo Diodo"
                ),
                question = "¿Por qué pitaban los 4 capacitores si solo uno estaba malo y cómo confirmar la reparación?",
                referenceSolution = "Los 4 capacitores están en paralelo sobre la misma línea 19V B+, por eso uno en corto hace pitar a todos. Al retirar PC103 y ver subir el valor a 0.455V se confirma el culpable; reemplázalo por uno de igual voltaje/capacitancia.",
                expectedKeywords = listOf("paralelo", "pc103", "uno", "capacitor", "reemplaz", "0.455", "fisura"),
                isLocalFastMode = true
            ),
            SavedPracticeCase(
                moduleId = "m3",
                equipmentAndSymptom = "Laptop no detecta corriente de carga correcta y entra en modo protección al conectar batería.",
                measurements = listOf(
                    "Resistencia shunt PR301 (serigrafía R010): mide 4.2 Ω en lugar de 0.010 Ω",
                    "Voltaje lado cargador de PR301: 19.0V",
                    "Voltaje lado sistema de PR301 bajo carga: cae a 13.5V"
                ),
                question = "¿Qué falla tiene PR301 y qué pasa si la reemplazas por un puente de cable en vez de R010?",
                referenceSolution = "PR301 (shunt de 10 mΩ) está alterada/abierta parcialmente y provoca caída de tensión. No debes puentearla con cable: el IC de carga usa esa resistencia exacta (pines ACP/ACN) para sensar amperaje y proteger la placa.",
                expectedKeywords = listOf("shunt", "pr301", "r010", "0.010", "sensar", "corriente", "no puentear", "ic"),
                isLocalFastMode = true
            )
        ),
        "m4" to listOf(
            SavedPracticeCase(
                moduleId = "m4",
                equipmentAndSymptom = "Laptop HP ProBook totalmente muerta (0.000A en fuente); tiene 19V en el primer MOSFET pero 0V en el CLR.",
                measurements = listOf(
                    "Drain 1er MOSFET entrada (PQ101): 19.0V",
                    "Pin ACDET del IC BQ24780S: 2.62V | Pin REGN: 6.02V",
                    "Resistencia CLR (B+) a GND en Modo Diodo: 0.001V (0.4 Ω)"
                ),
                question = "¿Por qué el IC de carga no abre los MOSFETs de entrada y cuál es el paso seguro para hallar el corto?",
                referenceSolution = "El IC de carga está sano (ACDET y REGN correctos) pero bloquea los MOSFETs para proteger la placa porque hay un corto franco en B+ (0.001V). Verifica que ningún MOSFET de alta de VCore esté en corto antes de inyectar 1V–2V (máx 2A) en CLR y buscar calor.",
                expectedKeywords = listOf("corto", "b+", "clr", "mosfet", "proteg", "inyectar", "1v", "vcore"),
                isLocalFastMode = true
            ),
            SavedPracticeCase(
                moduleId = "m4",
                equipmentAndSymptom = "Laptop Lenovo ThinkPad con 19V en B+, pero consumo en standby de 0.140A y el IC Buck 3.3V/5V quema al tacto.",
                measurements = listOf(
                    "Línea 19V B+: 19.0V estable",
                    "Pin LDO3 (+3.3V_LDO) en Modo Diodo: 0.008V a GND",
                    "Bobina +3.3V_ALW principal: 0.340V (sin corto)"
                ),
                question = "¿Qué alimenta +3.3V_LDO y qué componente debes revisar antes de asumir que el IC Buck está malo?",
                referenceSolution = "El regulador LDO3 alimenta al EC (KBC) y capacitores pequeños de standby. Un corto en el EC o en un capacitor de LDO3 hace recalentar al IC Buck aunque este esté bueno; inyecta máximo 1V–3.0V en LDO3 o revisa si el EC calienta.",
                expectedKeywords = listOf("ldo", "ec", "kbc", "corto", "capacitor", "calienta", "3.3v", "inyectar"),
                isLocalFastMode = true
            ),
            SavedPracticeCase(
                moduleId = "m4",
                equipmentAndSymptom = "Laptop Asus no enciende; hay 19V en CLR y 3.3V/5V ALW presentes, pero al pulsar Power el consumo sigue fijo en 0.012A.",
                measurements = listOf(
                    "Bobinas +3.3V_ALW y +5V_ALW: 3.31V y 5.02V",
                    "Pin del botón Power (NBSWON1#): 3.30V en reposo y sigue en 3.30V al pulsar",
                    "Al hacer puente momentáneo en el pad NBSWON1# a GND: la placa enciende"
                ),
                question = "¿Dónde está exactamente la falla y qué etapa quedó completamente descartada?",
                referenceSolution = "Las etapas de entrada 19V, Buck 3.3V/5V ALW y el EC están sanos. La falla es física en el interruptor del botón Power o el cable flex del teclado/botón que no lleva NBSWON1# a 0V al presionarlo.",
                expectedKeywords = listOf("boton", "power", "flex", "teclado", "interruptor", "0v", "nbswon"),
                isLocalFastMode = true
            )
        ),
        "m5" to listOf(
            SavedPracticeCase(
                moduleId = "m5",
                equipmentAndSymptom = "Placa Dell enciende LED blanco y consume 0.320A fijos sin imagen; todas las bobinas menos VCore tienen voltaje.",
                measurements = listOf(
                    "Bobinas +3.3V_ALW, +5V_ALW y +1.2V_RAM (S3): presentes",
                    "Señales PM_SLP_S4# = 3.3V y PM_SLP_S3# = 3.3V",
                    "Pin VR_ON en IC PWM de CPU: 3.3V | Bobina VCore: 0.00V"
                ),
                question = "¿En qué estado ACPI está la placa y qué componente falla si VR_ON sí está en 3.3V?",
                referenceSolution = "La secuencia llegó a S0 (PM_SLP_S3# y VR_ON activos en 3.3V). Si VR_ON llega pero no nace VCore, falla el IC controlador PWM de VCore, su alimentación VCC/TON, o un DrMOS en protección.",
                expectedKeywords = listOf("s0", "pwm", "vcore", "drmos", "vr_on", "controlador", "vcc"),
                isLocalFastMode = true
            ),
            SavedPracticeCase(
                moduleId = "m5",
                equipmentAndSymptom = "Laptop Acer con 3.3V y 5V ALW presentes; al pulsar Power el botón cae a 0V pero no sube ninguna fuente secundaria.",
                measurements = listOf(
                    "PWRBTN# cae de 3.3V a 0.0V al presionar",
                    "RSMRST# en EC hacia PCH: 0.00V (no sube nunca)",
                    "Pila CMOS / línea +3V_RTC: 0.25V (descargada / resistencia RTC abierta)"
                ),
                question = "¿Por qué el PCH ignora el botón de encendido y qué señal bloquea el paso de S5 a S3?",
                referenceSolution = "El PCH necesita la sección RTC sana (~3.0V) y la señal RSMRST# en 3.3V para salir de reset en S5. Sin RSMRST# en alto ni voltaje RTC válido, el PCH nunca libera PM_SLP_S4#/S3#.",
                expectedKeywords = listOf("rsmrst", "rtc", "cmos", "pch", "s5", "reset", "3v"),
                isLocalFastMode = true
            ),
            SavedPracticeCase(
                moduleId = "m5",
                equipmentAndSymptom = "Placa enciende ventilador por 2 segundos (0.45A) y se apaga en bucle constante.",
                measurements = listOf(
                    "PM_SLP_S3# sube a 3.3V durante 2 segundos y cae a 0V",
                    "Fuente +1.05V_PCH: marca 0.00V durante el intento (modo diodo: 0.140V)",
                    "ALL_SYS_PWRGD: permanece en 0.00V"
                ),
                question = "¿Por qué se apaga a los 2 segundos y qué fuente secundaria debes reparar primero?",
                referenceSolution = "Falta el riel +1.05V_PCH, lo que impide que su PGOOD suba y mantiene ALL_SYS_PWRGD en 0V; el EC detecta falla de Power Good y apaga la placa por protección. Revisa el EN, VCC y Buck de +1.05V_PCH.",
                expectedKeywords = listOf("1.05v", "pgood", "all_sys_pwrgd", "power good", "buck", "ec", "proteccion"),
                isLocalFastMode = true
            )
        ),
        "m6" to listOf(
            SavedPracticeCase(
                moduleId = "m6",
                equipmentAndSymptom = "Tras reemplazar un puerto USB-C de carga en laptop Lenovo, la fuente entra en protección antes de encender.",
                measurements = listOf(
                    "Pin VBUS en Modo Diodo (ROJA a GND): 0.002V (corto)",
                    "Pines CC1 y CC2 en Modo Diodo: 0.520V y 0.525V",
                    "Inspección al microscopio: puente diminuto de estaño entre pin VBUS y pin GND contiguo"
                ),
                question = "¿Qué error de soldadura ocurrió y cómo corregirlo sin volver a dañar pads?",
                referenceSolution = "Se formó un puente de soldadura entre VBUS y GND en la fila trasera/frontal del USB-C. Aplica flux abundante y pasa punta fina limpia o malla desoldadora con cautín a 350 °C hasta que VBUS mida > 0.350V en diodo.",
                expectedKeywords = listOf("puente", "vbus", "gnd", "flux", "malla", "corto", "diodo"),
                isLocalFastMode = true
            ),
            SavedPracticeCase(
                moduleId = "m6",
                equipmentAndSymptom = "Después de cambiar puerto USB-C en MacBook/Ultrabook, el cargador entrega solo 5V 0.05A y nunca negocia 20V.",
                measurements = listOf(
                    "VBUS: 5.0V estable (diodo 0.480V)",
                    "CC1 en Modo Diodo: 0.560V",
                    "CC2 en Modo Diodo: OL (pad levantado sin conexión)"
                ),
                question = "¿Por qué el cargador se queda en 5V y qué reparación SMD requiere la línea CC2?",
                referenceSolution = "Sin comunicación en CC1/CC2 (USB Power Delivery), el controlador USB-C no negocia 20V y el cargador se queda en 5V. Raspa la pista de CC2, reconstruye el pad con hilo esmaltado 0.05–0.1 mm y sella con máscara UV.",
                expectedKeywords = listOf("cc2", "pad", "pista", "puente", "hilo", "negocia", "pd", "20v"),
                isLocalFastMode = true
            ),
            SavedPracticeCase(
                moduleId = "m6",
                equipmentAndSymptom = "Al retirar un conector HDMI de consola/laptop con aire a 380 °C, los pines traseros ya funden pero los 4 postes de anclaje no sueltan.",
                measurements = listOf(
                    "Temperatura estación: 380 °C, flujo 40%",
                    "Anclajes metálicos: estaño libre de plomo aún sólido",
                    "Conector plástico vecino: a 4 mm del HDMI"
                ),
                question = "¿Qué técnica segura debes aplicar para sacar el HDMI sin arrancar pistas ni derretir el plástico?",
                referenceSolution = "Protege el conector plástico con cinta Kapton + aluminio, mezcla estaño de bajo punto de fusión (Bismuto 138 °C o 63/37) en los 4 anclajes con flux y calienta en círculos hasta que salga sin hacer palanca.",
                expectedKeywords = listOf("bismuto", "138", "63/37", "kapton", "aluminio", "palanca", "flux", "anclaje"),
                isLocalFastMode = true
            )
        ),
        "m7" to listOf(
            SavedPracticeCase(
                moduleId = "m7",
                equipmentAndSymptom = "Laptop Lenovo enciende con 0.35A fijos sin video; chip BIOS es Winbond 25Q128JW y el técnico tiene un CH341A negro estándar.",
                measurements = listOf(
                    "Pin 8 (VCC) del chip BIOS en placa encendida: 1.80V",
                    "Salida VCC del programador CH341A sin adaptador: 3.32V",
                    "Sufijo de matrícula: JW (familia 1.8V)"
                ),
                question = "¿Qué pasaría si conectas directo el 25Q128JW al CH341A y cuál es el procedimiento correcto?",
                referenceSolution = "Quemarías el chip SPI de 1.8V al inyectarle 3.3V. Desolda el chip, usa el adaptador reductor de 1.8V en el CH341A, haz DOS lecturas de respaldo .bin verificadas antes de borrar o programar.",
                expectedKeywords = listOf("1.8v", "adaptador", "quema", "respaldo", "bin", "desold", "3.3v"),
                isLocalFastMode = true
            ),
            SavedPracticeCase(
                moduleId = "m7",
                equipmentAndSymptom = "Tras flashear un archivo .bin descargado de internet en una HP EliteBook, la laptop ahora da video pero tarda 28 segundos y se apaga exacto a los 30 minutos.",
                measurements = listOf(
                    "Voltajes placa: todos estables (VCore, RAM, 3.3V/5V)",
                    "Tiempo en mostrar logo HP: 28 segundos",
                    "Apagado automático: exacto a los 30:00 minutos incluso en BIOS"
                ),
                question = "¿Cuál es la causa exacta de este síntoma de 30 minutos y cómo se corrige en el .bin?",
                referenceSolution = "Región Intel ME sucia/inicializada de otra placa. Debes limpiar la región Intel ME (Clean ME) del dump usando Intel FIT / ME Analyzer con el binario ME virgen correspondiente a esa versión y volver a programar.",
                expectedKeywords = listOf("intel me", "clean me", "limpiar", "region", "fit", "sucia", "30"),
                isLocalFastMode = true
            ),
            SavedPracticeCase(
                moduleId = "m7",
                equipmentAndSymptom = "Al intentar leer el BIOS con pinza SOIC-8 puesta sobre la placa, el software devuelve puros FF FF FF o ID 0xFFFFFF.",
                measurements = listOf(
                    "Pinza SOIC-8 conectada en placa con batería quitada",
                    "Pin 8 VCC al conectar pinza: cae a 1.9V porque alimenta partes del PCH",
                    "Lectura verificada: distinta en cada intento"
                ),
                question = "¿Por qué falla la lectura con pinza en circuito y cuál es la solución confiable de taller?",
                referenceSolution = "La pinza hace falso contacto o alimenta de forma parásita al PCH/EC tumbando el voltaje SPI. Desolda el chip BIOS de la placa y léelo fuera en el zócalo del programador comparando 2 lecturas idénticas.",
                expectedKeywords = listOf("desold", "pinza", "fuera", "zocalo", "parasit", "pch", "lectura"),
                isLocalFastMode = true
            )
        ),
        "m8" to listOf(
            SavedPracticeCase(
                moduleId = "m8",
                equipmentAndSymptom = "Cliente trae laptop donde cayó café hace 2 horas; pide 'probar con el cargador a ver si todavía prende'.",
                measurements = listOf(
                    "Inspección interna: humedad y restos pegajosos cerca del IC de carga",
                    "Batería interna: todavía conectada con 11.8V",
                    "Capacitores vecinos al conector de teclado: terminales verdosos"
                ),
                question = "¿Cuál es el protocolo inmediato de rescate antes de aplicar cualquier voltaje?",
                referenceSolution = "NUNCA conectar cargador ni encender (la electrólisis destruye pistas). Desconecta batería y pila CMOS, toma fotos de las zonas sulfatadas, limpia con alcohol isopropílico >=99%, seca bien a ~100 °C y mide bobinas en diodo antes de alimentar.",
                expectedKeywords = listOf("no encender", "bateria", "foto", "alcohol", "secar", "electrolisis", "diodo"),
                isLocalFastMode = true
            ),
            SavedPracticeCase(
                moduleId = "m8",
                equipmentAndSymptom = "Tras limpiar y secar una placa mojada, el consumo en standby queda en 0.085A (normal 0.015A) y no enciende.",
                measurements = listOf(
                    "Zona previamente sulfatada: capacitor PC412 con terminal gris opaco",
                    "Modo Diodo en PC412: 0.045V (esperado 0.350V en esa línea)",
                    "Al aplicar alcohol en PC412 con fuente limitada: evapora rápido ahí"
                ),
                question = "¿Qué falla oculta presenta PC412 y qué hacer con los pads corroídos antes de soldar el repuesto?",
                referenceSolution = "PC412 tiene fuga interna por corrosión/sulfatación. Retíralo, limpia el óxido de los pads con flux y estaño nuevo 63/37 hasta dejar cobre brillante, mide si volvió a 0.350V y coloca un capacitor sano.",
                expectedKeywords = listOf("fuga", "pc412", "retir", "pad", "estano", "flux", "reemplaz"),
                isLocalFastMode = true
            ),
            SavedPracticeCase(
                moduleId = "m8",
                equipmentAndSymptom = "Placa rescatada de líquido tiene todos los voltajes ALW, pero una pista fina hacia el pin EN del regulador de 1.8V se comió por corrosión.",
                measurements = listOf(
                    "Origen de señal EN: 3.30V",
                    "Pin EN del regulador 1.8V: 0.00V",
                    "Continuidad entre ambos extremos de la pista: OL"
                ),
                question = "¿Cómo reconstruyes esa pista de forma duradera en taller?",
                referenceSolution = "Raspa suave la máscara antisoldante en un punto sano de la pista, estaña, suelda un puente con alambre esmaltado fino (0.05–0.1 mm), verifica continuidad (~0 Ω) y sella con máscara UV curada.",
                expectedKeywords = listOf("raspa", "alambre", "esmaltado", "puente", "uv", "mascara", "continuidad"),
                isLocalFastMode = true
            )
        ),
        "m9" to listOf(
            SavedPracticeCase(
                moduleId = "m9",
                equipmentAndSymptom = "Laptop Dell da imagen perfecta por HDMI, y en su pantalla interna se distingue el logo de Windows solo al iluminarla de lado con linterna.",
                measurements = listOf(
                    "Conector eDP pin LCD_VDD: 3.30V | BL_ON: 3.30V | PWM: 3.10V",
                    "Conector eDP pin BL_PWR (19V): 0.00V",
                    "Fusible SMD F1 junto al conector eDP: 19.0V de un lado, 0.00V del otro (OL)"
                ),
                question = "¿Cuál es la falla exacta y qué medición obligatoria haces ANTES de cambiar el fusible F1?",
                referenceSolution = "El fusible F1 de backlight está abierto. Antes de reemplazarlo, mide el lado del conector eDP (pin BL_PWR) a GND en Modo Diodo sin batería para confirmar que el cable flex o el panel no sigan en corto (>0.350V).",
                expectedKeywords = listOf("fusible", "f1", "abierto", "corto", "diodo", "flex", "bateria", "backlight"),
                isLocalFastMode = true
            ),
            SavedPracticeCase(
                moduleId = "m9",
                equipmentAndSymptom = "Laptop Lenovo enciende con imagen tenue (visible con linterna) en el panel interno y video normal por HDMI.",
                measurements = listOf(
                    "Conector eDP pin BL_PWR: 19.0V presentes",
                    "Pin LCD_VDD: 3.30V | Pin BKLT_PWM: 3.20V",
                    "Pin BL_ON (BKLT_EN): 0.00V (esperado 3.3V)"
                ),
                question = "¿Qué señal falta para activar las tiras LED y qué sensor mecánico/magnético debes revisar?",
                referenceSolution = "Falta la señal habilitadora BL_ON (3.3V). Además del EC/PCH, revisa el sensor Hall de tapa cerrada (LID_SW#): si está en corto o en 0V hace creer a la placa que la tapa está cerrada y apaga el backlight.",
                expectedKeywords = listOf("bl_on", "hall", "tapa", "lid", "sensor", "3.3v", "ec"),
                isLocalFastMode = true
            ),
            SavedPracticeCase(
                moduleId = "m9",
                equipmentAndSymptom = "Laptop HP no muestra imagen ni con linterna en pantalla interna, pero sí da video completo en monitor externo HDMI.",
                measurements = listOf(
                    "Conector eDP pin BL_PWR: 19.0V",
                    "Pin LCD_VDD (alimentación T-Con): 0.00V",
                    "Modo Diodo en LCD_VDD con flex desconectado: 0.420V | con flex conectado: 0.003V"
                ),
                question = "¿Dónde está localizado el corto y cuál es el paso para confirmar entre flex o panel?",
                referenceSolution = "El corto en LCD_VDD (3.3V) desaparece al desconectar el flex, así que la placa madre está sana. Desconecta el flex del lado del panel LCD para distinguir si el corto está en el cable flex o en la placa T-Con de la pantalla.",
                expectedKeywords = listOf("flex", "panel", "pantalla", "t-con", "lcd_vdd", "corto", "placa sana"),
                isLocalFastMode = true
            )
        ),
        "m10" to listOf(
            SavedPracticeCase(
                moduleId = "m10",
                equipmentAndSymptom = "Laptop con Windows 11 muestra pantalla azul de recuperación (error 0xc000000f) tras una actualización; el SSD NVMe está 100% sano.",
                measurements = listOf(
                    "CrystalDiskInfo / SMART desde USB live: Salud 96% Bueno (0 sectores C5/C6)",
                    "diskpart list vol: Vol 1 NTFS C: (Windows) y Vol 2 FAT32 100 MB (EFI)",
                    "BitLocker: desactivado"
                ),
                question = "¿Qué comando exacto en WinRE repara el arranque UEFI/GPT sin borrar los datos del cliente?",
                referenceSolution = "Asigna letra al volumen EFI FAT32 en diskpart (ej. assign letter=S) y ejecuta: bcdboot C:\\Windows /s S: /f UEFI para reconstruir los archivos de arranque sin tocar archivos personales.",
                expectedKeywords = listOf("bcdboot", "efi", "fat32", "diskpart", "uefi", "assign", "letter"),
                isLocalFastMode = true
            ),
            SavedPracticeCase(
                moduleId = "m10",
                equipmentAndSymptom = "Disco duro HDD de cliente con fotos familiares importantes entra en bucle de 'Reparación automática' y hace leves pausas al leer.",
                measurements = listOf(
                    "CrystalDiskInfo: Estado 'Riesgo' (Amarillo)",
                    "Atributo 05 (Sectores reasignados): 240 | C5 (Pendientes): 88",
                    "El cliente pide rescatar sus archivos antes que nada"
                ),
                question = "¿Por qué NO debes correr chkdsk /f /r y cuál es la prioridad técnica correcta?",
                referenceSolution = "chkdsk /f /r estresa los cabezales y puede terminar de matar el disco o corromper archivos en sectores dañados. La prioridad es respaldar de inmediato los archivos críticos o clonar sector a sector (ddrescue) a un disco sano.",
                expectedKeywords = listOf("respald", "clon", "ddrescue", "no chkdsk", "chkdsk", "sector", "datos"),
                isLocalFastMode = true
            ),
            SavedPracticeCase(
                moduleId = "m10",
                equipmentAndSymptom = "Se va a actualizar el BIOS y reemplazar la placa madre de una laptop corporativa Dell con Windows 11 Pro.",
                measurements = listOf(
                    "manage-bde -status C: muestra 'Protección activada (TPM)'",
                    "El cliente no sabe si tiene cuenta Microsoft vinculada",
                    "SSD NVMe será trasladado a la nueva placa"
                ),
                question = "¿Qué riesgo crítico existe al cambiar placa/BIOS y qué debes obtener antes de intervenir?",
                referenceSolution = "BitLocker está ligado al TPM de la placa original; al cambiar placa o flashear BIOS pedirá la clave de recuperación de 48 dígitos al iniciar. Obtén la clave (manage-bde -protectors -get C:) o suspende BitLocker antes de intervenir.",
                expectedKeywords = listOf("bitlocker", "48", "clave", "tpm", "manage-bde", "suspender", "recuperacion"),
                isLocalFastMode = true
            )
        )
    )

    private val genericFallbackCases: List<SavedPracticeCase> = listOf(
        SavedPracticeCase(
            moduleId = "custom",
            equipmentAndSymptom = "Placa madre portátil con consumo de 0.015A en standby que no reacciona al pulsar el botón Power.",
            measurements = listOf(
                "19V VIN en CLR: 19.0V estable",
                "Bobinas +3.3V_ALW y +5V_ALW: 3.31V y 5.01V",
                "Señal RSMRST# en EC: 0.00V | PWRBTN# cae a 0V al pulsar"
            ),
            question = "¿Qué etapa está detenida y qué dos verificaciones harías primero antes de cambiar el EC?",
            referenceSolution = "La placa queda detenida en S5 porque el EC no libera RSMRST# al PCH. Revisa alimentación +3V_RTC (pila CMOS), cristal de 32.768 kHz y firmware/alimentación del EC antes de reemplazar el chip.",
            expectedKeywords = listOf("s5", "rsmrst", "rtc", "cmos", "ec", "bios", "cristal"),
            isLocalFastMode = true
        ),
        SavedPracticeCase(
            moduleId = "custom",
            equipmentAndSymptom = "Conversor Buck de 3.3V/5V se calienta en reposo con consumo anormal de 0.220A en fuente de laboratorio.",
            measurements = listOf(
                "Entrada VIN del IC Buck: 19.0V",
                "Bobina +3.3V_ALW en Modo Diodo: 0.004V (1.2 Ω)",
                "Bobina +5V_ALW en Modo Diodo: 0.390V"
            ),
            question = "¿Cómo confirmas si el culpable es el IC Buck o un componente aguas abajo en la línea de 3.3V?",
            referenceSolution = "Abre el jumper PJ o levanta un lado de la bobina +3.3V_ALW para separar el IC Buck de la carga. Si el corto queda del lado de la carga, inyecta máx. 1V–3V limitado a 2A y detecta qué capacitor o EC calienta.",
            expectedKeywords = listOf("bobina", "jumper", "aislar", "3.3v", "corto", "inyectar", "ec"),
            isLocalFastMode = true
        ),
        SavedPracticeCase(
            moduleId = "custom",
            equipmentAndSymptom = "Laptop enciende con ventilador al máximo durante 10 segundos y sin video en pantalla interna ni externa.",
            measurements = listOf(
                "Consumo en fuente: 0.420A fijos sin variaciones",
                "Bobinas +3.3V, +5V, +1.2V_RAM y +0.9V_VCore: todas presentes",
                "Pin 1 (CS#) del chip BIOS: sin pulsos de lectura al encender"
            ),
            question = "¿Qué sugiere un consumo fijo con todos los voltajes presentes y sin actividad SPI en BIOS?",
            referenceSolution = "Con voltajes completos pero sin tráfico SPI en el chip BIOS, la sospecha principal es firmware BIOS corrupto, falta de alimentación en pin 8 del chip BIOS o falla de señal PLT_RST#/PCH. Respalda y reprograma el chip BIOS.",
            expectedKeywords = listOf("bios", "spi", "reprogram", "corrupt", "plt_rst", "respald"),
            isLocalFastMode = true
        )
    )

    fun getLocalCase(moduleId: String, index: Int): SavedPracticeCase {
        val pool = casesByModule[moduleId] ?: genericFallbackCases
        val safeIndex = ((index % pool.size) + pool.size) % pool.size
        return pool[safeIndex].copy(
            moduleId = moduleId,
            isLocalFastMode = true,
            generatedAt = System.currentTimeMillis()
        )
    }

    fun getPoolSize(moduleId: String): Int =
        (casesByModule[moduleId] ?: genericFallbackCases).size

    /**
     * Evaluación instantánea local cuando la API excede 8s o devuelve error 429.
     */
    fun evaluateLocally(
        practiceCase: SavedPracticeCase,
        studentAnswer: String
    ): PracticeEvaluationResult {
        val normalized = normalizeForMatch(studentAnswer)
        val keywords = practiceCase.expectedKeywords.ifEmpty {
            extractFallbackKeywords(practiceCase.referenceSolution)
        }
        val matched = keywords.count { kw -> normalized.contains(normalizeForMatch(kw)) }

        val (verdict, summary) = when {
            matched >= 2 || (keywords.size <= 2 && matched >= 1) ->
                "CORRECTO" to "Buen criterio de taller: identificaste los puntos técnicos clave a partir de las mediciones entregadas."
            matched == 1 ->
                "PARCIAL" to "Vas bien encaminado en un punto clave, pero faltó precisar la verificación o causa principal antes de intervenir."
            else ->
                "INCORRECTO" to "Tu respuesta no coincide con el síntoma principal que muestran las mediciones. Revisa la resolución de referencia abajo."
        }

        return PracticeEvaluationResult(
            verdict = verdict,
            summary = summary,
            resolution = practiceCase.referenceSolution,
            isLocalFastMode = true
        )
    }

    private fun extractFallbackKeywords(solution: String): List<String> =
        normalizeForMatch(solution)
            .split(Regex("\\s+"))
            .filter { it.length >= 5 }
            .distinct()
            .take(6)

    private fun normalizeForMatch(text: String): String =
        text.lowercase()
            .replace('á', 'a')
            .replace('é', 'e')
            .replace('í', 'i')
            .replace('ó', 'o')
            .replace('ú', 'u')
            .replace('ñ', 'n')
}
