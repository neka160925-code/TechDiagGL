package com.example.data

enum class ClientStageId {
    CHARGER,
    INPUT_PROTECTION,
    VOLTAGE_REGULATORS,
    BIOS_BOOT,
    CPU_DISPLAY
}

/**
 * Etapa del flujo interno de una laptop para mostrar en vivo al cliente en mostrador.
 * 100% educativo y demostrativo (sin precios ni presupuestos).
 */
data class ClientLaptopStage(
    val id: ClientStageId,
    val number: Int,
    val title: String,
    val shortLabel: String,
    val healthyRole: String,
    val clientSymptom: String,
    val whyItHappens: String,
    val everydayAnalogy: String,
    val repairConcept: String
)

enum class ClientComponentVisualId {
    MOSFET,
    CAPACITOR,
    COIL,
    BIOS_CHIP,
    CHARGE_PORT,
    THERMAL_SYSTEM
}

data class ClientComponentCardData(
    val id: ClientComponentVisualId,
    val name: String,
    val simpleSubtitle: String,
    val analogyTitle: String,
    val analogyDescription: String,
    val healthyDescription: String,
    val damagedDescription: String
)

enum class PreventionTopicId {
    MOISTURE_CORROSION,
    DUST_OVERHEATING,
    VOLTAGE_SURGES
}

data class PreventionInfographicData(
    val id: PreventionTopicId,
    val title: String,
    val subtitle: String,
    val whatHappensInside: String,
    val visibleWarningSigns: List<String>,
    val preventionTips: List<String>
)

object ClientExplainerData {

    val laptopStages: List<ClientLaptopStage> = listOf(
        ClientLaptopStage(
            id = ClientStageId.CHARGER,
            number = 1,
            title = "Cargador y Centro de Carga",
            shortLabel = "Cargador",
            healthyRole = "Recibe la energía del enchufe y la entrega de forma estable a la tarjeta principal.",
            clientSymptom = "No carga la batería, el cable hace falso contacto o no enciende ningún foco.",
            whyItHappens = "El cable interno del cargador se fractura por dobleces o las patitas del centro de carga se aflojan/rompen al jalar el conector.",
            everydayAnalogy = "Es como la manguera y llave principal de entrada de agua: si la llave está rota o floja, el agua nunca entra a la casa.",
            repairConcept = "Se verifica el cargador y se reconstruye o reemplaza el centro de carga con microsoldadura."
        ),
        ClientLaptopStage(
            id = ClientStageId.INPUT_PROTECTION,
            number = 2,
            title = "Protección de Entrada",
            shortLabel = "Protección",
            healthyRole = "Filtra picos eléctricos y bloquea el paso de energía si detecta un peligro interno.",
            clientSymptom = "No enciende nada (equipo completamente muerto) o el foco del cargador se apaga al conectarlo.",
            whyItHappens = "Un pico de luz o un microcomponente en cortocircuito activa los seguros electrónicos de entrada para evitar que el daño llegue al procesador.",
            everydayAnalogy = "Funciona exactamente como el interruptor o pastilla térmica de tu casa: se 'baja' de golpe para proteger el resto de la instalación.",
            repairConcept = "Se localiza el componente protector o capacitor en corto y se reemplaza para restablecer el paso seguro."
        ),
        ClientLaptopStage(
            id = ClientStageId.VOLTAGE_REGULATORS,
            number = 3,
            title = "Reguladores de Voltaje",
            shortLabel = "Reguladores",
            healthyRole = "Reducen los 19V fuertes de entrada a voltajes suaves (3.3V y 5V) para el botón y chips internos.",
            clientSymptom = "Tiene luz de carga o corriente en la entrada, pero al presionar el botón de encendido no hace nada.",
            whyItHappens = "El microregulador o uno de sus filtros se daña por desgaste, humedad o sobrecarga y deja sin energía suave al botón de encendido.",
            everydayAnalogy = "Son como reductores de presión en una tubería: bajan la fuerza del agua para no reventar las llaves delicadas del interior.",
            repairConcept = "Se comprueba la etapa reguladora en banco y se sustituye el circuito o filtro afectado."
        ),
        ClientLaptopStage(
            id = ClientStageId.BIOS_BOOT,
            number = 4,
            title = "Chip de Arranque / BIOS",
            shortLabel = "Chip BIOS",
            healthyRole = "Guarda las instrucciones iniciales para despertar la memoria, el teclado y la pantalla.",
            clientSymptom = "Prende luces y gira el ventilador, pero la pantalla se queda negra sin mostrar el logo.",
            whyItHappens = "Un corte de luz durante una actualización de Windows/BIOS o falla de la memoria interna borra o corrompe las instrucciones de arranque.",
            everydayAnalogy = "Es el 'manual de encendido' del equipo: aunque el motor tenga energía, si le faltan las primeras páginas no sabe cómo arrancar la pantalla.",
            repairConcept = "Se respalda la memoria original del equipo y se reprograma el chip BIOS con sus datos limpios."
        ),
        ClientLaptopStage(
            id = ClientStageId.CPU_DISPLAY,
            number = 5,
            title = "Procesador, Calor y Pantalla",
            shortLabel = "CPU / Pantalla",
            healthyRole = "Procesa todo el sistema, disipa el calor hacia afuera y envía luz e imagen al display.",
            clientSymptom = "Se apaga de golpe por calor, ventilador suena muy fuerte, o la pantalla se ve muy oscura/sin luz.",
            whyItHappens = "El polvo acumulado tapa la salida de aire secando la pasta térmica, o se abre el microfusible que alimenta la luz trasera de la pantalla.",
            everydayAnalogy = "Es el motor y el parabrisas del auto: si el radiador se tapa con basura el motor se apaga para no fundirse; si falla la luz trasera, la imagen existe pero a oscuras.",
            repairConcept = "Se realiza mantenimiento térmico profundo o se repara el circuito de iluminación (backlight) / cable de pantalla."
        )
    )

    val components: List<ClientComponentCardData> = listOf(
        ClientComponentCardData(
            id = ClientComponentVisualId.MOSFET,
            name = "MOSFET (Llave Electrónica)",
            simpleSubtitle = "Interruptor ultrarrápido de energía",
            analogyTitle = "Analogía: Llave de paso inteligente",
            analogyDescription = "Abre y cierra el paso de la electricidad miles de veces por segundo sin partes móviles para controlar cuánta energía pasa a cada zona.",
            healthyDescription = "Deja pasar energía solo cuando recibe la orden correcta.",
            damagedDescription = "Queda 'pegado' en cortocircuito o abierto, bloqueando el encendido."
        ),
        ClientComponentCardData(
            id = ClientComponentVisualId.CAPACITOR,
            name = "Condensador (Capacitor SMD)",
            simpleSubtitle = "Estabilizador diminuto de voltaje",
            analogyTitle = "Analogía: Amortiguador y pequeño tanque",
            analogyDescription = "Absorbe los pequeños golpes eléctricos y mantiene la energía pareja y limpia para que los chips no sufran apagones.",
            healthyDescription = "Mantiene la línea estable sin dejar escapar corriente a tierra.",
            damagedDescription = "Se fisura por dentro y crea una fuga directa (corto) que apaga la placa."
        ),
        ClientComponentCardData(
            id = ClientComponentVisualId.COIL,
            name = "Bobina (Inductor)",
            simpleSubtitle = "Almacén magnético de corriente suave",
            analogyTitle = "Analogía: Volante que suaviza el movimiento",
            analogyDescription = "Trabaja junto con los reguladores para entregar corriente constante y sin saltos bruscos hacia la memoria y el procesador.",
            healthyDescription = "Cuerpo intacto y conducción continua de extremo a extremo.",
            damagedDescription = "Fisurada por golpe o sobrecalentada, cortando la energía a su etapa."
        ),
        ClientComponentCardData(
            id = ClientComponentVisualId.BIOS_CHIP,
            name = "Chip BIOS (Memoria de Arranque)",
            simpleSubtitle = "Cerebro inicial de 8 patitas",
            analogyTitle = "Analogía: Libro de instrucciones de arranque",
            analogyDescription = "Es el primer chip que se lee al presionar Power; le dice a la computadora cómo despertar la pantalla, teclado y disco.",
            healthyDescription = "Archivo intacto: muestra el logo de la marca en segundos.",
            damagedDescription = "Datos corruptos: encienden luces y ventilador pero sin video."
        ),
        ClientComponentCardData(
            id = ClientComponentVisualId.CHARGE_PORT,
            name = "Centro de Carga (USB-C / DC Jack)",
            simpleSubtitle = "Conector físico de entrada de energía",
            analogyTitle = "Analogía: Puerta de entrada reforzada",
            analogyDescription = "Recibe el enchufe del cargador todos los días y transmite energía y señales de seguridad hacia la tarjeta madre.",
            healthyDescription = "Pines alineados y soldaduras firmes: carga al primer toque.",
            damagedDescription = "Pines hundidos, quemados o flojos: requiere mover el cable o no carga."
        ),
        ClientComponentCardData(
            id = ClientComponentVisualId.THERMAL_SYSTEM,
            name = "Sistema Térmico (Ventilador + Disipador)",
            simpleSubtitle = "Sistema de enfriamiento interno",
            analogyTitle = "Analogía: Radiador de automóvil",
            analogyDescription = "Absorbe el calor del procesador mediante pasta térmica y tubos de cobre, y el ventilador lo expulsa al exterior.",
            healthyDescription = "Rejillas limpias y pasta fresca: equipo rápido y silencioso.",
            damagedDescription = "Tapón de polvo y pasta seca: el equipo se vuelve lento o se apaga solo."
        )
    )

    val preventionInfographics: List<PreventionInfographicData> = listOf(
        PreventionInfographicData(
            id = PreventionTopicId.MOISTURE_CORROSION,
            title = "Humedad y Sulfatación",
            subtitle = "El daño invisible tras un derrame de líquido",
            whatHappensInside = "Aunque la laptop se seque por fuera, las gotas atrapadas debajo de los chips reaccionan con la electricidad formando óxido verde/blanco (sulfato) que carcome las pistas de cobre.",
            visibleWarningSigns = listOf(
                "Teclas que dejan de responder o se presionan solas días después.",
                "Manchas verdosas o blanquecinas cerca de puertos o tornillos.",
                "El equipo encendió al principio pero dejó de prender a la semana."
            ),
            preventionTips = listOf(
                "Si cae líquido: apaga de inmediato, NO conectes el cargador y NO uses secadora de cabello.",
                "Evita usar arroz (el almidón genera polvo húmedo que empeora la corrosión).",
                "Lleva el equipo a limpieza técnica interna cuanto antes para rescatar la placa."
            )
        ),
        PreventionInfographicData(
            id = PreventionTopicId.DUST_OVERHEATING,
            title = "Obstrucción por Polvo y Calor",
            subtitle = "Por qué el equipo se vuelve lento o se apaga solo",
            whatHappensInside = "Con los meses, el ventilador aspira pelusa que forma una pared densa en la rejilla de salida. El calor queda atrapado adentro, reseca la pasta térmica y obliga al procesador a frenarse o apagarse.",
            visibleWarningSigns = listOf(
                "El ventilador suena fuerte como turbina incluso abriendo pocas ventanas.",
                "El teclado o la base se sienten muy calientes al tacto.",
                "Apagados repentinos al ver videos, jugar o trabajar en videollamadas."
            ),
            preventionTips = listOf(
                "Usa la laptop sobre mesas lisas; evita camas, cobijas o sillones que tapan las entradas de aire.",
                "Realiza limpieza interna y cambio de pasta térmica cada 12 a 18 meses.",
                "Mantén despejada la parte trasera donde expulsa el aire caliente."
            )
        ),
        PreventionInfographicData(
            id = PreventionTopicId.VOLTAGE_SURGES,
            title = "Picos de Voltaje y Cargadores Genéricos",
            subtitle = "Cómo proteger la entrada eléctrica del equipo",
            whatHappensInside = "Los apagones y regresos bruscos de luz envían picos de alto voltaje que viajan por el cargador. Un cargador genérico sin filtros deja pasar ese golpe directo a la protección de entrada y reguladores.",
            visibleWarningSigns = listOf(
                "Chispazos al enchufar el cargador o calentamiento excesivo del cuadrito.",
                "El cursor del mouse se mueve errático o 'tiembla' cuando está conectado.",
                "El equipo dejó de encender justo después de una tormenta o apagón."
            ),
            preventionTips = listOf(
                "Conecta tu equipo a un regulador de voltaje o supresor de picos certificado.",
                "Usa siempre el cargador original o reemplazo certificado con el voltaje exacto.",
                "Enchufa primero a la pared y luego conecta a la laptop; desconecta en tormentas eléctricas."
            )
        )
    )
}
