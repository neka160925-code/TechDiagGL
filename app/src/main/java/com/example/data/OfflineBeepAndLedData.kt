package com.example.data

import com.example.model.EncyclopediaCategory
import com.example.model.EncyclopediaItem
import com.example.model.SeverityLevel

object OfflineBeepAndLedData {
    val beepItems: List<EncyclopediaItem> = listOf(
        // AMI BIOS
        EncyclopediaItem(
            id = "beep_ami_1",
            category = EncyclopediaCategory.BEEP_BIOS,
            code = "AMI: 1 corto",
            title = "Fallo de refresco de memoria DRAM",
            vendor = "AMI BIOS",
            meaning = "La placa no logra inicializar o refrescar la memoria RAM en el primer bloque de 64KB.",
            failingComponent = "Módulo RAM mal insertado, contactos sucios o zócalo DIMM.",
            solutionSteps = listOf(
                "Retirar y limpiar pines de la RAM con alcohol isopropílico.",
                "Probar un solo módulo en el slot A2/B2.",
                "Verificar voltaje VDDQ en ranura DIMM."
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "beep_ami_2",
            category = EncyclopediaCategory.BEEP_BIOS,
            code = "AMI: 2 cortos",
            title = "Error de paridad en circuito de memoria",
            vendor = "AMI BIOS",
            meaning = "Fallo de comprobación de paridad en los primeros 64KB de RAM.",
            failingComponent = "Módulo RAM dañado o incompatibilidad de frecuencias.",
            solutionSteps = listOf(
                "Resetear CMOS retirando pila CR2032 60 segundos.",
                "Probar con otro módulo DDR conocido en buen estado."
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "beep_ami_3",
            category = EncyclopediaCategory.BEEP_BIOS,
            code = "AMI: 3 cortos",
            title = "Fallo en los primeros 64KB de RAM base",
            vendor = "AMI BIOS",
            meaning = "Fallo de lectura/escritura en memoria base durante POST.",
            failingComponent = "RAM defectuosa o soldadura fría en slot DIMM / IMC de CPU.",
            solutionSteps = listOf(
                "Intercambiar módulos de ranura y probar uno por uno.",
                "Revisar pines del socket de CPU si es plataforma LGA."
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "beep_ami_4",
            category = EncyclopediaCategory.BEEP_BIOS,
            code = "AMI: 4 cortos",
            title = "Fallo del temporizador del sistema (System Timer)",
            vendor = "AMI BIOS",
            meaning = "El reloj interno de la placa base (Timer 1 / cristal 32.768 kHz o PCH) no responde.",
            failingComponent = "Cristal RTC, batería CMOS agotada o PCH/Super I/O.",
            solutionSteps = listOf(
                "Medir pila CMOS (>2.9V) y reemplazar si está baja.",
                "Verificar oscilación en cristal 32.768 kHz y capacitores cercanos."
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "beep_ami_5",
            category = EncyclopediaCategory.BEEP_BIOS,
            code = "AMI: 5 cortos",
            title = "Error del procesador (CPU)",
            vendor = "AMI BIOS",
            meaning = "El procesador no completa la inicialización o falla la comprobación de microcódigo.",
            failingComponent = "CPU mal asentado, pines doblados, falta de VCore o BIOS incompatible con la generación del CPU.",
            solutionSteps = listOf(
                "Medir alimentación CPU_PWR (8 pines) y fases VCore.",
                "Reinsertar CPU e inspeccionar pines del socket.",
                "Verificar si la versión de BIOS soporta ese procesador."
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "beep_ami_6",
            category = EncyclopediaCategory.BEEP_BIOS,
            code = "AMI: 6 cortos",
            title = "Fallo de controlador de teclado / Gate A20",
            vendor = "AMI BIOS",
            meaning = "El controlador KBC / Super I/O no logra habilitar la línea Gate A20.",
            failingComponent = "Controlador Super I/O (EC/KBC), teclado USB en corto o pista dañada.",
            solutionSteps = listOf(
                "Desconectar todos los periféricos USB y teclado PS/2.",
                "Inspeccionar EC/Super I/O por sulfatación o temperatura."
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "beep_ami_8",
            category = EncyclopediaCategory.BEEP_BIOS,
            code = "AMI: 8 cortos",
            title = "Error de memoria de video (Display Memory)",
            vendor = "AMI BIOS",
            meaning = "La tarjeta gráfica no responde o su VRAM falla la lectura/escritura inicial.",
            failingComponent = "Tarjeta gráfica dedicada mal conectada, falta de alimentación PCIe o VRAM dañada.",
            solutionSteps = listOf(
                "Limpiar contactos PCIe de la GPU y asegurar conectores de 6/8 pines.",
                "Probar con video integrado retirando la GPU dedicada."
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "beep_ami_9",
            category = EncyclopediaCategory.BEEP_BIOS,
            code = "AMI: 9 cortos",
            title = "Error de suma de verificación ROM BIOS",
            vendor = "AMI BIOS",
            meaning = "El checksum del chip SPI BIOS está corrupto.",
            failingComponent = "Chip BIOS SPI corrupto o dañado físicamente.",
            solutionSteps = listOf(
                "Respaldar y reprogramar el chip BIOS SPI con programador externo (CH341A / RT809F).",
                "Verificar alimentación 3.3V / 1.8V del chip BIOS."
            ),
            severity = SeverityLevel.ALTA
        ),
        // AWARD BIOS
        EncyclopediaItem(
            id = "beep_award_1",
            category = EncyclopediaCategory.BEEP_BIOS,
            code = "Award: 1 largo + 2 cortos",
            title = "Error de adaptador de video (GPU)",
            vendor = "Award BIOS",
            meaning = "El BIOS no detecta la tarjeta de video o falla el enlace PCIe.",
            failingComponent = "GPU dedicada, ranura PCIe o cable de monitor/alimentación.",
            solutionSteps = listOf(
                "Reinsertar tarjeta gráfica y limpiar slot PCIe.",
                "Probar con otra GPU o salida integrada."
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "beep_award_2",
            category = EncyclopediaCategory.BEEP_BIOS,
            code = "Award: 1 largo + 3 cortos",
            title = "No se detecta video / Falla VRAM",
            vendor = "Award BIOS",
            meaning = "No se pudo inicializar el subsistema de video ni el controlador DAC.",
            failingComponent = "Tarjeta de video o memoria de video.",
            solutionSteps = listOf(
                "Verificar alimentación auxiliar PCIe de la tarjeta gráfica.",
                "Probar tarjeta en otro equipo."
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "beep_award_3",
            category = EncyclopediaCategory.BEEP_BIOS,
            code = "Award: Pitidos largos continuos",
            title = "RAM no detectada o mal asentada",
            vendor = "Award BIOS",
            meaning = "La placa no detecta ningún módulo de memoria válido.",
            failingComponent = "RAM mal encajada, suciedad en pines o falta de voltaje DRAM.",
            solutionSteps = listOf(
                "Presionar firmemente ambos seguros del DIMM.",
                "Probar con otro módulo conocido bueno."
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "beep_award_4",
            category = EncyclopediaCategory.BEEP_BIOS,
            code = "Award: Pitidos agudos/graves alternados",
            title = "Sobrecalentamiento o falla crítica de CPU",
            vendor = "Award BIOS",
            meaning = "Alerta térmica inmediata o fallo del ventilador / VRM de CPU.",
            failingComponent = "Disipador suelto, ventilador CPU detenido o sensor térmico.",
            solutionSteps = listOf(
                "Verificar giro del ventilador CPU_FAN y fijación del disipador.",
                "Cambiar pasta térmica y medir temperaturas."
            ),
            severity = SeverityLevel.ALTA
        ),
        // PHOENIX BIOS
        EncyclopediaItem(
            id = "beep_phoenix_1",
            category = EncyclopediaCategory.BEEP_BIOS,
            code = "Phoenix: 1-3-1-1 / 1-3-4-1",
            title = "Error de refresco o dirección de RAM",
            vendor = "Phoenix BIOS",
            meaning = "Secuencia de grupos de pitidos indicando fallo en verificación de DRAM.",
            failingComponent = "Módulo RAM o ranura de memoria.",
            solutionSteps = listOf(
                "Retirar módulos, limpiar zócalos y probar de uno en uno.",
                "Comprobar alimentación VDDQ de memoria."
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "beep_phoenix_2",
            category = EncyclopediaCategory.BEEP_BIOS,
            code = "Phoenix: 3-3-4 / 3-2-4",
            title = "Fallo de video o controlador de teclado",
            vendor = "Phoenix BIOS",
            meaning = "3-3-4 indica fallo al inicializar memoria de pantalla; 3-2-4 indica falla del controlador de teclado.",
            failingComponent = "Chip de video / GPU o EC (Embedded Controller).",
            solutionSteps = listOf(
                "Para 3-3-4: probar monitor externo, reinsertar GPU o revisar LCD/eDP.",
                "Para 3-2-4: desconectar teclado interno de laptop y probar encendido."
            ),
            severity = SeverityLevel.ALTA
        )
    )

    val ledItems: List<EncyclopediaItem> = listOf(
        // HP
        EncyclopediaItem(
            id = "led_hp_1",
            category = EncyclopediaCategory.LED_CODE,
            code = "HP: 2 largos + 2 cortos (Caps Lock)",
            title = "Corrupción de BIOS principal",
            vendor = "HP",
            meaning = "El bloque de arranque de BIOS está corrupto o falló su verificación de integridad.",
            failingComponent = "Chip SPI BIOS o archivo de actualización incompleto.",
            solutionSteps = listOf(
                "Intentar recuperación con tecla Win + B + Power durante 3 segundos con cargador conectado.",
                "Crear USB de recuperación HP BIOS Recovery desde otro PC.",
                "Si no recupera, extraer chip BIOS y flashear dump limpio con programador SPI."
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "led_hp_2",
            category = EncyclopediaCategory.LED_CODE,
            code = "HP: 3 largos + 2 cortos (Caps Lock)",
            title = "Error de memoria RAM (3.2)",
            vendor = "HP",
            meaning = "El controlador EC/BIOS detectó un error de inicialización de memoria RAM.",
            failingComponent = "Módulo SO-DIMM, zócalo RAM o línea VDDQ_1.2V/1.35V.",
            solutionSteps = listOf(
                "Limpiar contactos de SO-DIMM y probar en el otro slot.",
                "Medir voltaje en bobina de RAM (1.2V para DDR4, 1.1V para DDR5, 1.35V para DDR3L)."
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "led_hp_3",
            category = EncyclopediaCategory.LED_CODE,
            code = "HP: 5 parpadeos blancos/ámbar",
            title = "Fallo general de placa base (System Board)",
            vendor = "HP",
            meaning = "Fallo en secuencia de Power Good de la placa madre o ausencia de riel principal.",
            failingComponent = "Fuente interna VCore/PCH, MOSFET o chip EC.",
            solutionSteps = listOf(
                "Realizar hard reset desconectando batería y cargador, pulsando Power 30s.",
                "Medir secuencia de bobinas (3.3V/5V ALW -> RAM -> VCore)."
            ),
            severity = SeverityLevel.ALTA
        ),
        // DELL
        EncyclopediaItem(
            id = "led_dell_1",
            category = EncyclopediaCategory.LED_CODE,
            code = "Dell: 2 Ámbar + 1 Blanco",
            title = "Fallo de CPU",
            vendor = "Dell",
            meaning = "El procesador no responde o falta comunicación con el circuito VCore.",
            failingComponent = "CPU (en equipos BGA: soldadura o muerte del SoC) o fase VCore.",
            solutionSteps = listOf(
                "Medir resistencia e impedancia en bobinas de VCore y VCCGT.",
                "Verificar señal VR_ON hacia el IC controlador PWM del CPU."
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "led_dell_2",
            category = EncyclopediaCategory.LED_CODE,
            code = "Dell: 2 Ámbar + 3 Blanco",
            title = "No se detecta memoria RAM",
            vendor = "Dell",
            meaning = "La placa no detecta ningún módulo de RAM instalado o utilizable.",
            failingComponent = "RAM mal instalada, zócalo o riel de alimentación DRAM.",
            solutionSteps = listOf(
                "Limpiar módulos y probar uno a la vez.",
                "Revisar si el voltaje de referencia VREF_DQ y VDDQ están presentes."
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "led_dell_3",
            category = EncyclopediaCategory.LED_CODE,
            code = "Dell: 2 Ámbar + 4 Blanco",
            title = "Fallo de memoria / RAM inválida",
            vendor = "Dell",
            meaning = "La RAM es detectada pero falla las pruebas eléctricas o de tiempo.",
            failingComponent = "Módulo SO-DIMM incompatible (DDR3 vs DDR3L) o módulo dañado.",
            solutionSteps = listOf(
                "Confirmar tipo exacto de memoria (DDR3L 1.35V vs DDR4 1.2V).",
                "Reemplazar módulo defectuoso."
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "led_dell_4",
            category = EncyclopediaCategory.LED_CODE,
            code = "Dell: 2 Ámbar + 7 Blanco",
            title = "Fallo de pantalla LCD / cable eDP",
            vendor = "Dell",
            meaning = "No hay respuesta EDID del panel LCD o falla línea de backlight/video.",
            failingComponent = "Cable flex eDP, fusible de backlight en placa o panel LCD.",
            solutionSteps = listOf(
                "Probar imagen por HDMI/DisplayPort externo.",
                "Desconectar batería y revisar fusible de 3.3V LCDVDD y 19V_BKLT cerca del conector eDP."
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "led_dell_5",
            category = EncyclopediaCategory.LED_CODE,
            code = "Dell: 3 Ámbar + 1 Blanco",
            title = "Falla de batería CMOS",
            vendor = "Dell",
            meaning = "Voltaje de pila CMOS por debajo del umbral (<2.7V).",
            failingComponent = "Pila CR2032 agotada.",
            solutionSteps = listOf(
                "Medir pila CR2032 y sustituir por una nueva de 3.0V."
            ),
            severity = SeverityLevel.BAJA
        ),
        // LENOVO
        EncyclopediaItem(
            id = "led_lenovo_1",
            category = EncyclopediaCategory.LED_CODE,
            code = "Lenovo: 1-3-3-1 (pitidos o parpadeo Power)",
            title = "Error de memoria RAM / No detecta DIMM",
            vendor = "Lenovo",
            meaning = "Fallo durante la inicialización temprana de memoria en ThinkPad/IdeaPad.",
            failingComponent = "SO-DIMM o memoria soldada en placa.",
            solutionSteps = listOf(
                "Usar botón Novo / Reset pinhole en la base durante 10 segundos.",
                "Limpiar ranura SO-DIMM y probar módulo conocido bueno."
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "led_lenovo_2",
            category = EncyclopediaCategory.LED_CODE,
            code = "Lenovo: LED Power parpadea 3 veces al conectar cargador",
            title = "Cargador validado / Falla de encendido posterior",
            vendor = "Lenovo",
            meaning = "3 parpadeos iniciales al conectar AC son normales; si no enciende tras pulsar Power, falla etapa S5->S0.",
            failingComponent = "Botón de encendido, circuito de carga USB-C PD (CD3217/RTS5455) o BIOS.",
            solutionSteps = listOf(
                "Probar encender mediante botón Novo lateral.",
                "Medir consumo en fuente de laboratorio y verificar negociación USB-C PD (20V)."
            ),
            severity = SeverityLevel.MEDIA
        ),
        // ASUS / ACER
        EncyclopediaItem(
            id = "led_asus_1",
            category = EncyclopediaCategory.LED_CODE,
            code = "Asus: LED Carga Naranja parpadeante rápido",
            title = "Anomalía de batería o sensor de carga",
            vendor = "Asus",
            meaning = "El IC de carga detecta sobretemperatura, celda muerta o falta de comunicación SMBus con la batería.",
            failingComponent = "Batería degradada, termistor NTC o IC BQ24780S / ISL88739.",
            solutionSteps = listOf(
                "Desconectar batería y probar arranque solo con cargador original.",
                "Medir líneas SDA/SCL de batería (~3.3V) y resistencia pull-up."
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "led_acer_1",
            category = EncyclopediaCategory.LED_CODE,
            code = "Acer: LED Batería Ámbar parpadeante + No enciende",
            title = "Batería crítica o bloqueo de protección EC",
            vendor = "Acer",
            meaning = "El microcontrolador EC bloquea encendido por batería en corto o pin de detección de tapa abierta/interlock.",
            failingComponent = "Sensor de tapa inferior (switch de seguridad de RAM), batería o cargador.",
            solutionSteps = listOf(
                "Verificar que la carcasa inferior presione el microswitch de interbloqueo de batería (común en Aspire/Nitro).",
                "Presionar pinhole de reset de batería por 15 segundos."
            ),
            severity = SeverityLevel.MEDIA
        ),
        // APPLE MAC
        EncyclopediaItem(
            id = "led_mac_1",
            category = EncyclopediaCategory.LED_CODE,
            code = "MacBook: Sin luz en MagSafe / 5V fijos en USB-C",
            title = "Fallo en PPBUS_G3H o controlador USB-C CD3215/CD3217",
            vendor = "Apple Mac",
            meaning = "El cargador USB-C se queda en 5V ~0.02A-0.40A sin negociar 20V.",
            failingComponent = "Chip controlador USB-C (CD3215/CD3217), condensador en corto en PPBUS_G3H o línea PP3V3_G3H.",
            solutionSteps = listOf(
                "Medir en modo diodo los rieles PPBUS_G3H, PP3V3_G3H y líneas CC1/CC2 en todos los puertos USB-C.",
                "Comparar consumo con amperímetro USB-C entre todos los puertos.",
                "Inspeccionar con cámara térmica o alcohol si uno de los CD3215/CD3217 calienta."
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "led_mac_2",
            category = EncyclopediaCategory.LED_CODE,
            code = "Mac (Intel): 3 pitidos cada 5s / SOS en LED",
            title = "Fallo de verificación de RAM o BootROM",
            vendor = "Apple Mac",
            meaning = "3 tonos cortos repetidos: ninguna memoria RAM pasó la prueba de integridad al iniciar.",
            failingComponent = "Módulos SO-DIMM (en modelos actualizables) o chips DRAM soldados / PMIC.",
            solutionSteps = listOf(
                "Reinsertar o cambiar módulos SO-DIMM.",
                "Si es MacBook con RAM soldada, verificar alimentación VDDQ y señales de reset hacia DRAM."
            ),
            severity = SeverityLevel.ALTA
        )
    )

    val allItems: List<EncyclopediaItem> =
        OfflineBsodData.items + beepItems + ledItems
}
