package com.example.data

import com.example.model.EncyclopediaCategory
import com.example.model.EncyclopediaItem
import com.example.model.SeverityLevel

object OfflineBsodData {
    val items: List<EncyclopediaItem> = listOf(
        EncyclopediaItem(
            id = "bsod_01",
            category = EncyclopediaCategory.BSOD,
            code = "0x000000EF",
            title = "CRITICAL_PROCESS_DIED",
            vendor = "Windows 10 / 11",
            meaning = "Un proceso crítico del núcleo (csrss.exe, wininit.exe, smss.exe o services.exe) terminó inesperadamente y el kernel detuvo el sistema.",
            failingComponent = "SSD/NVMe con sectores defectuosos, archivos de sistema corruptos o controlador de almacenamiento.",
            solutionSteps = listOf(
                "Revisar salud SMART del SSD/NVMe con CrystalDiskInfo (atributos 05, C5, C6 o Media Errors).",
                "Ejecutar desde WinRE: sfc /scannow /offbootdir=C:\\ /offwindir=C:\\Windows.",
                "Ejecutar DISM /Image:C:\\ /Cleanup-Image /RestoreHealth.",
                "Probar el SSD en otro puerto M.2 o verificar falsos contactos."
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "bsod_02",
            category = EncyclopediaCategory.BSOD,
            code = "0x0000007B",
            title = "INACCESSIBLE_BOOT_DEVICE",
            vendor = "Windows 10 / 11",
            meaning = "El kernel perdió acceso a la partición de arranque durante el inicio porque el controlador SATA/NVMe/VMD no coincide o el SSD falló.",
            failingComponent = "Configuración BIOS AHCI vs RAID/Intel VMD, SSD NVMe intermitente o tabla BCD dañada.",
            solutionSteps = listOf(
                "Verificar en BIOS si Intel VMD / RAID On cambió a AHCI (o viceversa) tras reset de CMOS.",
                "Inyectar driver Intel RST/VMD si es laptop Intel 11va gen en adelante.",
                "Reconstruir arranque EFI con bcdboot C:\\Windows /s S: /f UEFI.",
                "Comprobar temperatura o desconexión intermitente del SSD."
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "bsod_03",
            category = EncyclopediaCategory.BSOD,
            code = "0x0000001A",
            title = "MEMORY_MANAGEMENT",
            vendor = "Windows 10 / 11",
            meaning = "Error grave en la gestión de páginas de memoria física o virtual detectado por el administrador de memoria del kernel.",
            failingComponent = "Módulo de memoria RAM defectuoso, perfil XMP/EXPO inestable o ranura DIMM sucia.",
            solutionSteps = listOf(
                "Limpiar contactos dorados de la RAM con alcohol isopropílico o goma blanca.",
                "Probar un módulo a la vez y pasar MemTest86 completo (mínimo 2 pasadas).",
                "Desactivar XMP/DOCP en BIOS para descartar inestabilidad del IMC.",
                "Si ocurre en laptop con RAM soldada, probar deshabilitar canal o revisar líneas VDDQ."
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "bsod_04",
            category = EncyclopediaCategory.BSOD,
            code = "0x000000D1",
            title = "DRIVER_IRQL_NOT_LESS_OR_EQUAL",
            vendor = "Windows 10 / 11",
            meaning = "Un controlador en modo kernel intentó acceder a memoria paginable con un nivel de interrupción (IRQL) demasiado alto.",
            failingComponent = "Controlador de red (Realtek/Intel/MediaTek Wi-Fi), controlador de almacenamiento o chip Wi-Fi en corto parcial.",
            solutionSteps = listOf(
                "Identificar el archivo .sys culpable (ej. rtwlane.sys, storport.sys, nvlddmkm.sys) en el minidump.",
                "Actualizar o revertir el driver específico desde Modo Seguro.",
                "Si señala tarjeta Wi-Fi M.2, retirarla físicamente y probar estabilidad."
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "bsod_05",
            category = EncyclopediaCategory.BSOD,
            code = "0x00000116",
            title = "VIDEO_TDR_FAILURE",
            vendor = "Windows / GPU",
            meaning = "El controlador de pantalla (GPU) dejó de responder y Windows no logró reiniciarlo dentro del tiempo límite TDR (2 segundos).",
            failingComponent = "GPU dedicada (soldadura fría BGA, VRAM defectuosa), driver corrupto (nvlddmkm.sys / amdkmdag.sys) o sobrecalentamiento.",
            solutionSteps = listOf(
                "Desinstalar drivers de video con DDU (Display Driver Uninstaller) en Modo Seguro e instalar versión WHQL limpia.",
                "Monitorear temperatura de GPU y HotSpot con HWiNFO64 o FurMark.",
                "Verificar fuente de poder (línea +12V PCIe) en PC de escritorio.",
                "Si persiste tras formateo limpio, sospechar falla física de VRAM o BGA del chip gráfico."
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "bsod_06",
            category = EncyclopediaCategory.BSOD,
            code = "0x00000119",
            title = "VIDEO_SCHEDULER_INTERNAL_ERROR",
            vendor = "Windows / GPU",
            meaning = "El programador de video detectó una violación fatal de sincronización o corrupción de paquetes enviados a la GPU.",
            failingComponent = "Driver de video, cable/riser PCIe, GPU dedicada o corrupción de archivos DirectX.",
            solutionSteps = listOf(
                "Limpiar controlador con DDU e instalar driver oficial del fabricante de laptop o GPU.",
                "Ejecutar sfc /scannow para reparar binarios de DirectX.",
                "En PC con riser PCIe 4.0, forzar PCIe Gen 3 en BIOS para probar estabilidad."
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "bsod_07",
            category = EncyclopediaCategory.BSOD,
            code = "0x0000009F",
            title = "DRIVER_POWER_STATE_FAILURE",
            vendor = "Windows 10 / 11",
            meaning = "Un controlador no completó la transición de energía (suspensión, hibernación o apagado) en el tiempo esperado.",
            failingComponent = "Controlador ACPI/Chipset, tarjeta Wi-Fi/Bluetooth, GPU híbrida (Optimus) o puerto USB con fuga.",
            solutionSteps = listOf(
                "Desactivar Inicio Rápido (Fast Startup) y suspensión selectiva USB en Opciones de Energía.",
                "Actualizar BIOS y drivers Intel Management Engine / AMD Chipset.",
                "Probar desconectar periféricos USB y retirar módulo Wi-Fi para aislar el dispositivo bloqueado."
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "bsod_08",
            category = EncyclopediaCategory.BSOD,
            code = "0x00000133",
            title = "DPC_WATCHDOG_VIOLATION",
            vendor = "Windows 10 / 11",
            meaning = "Una llamada de procedimiento diferido (DPC) tardó demasiado tiempo en ejecutarse, congelando un núcleo de CPU.",
            failingComponent = "Firmware de SSD desactualizado, controlador SATA/NVMe, tarjeta de red o SSD degradado con latencias altas.",
            solutionSteps = listOf(
                "Verificar latencia y salud del SSD con CrystalDiskInfo / Victoria SSD.",
                "Actualizar firmware del SSD y controlador AHCI/NVMe estándar de Microsoft.",
                "Revisar si el equipo tiene conflictos con software RGB o antivirus de terceros."
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "bsod_09",
            category = EncyclopediaCategory.BSOD,
            code = "0x000000F4",
            title = "CRITICAL_OBJECT_TERMINATION",
            vendor = "Windows 7 / 10 / 11",
            meaning = "Un proceso o hilo esencial del sistema fue finalizado abruptamente, casi siempre por pérdida de comunicación con el disco del sistema.",
            failingComponent = "Cable SATA defectuoso, disco duro con sectores reasignados o SSD que desaparece al calentarse.",
            solutionSteps = listOf(
                "Cambiar cable SATA y puerto en placa base (o reinsertar SSD M.2).",
                "Revisar SMART y ejecutar prueba de superficie en Victoria HDD/SSD.",
                "Verificar que la línea +5V/+3.3V hacia la unidad sea estable."
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "bsod_10",
            category = EncyclopediaCategory.BSOD,
            code = "0x00000124",
            title = "WHEA_UNCORRECTABLE_ERROR",
            vendor = "Hardware / CPU",
            meaning = "Error fatal de hardware reportado directamente por la arquitectura de errores de hardware de Windows (CPU, caché, bus PCIe o VRM).",
            failingComponent = "CPU degradado/sobrecalentado, voltaje VCore insuficiente, VRM de placa madre inestable o SSD NVMe con falla en bus PCIe.",
            solutionSteps = listOf(
                "Quitar cualquier overclock/undervolt y restaurar BIOS a valores de fábrica.",
                "Revisar temperaturas de CPU y VRM bajo carga con OCCT.",
                "Probar otro SSD NVMe (muchos Ryzen/Intel lanzan 0x124 cuando el controlador del NVMe falla en PCIe).",
                "Medir estabilidad del riel VCore y revisar capacitores del VRM."
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "bsod_11",
            category = EncyclopediaCategory.BSOD,
            code = "0x0000003B",
            title = "SYSTEM_SERVICE_EXCEPTION",
            vendor = "Windows 10 / 11",
            meaning = "Ocurrió una excepción no controlada al ejecutar una rutina de código no privilegiado a código privilegiado del kernel.",
            failingComponent = "Driver de video o audio incompatible, RAM con errores intermitentes o sistema de archivos dañado.",
            solutionSteps = listOf(
                "Ejecutar sfc /scannow y DISM /RestoreHealth.",
                "Actualizar drivers de video/chipset y comprobar memoria con MemTest86.",
                "Deshabilitar temporalmente software de virtualización o overlays."
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "bsod_12",
            category = EncyclopediaCategory.BSOD,
            code = "0x00000050",
            title = "PAGE_FAULT_IN_NONPAGED_AREA",
            vendor = "Windows 10 / 11",
            meaning = "El sistema intentó leer una dirección de memoria inválida en el área no paginable del kernel.",
            failingComponent = "RAM defectuosa, caché L2/L3 de CPU, antivirus corrupto o driver incompatible.",
            solutionSteps = listOf(
                "Ejecutar MemTest86 por módulo individual.",
                "Ejecutar chkdsk C: /f /r para descartar corrupción en archivo de paginación (pagefile.sys).",
                "Revisar el módulo .sys indicado en pantalla azul o minidump."
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "bsod_13",
            category = EncyclopediaCategory.BSOD,
            code = "0x0000000A",
            title = "IRQL_NOT_LESS_OR_EQUAL",
            vendor = "Windows 10 / 11",
            meaning = "El kernel o un driver intentó acceder a una dirección de memoria protegida o inválida con IRQL elevado.",
            failingComponent = "Módulo RAM defectuoso, controlador desactualizado o voltaje RAM/CPU inestable.",
            solutionSteps = listOf(
                "Probar módulos de RAM por separado y limpiar zócalos.",
                "Actualizar drivers de red, audio y chipset.",
                "Ejecutar Diagnóstico de Memoria de Windows o MemTest86."
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "bsod_14",
            category = EncyclopediaCategory.BSOD,
            code = "0x0000001E",
            title = "KMODE_EXCEPTION_NOT_HANDLED",
            vendor = "Windows 10 / 11",
            meaning = "Un programa o controlador en modo kernel generó una excepción que el manejador de errores no pudo capturar.",
            failingComponent = "Driver defectuoso (red, touchpad, GPU), RAM con fallas o BIOS desactualizada.",
            solutionSteps = listOf(
                "Arrancar en Modo Seguro para confirmar si el fallo desaparece (si desaparece, es driver).",
                "Desactivar Inicio Rápido y actualizar BIOS.",
                "Verificar RAM con MemTest86."
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "bsod_15",
            category = EncyclopediaCategory.BSOD,
            code = "0x0000007E",
            title = "SYSTEM_THREAD_EXCEPTION_NOT_HANDLED",
            vendor = "Windows 10 / 11",
            meaning = "Un hilo del sistema generó una excepción no capturada durante el arranque o ejecución.",
            failingComponent = "Controlador gráfico, driver de almacenamiento, falta de espacio en disco o BIOS antigua.",
            solutionSteps = listOf(
                "Revisar qué archivo .sys acompaña el error (ej. igdkmd64.sys, ACPI.sys).",
                "Liberar al menos 15 GB en la unidad C: y actualizar drivers.",
                "Si indica ACPI.sys, actualizar BIOS o revisar sensor/IC de batería."
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "bsod_16",
            category = EncyclopediaCategory.BSOD,
            code = "0x000000ED",
            title = "UNMOUNTABLE_BOOT_VOLUME",
            vendor = "Windows 10 / 11",
            meaning = "Windows no puede montar el volumen de arranque por daños lógicos en NTFS o falla física del disco.",
            failingComponent = "Sistema de archivos NTFS corrupto tras corte de luz, o disco duro/SSD con sectores dañados.",
            solutionSteps = listOf(
                "Arrancar desde USB de Windows -> Reparar -> CMD y ejecutar chkdsk C: /f /r.",
                "Ejecutar bootrec /fixmbr, bootrec /fixboot y bootrec /rebuildbcd (o bcdboot en UEFI).",
                "Revisar estado SMART antes de intentar clonar datos importantes."
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "bsod_17",
            category = EncyclopediaCategory.BSOD,
            code = "0x00000024",
            title = "NTFS_FILE_SYSTEM",
            vendor = "Windows 10 / 11",
            meaning = "Ocurrió un error grave en ntfs.sys al leer o escribir estructuras del sistema de archivos.",
            failingComponent = "Partición NTFS dañada, SSD degradado o RAM corrompiendo caché de escritura.",
            solutionSteps = listOf(
                "Ejecutar chkdsk C: /f /r desde entorno de recuperación.",
                "Verificar salud del disco con CrystalDiskInfo.",
                "Respaldar datos inmediatamente si hay sectores pendientes (C5)."
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "bsod_18",
            category = EncyclopediaCategory.BSOD,
            code = "0x000000C2",
            title = "BAD_POOL_CALLER",
            vendor = "Windows 10 / 11",
            meaning = "Un hilo o controlador realizó una solicitud inválida de asignación o liberación de memoria del pool del kernel.",
            failingComponent = "Driver de terceros defectuoso, software VPN/antivirus antiguo o RAM inestable.",
            solutionSteps = listOf(
                "Actualizar o desinstalar software VPN, antivirus o utilidades de placa.",
                "Activar Driver Verifier brevemente si el fallo se repite para aislar el .sys.",
                "Comprobar RAM con MemTest86."
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "bsod_19",
            category = EncyclopediaCategory.BSOD,
            code = "0x00000019",
            title = "BAD_POOL_HEADER",
            vendor = "Windows 10 / 11",
            meaning = "El encabezado de un bloque de memoria del pool del kernel está corrupto.",
            failingComponent = "Controlador defectuoso o módulo RAM dañando bloques de memoria.",
            solutionSteps = listOf(
                "Limpiar/intercambiar módulos RAM y probar con MemTest86.",
                "Desinstalar controladores recién agregados (impresora, USB, red)."
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "bsod_20",
            category = EncyclopediaCategory.BSOD,
            code = "0x0000004E",
            title = "PFN_LIST_CORRUPT",
            vendor = "Windows 10 / 11",
            meaning = "La lista de números de marco de página (Page Frame Number) se corrompió.",
            failingComponent = "Memoria RAM física dañada (alta probabilidad) o disco de paginación corrupto.",
            solutionSteps = listOf(
                "Probar cada módulo de RAM individualmente con MemTest86.",
                "Desactivar XMP/overclock de memoria.",
                "Ejecutar sfc /scannow y chkdsk /f."
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "bsod_21",
            category = EncyclopediaCategory.BSOD,
            code = "0x00000101",
            title = "CLOCK_WATCHDOG_TIMEOUT",
            vendor = "CPU / Placa",
            meaning = "Un procesador secundario no respondió a una interrupción de reloj dentro del intervalo asignado; un núcleo se colgó.",
            failingComponent = "Overclock inestable, VCore bajo, sobrecalentamiento severo de CPU, VRM deficiente o falla física de procesador.",
            solutionSteps = listOf(
                "Restaurar valores de fábrica en BIOS (Load Optimized Defaults).",
                "Verificar pasta térmica, bomba de refrigeración líquida o ventilador.",
                "Actualizar BIOS (microcódigo AGESA/Intel MCU).",
                "Probar estabilidad por núcleo en OCCT."
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "bsod_22",
            category = EncyclopediaCategory.BSOD,
            code = "0x00000139",
            title = "KERNEL_SECURITY_CHECK_FAILURE",
            vendor = "Windows 10 / 11",
            meaning = "El kernel detectó corrupción en una estructura crítica de datos (cookie de pila o lista enlazada) por seguridad.",
            failingComponent = "Controlador antiguo incompatible con HVCI/Core Isolation, RAM con errores de bits o archivos del sistema dañados.",
            solutionSteps = listOf(
                "Ejecutar sfc /scannow y DISM /RestoreHealth.",
                "Probar RAM con MemTest86.",
                "Actualizar drivers de red, GPU y audio."
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "bsod_23",
            category = EncyclopediaCategory.BSOD,
            code = "0x000000D4",
            title = "BAD_SYSTEM_CONFIG_INFO",
            vendor = "Windows 10 / 11",
            meaning = "El registro del sistema (colmenas SYSTEM/SOFTWARE) está corrupto o faltan claves vitales de arranque.",
            failingComponent = "Registro de Windows dañado por apagado brusco o SSD con corrupción de escritura.",
            solutionSteps = listOf(
                "Restaurar punto de restauración o copia del registro desde WinRE (si existe RegBack).",
                "Ejecutar sfc /scannow /offbootdir y chkdsk C: /f.",
                "Verificar salud del SSD antes de reinstalar."
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "bsod_24",
            category = EncyclopediaCategory.BSOD,
            code = "0x0000009C",
            title = "MACHINE_CHECK_EXCEPTION",
            vendor = "Hardware / CPU",
            meaning = "La CPU detectó un error de hardware irrecuperable en caché, bus del sistema o unidad de ejecución.",
            failingComponent = "Procesador, placa madre (VRM), fuente de poder con rizado alto o memoria ECC/no-ECC dañada.",
            solutionSteps = listOf(
                "Medir voltajes de fuente ATX (+12V, +5V, +3.3V) bajo carga.",
                "Revisar pines doblados en socket de CPU.",
                "Descartar temperaturas extremas y resetear BIOS."
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "bsod_25",
            category = EncyclopediaCategory.BSOD,
            code = "0x00000154",
            title = "UNEXPECTED_STORE_EXCEPTION",
            vendor = "Windows 10 / 11",
            meaning = "El almacén de memoria comprimida del kernel capturó una excepción al leer/escribir hacia el disco de paginación.",
            failingComponent = "SSD NVMe/SATA fallando intermitentemente, controlador de almacenamiento o RAM.",
            solutionSteps = listOf(
                "Comprobar salud SMART del SSD/HDD (buscar cortes por temperatura o controlador Phison/SMI fallando).",
                "Reinsertar SSD M.2 y probar en otro slot si existe.",
                "Ejecutar chkdsk C: /f /r y actualizar firmware del SSD."
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "bsod_26",
            category = EncyclopediaCategory.BSOD,
            code = "0x000000F7",
            title = "DRIVER_OVERRAN_STACK_BUFFER",
            vendor = "Windows 10 / 11",
            meaning = "Un controlador desbordó un búfer basado en pila y corrompió la cookie de seguridad.",
            failingComponent = "Driver de video/red corrupto, malware de kernel o RAM defectuosa.",
            solutionSteps = listOf(
                "Limpiar e instalar drivers oficiales recientes.",
                "Ejecutar análisis completo con Windows Defender Offline y sfc /scannow."
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "bsod_27",
            category = EncyclopediaCategory.BSOD,
            code = "0x0000010E",
            title = "VIDEO_MEMORY_MANAGEMENT_INTERNAL",
            vendor = "Windows / GPU",
            meaning = "El administrador de memoria de video detectó una inconsistencia grave al asignar VRAM.",
            failingComponent = "VRAM de tarjeta gráfica defectuosa, driver GPU corrupto o GPU sobrecalentada.",
            solutionSteps = listOf(
                "Limpiar driver con DDU e instalar versión estable.",
                "Probar memoria VRAM con herramientas de diagnóstico (MATS/MODS o OCCT VRAM test)."
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "bsod_28",
            category = EncyclopediaCategory.BSOD,
            code = "0x000000C5",
            title = "DRIVER_CORRUPTED_EXPOOL",
            vendor = "Windows 10 / 11",
            meaning = "El sistema intentó acceder a memoria inválida por corrupción en el pool por parte de un controlador.",
            failingComponent = "Controlador con fuga/corrupción de memoria o módulo RAM.",
            solutionSteps = listOf(
                "Actualizar controladores críticos (chipset, red, almacenamiento).",
                "Verificar memoria RAM con MemTest86."
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "bsod_29",
            category = EncyclopediaCategory.BSOD,
            code = "0x000000EF_SYS",
            title = "KERNEL_DATA_INPAGE_ERROR (0x7A)",
            vendor = "Windows 10 / 11",
            meaning = "Código 0x0000007A: No se pudo leer una página de datos del kernel desde el archivo de paginación al RAM.",
            failingComponent = "Sectores defectuosos en disco/SSD, cable SATA flojo o controlador del disco.",
            solutionSteps = listOf(
                "Revisar SMART y ejecutar prueba de superficie (Victoria HDD / CrystalDiskInfo).",
                "Revisar estado de salud y reemplazo de unidad si hay sectores pendientes o reasignados.",
                "Verificar cable SATA y alimentación."
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "bsod_30",
            category = EncyclopediaCategory.BSOD,
            code = "0x000000C1",
            title = "SPECIAL_POOL_DETECTED_MEMORY_CORRUPTION",
            vendor = "Windows / Kernel",
            meaning = "Driver Verifier detectó que un controlador escribió fuera de los límites asignados en memoria.",
            failingComponent = "Controlador de terceros con bug de memoria.",
            solutionSteps = listOf(
                "Desactivar Driver Verifier (verifier /reset) desde CMD de recuperación si impide arrancar.",
                "Actualizar o eliminar el controlador señalado en el volcado."
            ),
            severity = SeverityLevel.BAJA
        )
    )
}
