package com.example.data

import com.example.model.GlossaryEntry

object TechnicalGlossaryData {

    private data class GlossaryRule(
        val keywords: List<String>,
        val entry: GlossaryEntry
    )

    private val rules: List<GlossaryRule> = listOf(
        GlossaryRule(
            keywords = listOf("winre", "recuperación", "entorno de recuperación"),
            entry = GlossaryEntry(
                term = "WinRE (Entorno de Recuperación)",
                plainExplanation = "Menú azul de emergencia de Windows que abre sin cargar el escritorio normal. Permite usar Símbolo del sistema (CMD), restaurar sistema o reparar el arranque. Se abre manteniendo presionada la tecla Shift mientras das clic en Reiniciar, o forzando el apagado con el botón 3 veces seguidas al encender."
            )
        ),
        GlossaryRule(
            keywords = listOf("cmd", "símbolo del sistema", "powershell"),
            entry = GlossaryEntry(
                term = "CMD / Símbolo del sistema",
                plainExplanation = "Ventana de texto negro donde escribes comandos directos para reparar Windows o el disco duro sin depender del ratón ni de menús gráficos."
            )
        ),
        GlossaryRule(
            keywords = listOf("smart"),
            entry = GlossaryEntry(
                term = "SMART",
                plainExplanation = "Sistema de autodiagnóstico interno que traen todos los discos duros y SSD. Registra errores de lectura, temperatura y desgaste para avisar antes de que el disco muera."
            )
        ),
        GlossaryRule(
            keywords = listOf("05", "c5", "c6", "media errors", "sectores"),
            entry = GlossaryEntry(
                term = "Atributos 05 / C5 / C6 (CrystalDiskInfo)",
                plainExplanation = "Contadores de salud del disco: 05 son sectores dañados ya reemplazados; C5 son sectores inestables pendientes de leer; C6 son errores físicos incorregibles. Si alguno está en amarillo o rojo (valor mayor a 0), el disco tiene daño físico y requiere respaldo urgente."
            )
        ),
        GlossaryRule(
            keywords = listOf("crystaldiskinfo"),
            entry = GlossaryEntry(
                term = "CrystalDiskInfo",
                plainExplanation = "Programa gratuito muy sencillo que muestra el estado del disco con un semáforo: Azul (Bueno), Amarillo (Riesgo: empieza a fallar) y Rojo (Malo: cambio urgente)."
            )
        ),
        GlossaryRule(
            keywords = listOf("sfc", "scannow"),
            entry = GlossaryEntry(
                term = "SFC (sfc /scannow)",
                plainExplanation = "Herramienta integrada en Windows que revisa uno por uno los archivos esenciales del sistema operativo y repara automáticamente los que estén corruptos."
            )
        ),
        GlossaryRule(
            keywords = listOf("dism"),
            entry = GlossaryEntry(
                term = "DISM",
                plainExplanation = "Herramienta avanzada de Windows que repara el almacén interno del sistema (la 'copia maestra'). Se usa cuando SFC no logra reparar los archivos por sí solo."
            )
        ),
        GlossaryRule(
            keywords = listOf("chkdsk"),
            entry = GlossaryEntry(
                term = "CHKDSK",
                plainExplanation = "Comando de Windows que revisa errores en la estructura de carpetas (NTFS) del disco y aísla zonas dañadas para evitar pérdidas de datos."
            )
        ),
        GlossaryRule(
            keywords = listOf("nvme"),
            entry = GlossaryEntry(
                term = "SSD NVMe",
                plainExplanation = "Disco de estado sólido ultrarrápido con forma de tarjeta alargada que se conecta directo al procesador mediante líneas PCIe (mucho más rápido que un disco SATA tradicional)."
            )
        ),
        GlossaryRule(
            keywords = listOf("m.2"),
            entry = GlossaryEntry(
                term = "Puerto M.2",
                plainExplanation = "Ranura pequeña horizontal en la placa madre donde se atornillan SSD modernos o tarjetas Wi-Fi."
            )
        ),
        GlossaryRule(
            keywords = listOf("sata"),
            entry = GlossaryEntry(
                term = "SATA",
                plainExplanation = "Interfaz clásica de conexión para discos duros mecánicos o SSD de 2.5 pulgadas mediante cable de datos y energía."
            )
        ),
        GlossaryRule(
            keywords = listOf("ahci", "vmd", "rst", "raid"),
            entry = GlossaryEntry(
                term = "Modo AHCI / Intel VMD / RAID",
                plainExplanation = "Forma en que la BIOS se comunica con el SSD. Si se reinicia la pila BIOS o cambia entre AHCI e Intel VMD/RAID, Windows no reconoce el disco al arrancar y lanza pantalla azul 0x7B."
            )
        ),
        GlossaryRule(
            keywords = listOf("uefi", "efi", "bcdboot", "bcd", "gpt"),
            entry = GlossaryEntry(
                term = "UEFI / Partición EFI / BCD",
                plainExplanation = "UEFI es el menú moderno de arranque del equipo; EFI es una partición pequeña oculta (~100 MB) que guarda el arrancador; BCD es la lista que le indica a la PC en qué carpeta está Windows."
            )
        ),
        GlossaryRule(
            keywords = listOf("bios", "cmos", "cr2032"),
            entry = GlossaryEntry(
                term = "BIOS / CMOS (Pila CR2032)",
                plainExplanation = "BIOS es el primer programa que despierta los componentes al pulsar el botón de encendido. CMOS es la memoria donde guarda tus ajustes gracias a la pila redonda de 3V (CR2032)."
            )
        ),
        GlossaryRule(
            keywords = listOf("xmp", "docp", "expo", "imc"),
            entry = GlossaryEntry(
                term = "XMP / EXPO y IMC",
                plainExplanation = "XMP (Intel) o EXPO (AMD) son ajustes automáticos para acelerar la memoria RAM por encima de su velocidad base. El IMC es el controlador dentro del procesador que maneja la RAM; si el perfil es muy agresivo causa pantallas azules."
            )
        ),
        GlossaryRule(
            keywords = listOf("memtest", "dram", "so-dimm", "dimm", "vddq"),
            entry = GlossaryEntry(
                term = "SO-DIMM / DIMM / VDDQ",
                plainExplanation = "DIMM es la memoria RAM larga de PC de escritorio; SO-DIMM es la memoria RAM corta de laptop. VDDQ es el voltaje que la alimenta (1.2V en DDR4, 1.1V en DDR5, 1.35V en DDR3L)."
            )
        ),
        GlossaryRule(
            keywords = listOf("minidump", ".sys", "irql", "kernel"),
            entry = GlossaryEntry(
                term = "Kernel / IRQL / Minidump (.sys)",
                plainExplanation = "Kernel es el corazón de Windows; IRQL es el nivel de prioridad con que un componente pide turno al procesador; Minidump es el archivo de registro donde queda grabado qué archivo controlador (.sys) provocó el pantallazo azul."
            )
        ),
        GlossaryRule(
            keywords = listOf("ddu"),
            entry = GlossaryEntry(
                term = "DDU (Display Driver Uninstaller)",
                plainExplanation = "Programa gratuito que desinstala por completo y sin basura previa los controladores de la tarjeta gráfica (Nvidia, AMD o Intel) para hacer una instalación limpia desde cero."
            )
        ),
        GlossaryRule(
            keywords = listOf("modo seguro"),
            entry = GlossaryEntry(
                term = "Modo Seguro de Windows",
                plainExplanation = "Modo de arranque ligero de Windows que solo carga lo indispensable. Si el equipo deja de dar pantalla azul en Modo Seguro, confirma casi al 100% que el fallo es un driver o programa, no hardware roto."
            )
        ),
        GlossaryRule(
            keywords = listOf("tdr", "vram", "bga"),
            entry = GlossaryEntry(
                term = "TDR / VRAM / Soldadura BGA",
                plainExplanation = "TDR es el límite de 2 segundos que Windows espera cuando la tarjeta gráfica se congela; VRAM es la memoria propia de la GPU; BGA son las diminutas bolitas de soldadura debajo del chip gráfico que pueden fisurarse por exceso de calor."
            )
        ),
        GlossaryRule(
            keywords = listOf("whea", "pcie"),
            entry = GlossaryEntry(
                term = "WHEA / Bus PCIe",
                plainExplanation = "WHEA indica un fallo físico real detectado directamente por el procesador o la placa. PCIe es la autopista de datos que conecta la tarjeta gráfica y los SSD NVMe directamente con el procesador."
            )
        ),
        GlossaryRule(
            keywords = listOf("vrm", "mosfet", "vcore"),
            entry = GlossaryEntry(
                term = "VRM / MOSFET / VCore",
                plainExplanation = "El VRM es la fuente interna de la placa que reduce los 12V o 19V al voltaje exacto del CPU (llamado VCore, ~1.0V). Los MOSFET son los transistores de potencia encargados de conmutar esa energía."
            )
        ),
        GlossaryRule(
            keywords = listOf("vin", "19v", "alw", "3.3v", "5v"),
            entry = GlossaryEntry(
                term = "VIN (19V) y Líneas ALW (3.3V / 5V)",
                plainExplanation = "VIN es el voltaje principal que entra desde el cargador a toda la placa (19V–20V). ALW ('Always') son los 3.3V y 5V que deben estar presentes siempre desde que conectas el cargador, incluso con la laptop apagada."
            )
        ),
        GlossaryRule(
            keywords = listOf("modo diodo", "impedancia", "corto"),
            entry = GlossaryEntry(
                term = "Modo Diodo vs. Baja Impedancia",
                plainExplanation = "Con el equipo sin corriente, el Modo Diodo mide si una línea está aterrizada a tierra (corto real ~0.000V) o normal (~0.300V–0.600V). Atención: el CPU y GPU tienen resistencia muy baja de fábrica (~0.005V–0.050V) y eso NO es corto."
            )
        ),
        GlossaryRule(
            keywords = listOf("ec", "kbc", "super i/o"),
            entry = GlossaryEntry(
                term = "EC / Super I/O / KBC",
                plainExplanation = "Microcontrolador vigilante en la placa madre que lee el botón de encendido, teclado, sensor de tapa, batería y decide cuándo autorizar que enciendan las fuentes internas."
            )
        ),
        GlossaryRule(
            keywords = listOf("spi", "ch341a", "checksum"),
            entry = GlossaryEntry(
                term = "Chip SPI BIOS y Programador CH341A",
                plainExplanation = "Chip pequeño de 8 patitas donde vive la BIOS. Si su contenido se corrompe (checksum inválido) y el equipo no da imagen, se desolda o se conecta con pinza a un programador USB CH341A para grabarle un archivo limpio (.bin)."
            )
        ),
        GlossaryRule(
            keywords = listOf("edp", "backlight", "lcdvdd", "bklt"),
            entry = GlossaryEntry(
                term = "Cable eDP y Circuito Backlight",
                plainExplanation = "eDP es el conector de video hacia la pantalla de la laptop. Backlight son los 19V que encienden las luces LED traseras de la pantalla (si falla, ves imagen muy oscura al alumbrar con una linterna)."
            )
        ),
        GlossaryRule(
            keywords = listOf("usb-c pd", "cd3215", "cd3217", "ppbus"),
            entry = GlossaryEntry(
                term = "USB-C PD / CD3215 / PPBUS_G3H",
                plainExplanation = "En carga USB-C moderna, el chip controlador (ej. CD3215/CD3217) negocia con el cargador para subir de 5V a 20V. PPBUS_G3H es la línea de energía principal (~12.6V) en MacBook."
            )
        ),
        GlossaryRule(
            keywords = listOf("verifier", "pool"),
            entry = GlossaryEntry(
                term = "Pool de Memoria / Driver Verifier",
                plainExplanation = "El Pool es la zona de memoria RAM compartida donde trabajan los controladores del sistema. Driver Verifier es una herramienta estricta que vigila drivers fallidos, pero si queda activada puede causar reinicios en bucle."
            )
        ),
        GlossaryRule(
            keywords = listOf("ntfs", "pagefile", "paginación"),
            entry = GlossaryEntry(
                term = "NTFS / Archivo de Paginación (Pagefile)",
                plainExplanation = "NTFS es el formato con el que Windows organiza carpetas en el disco. Pagefile es un archivo oculto que funciona como extensión de emergencia de la memoria RAM."
            )
        ),
        GlossaryRule(
            keywords = listOf("pch", "chipset", "rtc", "32.768"),
            entry = GlossaryEntry(
                term = "PCH / Chipset / Cristal RTC",
                plainExplanation = "El PCH es el chip coordinador de puertos USB, red y discos en la placa madre. El cristal de 32.768 kHz marca el pulso del reloj interno necesario para iniciar la secuencia de encendido."
            )
        ),
        GlossaryRule(
            keywords = listOf("throttling", "hwinfo", "occt", "furmark"),
            entry = GlossaryEntry(
                term = "Throttling / HWiNFO64 / OCCT",
                plainExplanation = "Throttling es cuando el procesador baja su potencia por exceso de calor. HWiNFO64 muestra todas las temperaturas y voltajes en vivo; OCCT estresa CPU, RAM y fuente para confirmar si son estables."
            )
        )
    )

    fun extractFromText(
        vararg texts: String,
        explicitEntries: List<GlossaryEntry> = emptyList(),
        maxEntries: Int = 10
    ): List<GlossaryEntry> {
        val combined = texts.joinToString("\n").lowercase()
        val result = linkedMapOf<String, GlossaryEntry>()

        explicitEntries.forEach { entry ->
            val key = entry.term.substringBefore("(").trim().lowercase()
            result[key] = entry
        }

        for (rule in rules) {
            if (result.size >= maxEntries) break
            val matched = rule.keywords.any { kw -> combined.contains(kw) }
            if (matched) {
                val key = rule.entry.term.substringBefore("(").trim().lowercase()
                if (!result.containsKey(key)) {
                    result[key] = rule.entry
                }
            }
        }
        return result.values.toList()
    }

    /**
     * Parsea líneas de la sección 7 generada por IA ("Término: explicación") y las fusiona
     * con el diccionario local offline.
     */
    fun parseAndMergeGlossary(
        aiSectionText: String?,
        fullDiagnosisText: String,
        maxEntries: Int = 12
    ): List<GlossaryEntry> {
        val parsedFromAi = mutableListOf<GlossaryEntry>()
        if (!aiSectionText.isNullOrBlank()) {
            aiSectionText.lines().forEach { raw ->
                val clean = raw.trim()
                    .removePrefix("-")
                    .removePrefix("•")
                    .removePrefix("*")
                    .replace("**", "")
                    .trim()
                val colonIdx = clean.indexOf(':')
                if (colonIdx in 2..48) {
                    val term = clean.substring(0, colonIdx).trim()
                    val desc = clean.substring(colonIdx + 1).trim()
                    if (term.isNotBlank() && desc.length >= 8) {
                        parsedFromAi.add(GlossaryEntry(term = term, plainExplanation = desc))
                    }
                }
            }
        }
        return extractFromText(
            fullDiagnosisText,
            explicitEntries = parsedFromAi,
            maxEntries = maxEntries
        )
    }
}
