package com.example.data

import com.example.model.BiosKeyEntry
import com.example.model.MultimeterGuideItem
import com.example.model.VoltageRail
import com.example.model.WindowsCommandItem

object OfflineWorkshopManualData {

    val voltageRails: List<VoltageRail> = listOf(
        // Fuente ATX
        VoltageRail(
            railName = "+12V (Amarillo)",
            nominalVoltage = "+12.00 V",
            toleranceRange = "11.40 V – 12.60 V (±5%)",
            diodeOrResistance = "> 100 Ω a GND (en placa)",
            originStage = "Pines ATX 24p (10,11), CPU 4/8p, PCIe 6/8p",
            symptomsIfMissing = "Ventiladores no giran, sin VCore ni GPU, reinicios bajo carga 3D.",
            group = "Fuente ATX (Desktop)"
        ),
        VoltageRail(
            railName = "+5V (Rojo) / +5VSB (Violeta)",
            nominalVoltage = "+5.00 V",
            toleranceRange = "4.75 V – 5.25 V (±5%)",
            diodeOrResistance = "> 40 Ω a GND",
            originStage = "+5VSB Pin 9 (standby siempre activo), +5V Pines 4,6,21,22,23",
            symptomsIfMissing = "Sin +5VSB el equipo está totalmente muerto; sin +5V fallan puertos USB y discos SATA.",
            group = "Fuente ATX (Desktop)"
        ),
        VoltageRail(
            railName = "+3.3V (Naranja)",
            nominalVoltage = "+3.30 V",
            toleranceRange = "3.14 V – 3.47 V (±5%)",
            diodeOrResistance = "> 30 Ω a GND",
            originStage = "ATX 24p Pines 1, 2, 12, 13",
            symptomsIfMissing = "No detecta M.2 NVMe, fallas de chipset PCH y tarjetas PCIe.",
            group = "Fuente ATX (Desktop)"
        ),
        VoltageRail(
            railName = "PS_ON# (Verde) y PWR_OK (Gris)",
            nominalVoltage = "PS_ON: 3.3-5V->0V | PG: +5.0V",
            toleranceRange = "PWR_OK: 100-500 ms tras estabilizar",
            diodeOrResistance = "Pulso a GND en Pin 16 arranca fuente",
            originStage = "Pin 16 (Verde) y Pin 8 (Gris)",
            symptomsIfMissing = "Si PWR_OK está bajo (<2.4V), la placa gira ventiladores pero jamás da video.",
            group = "Fuente ATX (Desktop)"
        ),
        // Líneas principales Laptop
        VoltageRail(
            railName = "VIN / B+ / DC_IN",
            nominalVoltage = "19.0 V – 20.0 V",
            toleranceRange = "18.5 V – 20.5 V",
            diodeOrResistance = "Modo diodo > 0.350 V (nunca < 0.050 V)",
            originStage = "Salida de los 2 MOSFETs de entrada tras conector DC / USB-C PD",
            symptomsIfMissing = "Equipo totalmente muerto, 0 mA en fuente o cargador apagando LED por corto.",
            group = "Placa Madre Laptop"
        ),
        VoltageRail(
            railName = "+3.3V_ALW / +5V_ALW",
            nominalVoltage = "3.30 V y 5.00 V",
            toleranceRange = "±3%",
            diodeOrResistance = "Modo diodo > 0.200 V (3.3V) y > 0.300 V (5V)",
            originStage = "Conversor Buck primario (TPS51225 / RT8205 / SY8286)",
            symptomsIfMissing = "Sin LED de carga, EC apagado, botón Power sin 3.3V.",
            group = "Placa Madre Laptop"
        ),
        VoltageRail(
            railName = "VDDQ / VTT (Memoria RAM)",
            nominalVoltage = "DDR3L: 1.35V | DDR4: 1.20V | DDR5: 1.10V",
            toleranceRange = "±3%",
            diodeOrResistance = "Modo diodo 0.080 V – 0.250 V",
            originStage = "Bobina de fuente RAM (estado S3)",
            symptomsIfMissing = "Enciende LED/ventilador pero no da video y suele emitir código de error RAM.",
            group = "Placa Madre Laptop"
        ),
        VoltageRail(
            railName = "VCORE / VCCGT (CPU / GPU)",
            nominalVoltage = "0.65 V – 1.35 V",
            toleranceRange = "Dinámico (controlado por SVID)",
            diodeOrResistance = "Impedancia muy baja normal: 1.5 Ω – 25 Ω (no confundir con corto)",
            originStage = "Fases PWM multifase (DrMOS / MOSFETs) en estado S0",
            symptomsIfMissing = "Enciende ventilador y se apaga o queda girando sin video (0.20A-0.45A fijos).",
            group = "Placa Madre Laptop"
        )
    )

    val multimeterGuides: List<MultimeterGuideItem> = listOf(
        MultimeterGuideItem(
            modeName = "Modo Continuidad (Beeper)",
            symbol = ")))",
            whenToUse = "Verificar fusibles, pistas abiertas, cables flex, interruptores y cortos francos a tierra (< 30-50 Ω según multímetro).",
            safetyRule = "SIEMPRE sin energía (sin batería ni cargador). Descarga capacitores antes de medir.",
            expectedValues = "0.00 Ω a 0.5 Ω en fusibles y bobinas sanas; OL (Open Loop) entre rieles positivos y GND.",
            steps = listOf(
                "Coloca la perilla en el símbolo de sonido/continuidad.",
                "Junta ambas puntas para confirmar que pita y marca ~0.0 Ω.",
                "Mide fusibles de entrada/backlight en ambos extremos: debe pitar.",
                "¡Cuidado! No uses el pitido en bobinas de VCore o GPU porque su impedancia natural baja (2-10 Ω) hará pitar el multímetro sin estar en corto."
            )
        ),
        MultimeterGuideItem(
            modeName = "Modo Diodo (Caída de Tensión)",
            symbol = "->|-",
            whenToUse = "Detectar cortos reales o líneas abiertas en B+, 3.3V ALW, puertos USB (D+/D-), HDMI/eDP y MOSFETs.",
            safetyRule = "SIEMPRE sin energía y sin batería. Punta ROJA a tierra (chasis/tornillo) y punta NEGRA al punto de prueba (polarización inversa).",
            expectedValues = "Líneas de datos USB: 0.450V–0.750V iguales en D+ y D-. 3.3V ALW: >0.200V. 19V VIN: >0.350V. <0.015V = corto franco.",
            steps = listOf(
                "Pon el selector en símbolo de Diodo.",
                "Coloca la punta ROJA fija en una tierra metálica confiable (conector HDMI o tornillo).",
                "Toca con la punta NEGRA cada bobina principal y anota el valor en mV.",
                "Compara líneas pares (D+ vs D-, líneas eDP): una diferencia >15% o lectura 0.000V delata chip quemado."
            )
        ),
        MultimeterGuideItem(
            modeName = "Voltaje DC (Corriente Continua)",
            symbol = "V⎓",
            whenToUse = "Verificar secuencia de encendido: 19V tras MOSFETs de entrada, 3.3V/5V ALW, botón Power, BIOS pin 8 y VCore.",
            safetyRule = "Punta NEGRA a tierra (chasis); punta ROJA al punto a medir. Evita resbalones entre pines de ICs para no provocar cortos.",
            expectedValues = "Cargador: 19V-20V | Botón Power: 3.3V (cae a 0V al pulsar) | BIOS Pin 8: 3.3V o 1.8V.",
            steps = listOf(
                "Selecciona rango DC (20V o Auto).",
                "Conecta punta negra con pinza caimán a tierra para liberar una mano.",
                "Mide primero entrada DC, luego salida del segundo MOSFET, bobinas 3.3V/5V y finalmente bobinas secundarias tras pulsar Power."
            )
        )
    )

    val biosKeys: List<BiosKeyEntry> = listOf(
        BiosKeyEntry("HP", "F10 (o Esc -> F10)", "F9", "F11 (Win+B para BIOS)", "F2", "En modelos recientes pulsa Esc al encender para ver el menú completo."),
        BiosKeyEntry("Dell", "F2", "F12", "SupportAssist / Ctrl+Esc", "F12 -> Diagnostics", "Ctrl+Esc con cargador conectado activa recuperación de BIOS en Latitude/Inspiron."),
        BiosKeyEntry("Lenovo", "F2 / Fn+F2 / F1 (ThinkPad)", "F12 / Fn+F12", "Botón Novo (pinhole)", "F10 (ThinkPad)", "En IdeaPad/Legion con el equipo apagado, presiona el pinhole lateral Novo."),
        BiosKeyEntry("Asus", "F2 (Laptops) / Del (Desktop)", "Esc (o F8)", "F9", "MyASUS in UEFI (F2)", "Si tiene Fast Boot, mantén Shift al reiniciar desde Windows."),
        BiosKeyEntry("Acer", "F2 (o Del)", "F12 (activar en BIOS)", "Alt + F10", "N/A", "El Boot Menu F12 suele venir deshabilitado de fábrica; actívalo en pestaña Main."),
        BiosKeyEntry("MSI", "Delete (Supr)", "F11", "F3", "N/A", "En laptops MSI modernas, F3 lanza MSI Recovery Manager."),
        BiosKeyEntry("Gigabyte", "Delete (Supr)", "F12", "F9 (en laptops)", "N/A", "Q-Flash para actualizar BIOS directamente está en F8 dentro del BIOS."),
        BiosKeyEntry("Apple Mac", "N/A (UEFI cerrado)", "Mantener Option (Alt) / Power en Apple Silicon", "Cmd + R (Intel) / Mantener Power (M1-M4)", "Mantener D al encender", "En Mac con chip M1/M2/M3/M4 mantén presionado el botón de encendido hasta ver 'Cargando opciones'.")
    )

    val windowsCommands: List<WindowsCommandItem> = listOf(
        WindowsCommandItem(
            id = "cmd_sfc",
            command = "sfc /scannow",
            category = "Integridad de Sistema",
            summary = "Escanea todos los archivos protegidos del sistema Windows y reemplaza las versiones corruptas desde la caché local WinSxS.",
            parameters = listOf(
                "sfc" to "System File Checker (Comprobador de archivos de sistema).",
                "/scannow" to "Analiza inmediatamente todos los archivos protegidos del sistema y los repara automáticamente."
            ),
            scenario = "Pantallazos azules por DLLs dañadas, Menú Inicio bloqueado o errores tras cortes de energía."
        ),
        WindowsCommandItem(
            id = "cmd_dism",
            command = "DISM /Online /Cleanup-Image /RestoreHealth",
            category = "Imagen de Windows",
            summary = "Repara el almacén de componentes (WinSxS) descargando archivos sanos desde Windows Update cuando SFC no logra reparar.",
            parameters = listOf(
                "/Online" to "Aplica la operación sobre el sistema operativo actualmente en ejecución.",
                "/Cleanup-Image" to "Indica tareas de mantenimiento sobre la imagen de Windows.",
                "/RestoreHealth" to "Busca corrupción en el almacén de componentes y repara automáticamente."
            ),
            scenario = "Ejecutar antes o después de sfc /scannow cuando SFC reporta que no pudo reparar algunos archivos."
        ),
        WindowsCommandItem(
            id = "cmd_bcdboot",
            command = "bcdboot C:\\Windows /s S: /f UEFI",
            category = "Reparación de Arranque",
            summary = "Recrea por completo los archivos de arranque EFI y la base de datos BCD en la partición de sistema EFI asignada a S:.",
            parameters = listOf(
                "C:\\Windows" to "Ruta de la carpeta Windows instalada en el disco.",
                "/s S:" to "Letra asignada previamente en diskpart a la partición EFI (FAT32 ~100MB).",
                "/f UEFI" to "Especifica tipo de firmware (UEFI, BIOS o ALL)."
            ),
            scenario = "Error 0xc000000f, 'Bootrec /fixboot acceso denegado' o bucle de reparación tras clonar disco."
        ),
        WindowsCommandItem(
            id = "cmd_chkdsk",
            command = "chkdsk C: /f /r",
            category = "Disco y Sistema de Archivos",
            summary = "Verifica la integridad lógica del sistema de archivos NTFS, corrige errores y localiza sectores físicos defectuosos recuperando información legible.",
            parameters = listOf(
                "C:" to "Letra de la unidad a comprobar.",
                "/f" to "Corrige errores lógicos del sistema de archivos.",
                "/r" to "Localiza sectores defectuosos e intenta recuperar datos legibles (implica /f)."
            ),
            scenario = "BSOD UNMOUNTABLE_BOOT_VOLUME, NTFS_FILE_SYSTEM o lentitud extrema por sectores pendientes."
        ),
        WindowsCommandItem(
            id = "cmd_battery",
            command = "powercfg /batteryreport /output C:\\battery_report.html",
            category = "Energía y Batería",
            summary = "Genera un informe HTML detallado con capacidad de diseño original vs capacidad actual de carga, historial de ciclos y caídas de voltaje.",
            parameters = listOf(
                "/batteryreport" to "Recopila telemetría histórica de batería registrada por Windows.",
                "/output C:\\battery_report.html" to "Guarda el reporte directamente en C: para abrirlo con el navegador."
            ),
            scenario = "Evaluar desgaste real de batería frente al cliente antes de cotizar reemplazo."
        ),
        WindowsCommandItem(
            id = "cmd_diskpart",
            command = "diskpart -> list disk -> select disk X -> list vol",
            category = "Particionado y Diagnóstico",
            summary = "Utilidad interactiva de línea de comandos para inspeccionar tablas GPT/MBR, asignar letra a partición EFI o limpiar discos con 'clean'.",
            parameters = listOf(
                "list disk" to "Muestra discos físicos y si usan tabla GPT (*).",
                "select disk X" to "Selecciona el disco objetivo X.",
                "list vol" to "Lista volúmenes, letras, sistema de archivos (FAT32/NTFS) y tamaños.",
                "assign letter=S" to "Asigna letra temporal S: a la partición EFI para ejecutar bcdboot."
            ),
            scenario = "Preparar unidad EFI antes de bcdboot o eliminar particiones protegidas."
        ),
        WindowsCommandItem(
            id = "cmd_netsh",
            command = "netsh winsock reset && netsh int ip reset && ipconfig /flushdns",
            category = "Red y Conectividad",
            summary = "Restablece el catálogo Winsock, la pila TCP/IP y limpia la caché DNS sin reinstalar Windows.",
            parameters = listOf(
                "winsock reset" to "Reconstruye entradas de sockets dañadas por VPN o malware.",
                "int ip reset" to "Reinicia parámetros de interfaz TCP/IP a valores limpios.",
                "/flushdns" to "Purga caché local de resolución de nombres."
            ),
            scenario = "Equipos conectados al Wi-Fi/Ethernet que muestran 'Sin acceso a internet' tras desinstalar antivirus/VPN."
        )
    )
}
