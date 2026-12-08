package com.example.data

import com.example.model.EncyclopediaCategory
import com.example.model.EncyclopediaItem
import com.example.model.GuidedSolutionStep
import com.example.model.SeverityLevel

object OfflineBsodData {
    val items: List<EncyclopediaItem> = listOf(
        EncyclopediaItem(
            id = "bsod_01",
            category = EncyclopediaCategory.BSOD,
            code = "0x000000EF",
            title = "CRITICAL_PROCESS_DIED",
            vendor = "Windows 10 / 11",
            meaning = "Un programa vital que mantiene vivo a Windows (como csrss.exe o services.exe) se cerró de golpe porque no pudo leer archivos importantes o el disco falló, así que Windows se detuvo por seguridad.",
            failingComponent = "SSD/NVMe con desgaste o sectores dañados, archivos corruptos de Windows o falso contacto en el puerto M.2.",
            solutionSteps = listOf(
                "Revisar salud SMART del disco con CrystalDiskInfo.",
                "Entrar a WinRE y ejecutar sfc /scannow desde CMD.",
                "Reparar la imagen del sistema con DISM /RestoreHealth.",
                "Reinsertar físicamente el SSD en otro puerto M.2."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Comprobar si el disco SSD/NVMe está sano con CrystalDiskInfo",
                    instructions = listOf(
                        "Si el equipo logra entrar al escritorio (o conectando el SSD en otra PC con adaptador USB), abre el programa CrystalDiskInfo.",
                        "Mira el recuadro grande arriba a la izquierda: debe decir 'Bueno' en azul. Si dice 'Riesgo' (amarillo) o 'Malo' (rojo), el SSD está fallando físicamente.",
                        "Busca en la tabla inferior las filas 05 (Sectores reasignados), C5 (Sectores pendientes) y C6 (Incorregibles). En SSD NVMe revisa 'Media and Data Integrity Errors'. Cualquier valor distinto de 0 indica daño."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Entrar a la pantalla de recuperación (WinRE) y reparar archivos dañados",
                    instructions = listOf(
                        "Si Windows no arranca, enciende la PC y cuando veas el logo de Windows mantén el botón de encendido 5 segundos para apagarla. Repite esto 3 veces seguidas hasta ver 'Preparando reparación automática'.",
                        "Pulsa 'Opciones avanzadas' -> 'Solucionar problemas' -> 'Opciones avanzadas' -> 'Símbolo del sistema' (CMD).",
                        "Asegúrate de que tu Windows está en C: escribiendo 'dir C:\\Windows' (si no existe, prueba D:). Luego ejecuta este comando exacto:"
                    ),
                    command = "sfc /scannow /offbootdir=C:\\ /offwindir=C:\\Windows",
                    commandHint = "CMD EN RECUPERACIÓN (WINRE)"
                ),
                GuidedSolutionStep(
                    title = "Paso 3: Reparar la copia maestra de Windows con DISM",
                    instructions = listOf(
                        "Si SFC dice que encontró errores pero no pudo repararlos todos, usa DISM en la misma ventana negra de Símbolo del sistema.",
                        "Espera a que la barra llegue al 100% (puede tardar 5 a 15 minutos) y luego vuelve a correr el comando SFC del paso anterior."
                    ),
                    command = "DISM /Image:C:\\ /Cleanup-Image /RestoreHealth",
                    commandHint = "CMD EN RECUPERACIÓN (WINRE)"
                ),
                GuidedSolutionStep(
                    title = "Paso 4: Revisar falso contacto físico del SSD en la placa madre",
                    instructions = listOf(
                        "Apaga el equipo por completo, desconecta el cargador y la batería interna.",
                        "Retira el tornillo del SSD M.2, limpia suavemente sus pines dorados con alcohol isopropílico y vuelve a encajarlo firme (o pruébalo en una segunda ranura M.2 si la placa tiene)."
                    )
                )
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "bsod_02",
            category = EncyclopediaCategory.BSOD,
            code = "0x0000007B",
            title = "INACCESSIBLE_BOOT_DEVICE",
            vendor = "Windows 10 / 11",
            meaning = "Al intentar encender, Windows perdió de vista el disco donde está instalado porque cambió el modo del controlador en la BIOS o se dañó el archivo de arranque.",
            failingComponent = "Ajuste de BIOS cambiado (AHCI vs RAID/Intel VMD), falta de driver Intel VMD, arranque EFI dañado o SSD desconectándose.",
            solutionSteps = listOf(
                "Revisar en BIOS si cambió entre AHCI y RAID/Intel VMD.",
                "Cargar driver Intel RST/VMD en equipos Intel modernos.",
                "Reconstruir el arranque UEFI con bcdboot.",
                "Comprobar temperatura o desconexión física del SSD."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Entrar a la BIOS y revisar el modo de almacenamiento (AHCI vs VMD/RAID)",
                    instructions = listOf(
                        "Enciende el equipo y presiona repetidamente la tecla de BIOS (F2 en Lenovo/Asus/Acer, F10 en HP, F2 o Del en Dell/PC).",
                        "Busca el menú 'Storage', 'SATA Operation' o 'VMD Controller' (en algunas placas está dentro de 'Advanced' o pulsando Ctrl + S en el menú Main).",
                        "Si está en 'AHCI', cámbialo a 'RAID On / Intel VMD' (o viceversa), presiona F10 para guardar y reiniciar. Un cambio de pila CR2032 o actualización BIOS suele desajustar esto."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Cargar controlador Intel RST/VMD si estás instalando o reparando",
                    instructions = listOf(
                        "En laptops Intel de 11va generación en adelante, si ni el instalador USB ve el SSD, descarga el driver 'Intel Rapid Storage Technology (F6 VMD)' en una USB.",
                        "En la pantalla de instalación o reparación pulsa 'Cargar controlador' y apunta a la carpeta del driver extraído."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 3: Reconstruir la partición de arranque UEFI desde CMD",
                    instructions = listOf(
                        "Entra a WinRE (Opciones avanzadas -> Símbolo del sistema) o arranca con una USB de Windows y pulsa Shift + F10.",
                        "Escribe 'diskpart', luego 'list vol' para ver qué letra tiene la partición FAT32 de ~100 MB (ej. S: o asigna letra con 'select vol X' -> 'assign letter=S'). Sal con 'exit'.",
                        "Ejecuta el comando exacto para regenerar los archivos de arranque:"
                    ),
                    command = "bcdboot C:\\Windows /s S: /f UEFI",
                    commandHint = "CMD WINRE / USB INSTALADOR"
                ),
                GuidedSolutionStep(
                    title = "Paso 4: Descartar desconexión térmica del SSD",
                    instructions = listOf(
                        "Si el equipo arranca frío pero lanza 0x7B tras 10 minutos, verifica con CrystalDiskInfo o HWiNFO64 si el SSD supera 75°C o se desmonta al calentarse."
                    )
                )
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "bsod_03",
            category = EncyclopediaCategory.BSOD,
            code = "0x0000001A",
            title = "MEMORY_MANAGEMENT",
            vendor = "Windows 10 / 11",
            meaning = "Windows detectó datos corruptos o direcciones rotas dentro de la memoria RAM mientras trabajaba.",
            failingComponent = "Módulo de memoria RAM defectuoso, contactos oxidados, perfil XMP/EXPO inestable o ranura DIMM sucia.",
            solutionSteps = listOf(
                "Limpiar contactos dorados de la RAM.",
                "Probar un módulo a la vez con MemTest86.",
                "Desactivar perfiles XMP/EXPO en BIOS.",
                "Revisar RAM soldada o línea VDDQ en laptops."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Limpiar físicamente los contactos de la RAM y ranuras",
                    instructions = listOf(
                        "Apaga el equipo, desconecta cargador y batería. Abre los seguros laterales de la RAM para retirarla.",
                        "Pasa suavemente una goma de borrar blanca (o paño con alcohol isopropílico) sobre los pines dorados de la memoria y deja secar 1 minuto.",
                        "Vuelve a insertarla haciendo presión firme en ambos extremos hasta escuchar el clic de los seguros."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Probar módulo por módulo con MemTest86 o Diagnóstico de Windows",
                    instructions = listOf(
                        "Si tienes 2 módulos de RAM, deja solo 1 instalado para saber exactamente cuál falla.",
                        "Para una prueba rápida desde Windows (si enciende), presiona Win + R, ejecuta el comando inferior y elige 'Reiniciar ahora y comprobar'. Para diagnóstico profesional definitivo usa MemTest86 desde USB (mínimo 2 pasadas; 0 errores permitidos)."
                    ),
                    command = "mdsched.exe",
                    commandHint = "WIN + R / EJECUTAR EN WINDOWS"
                ),
                GuidedSolutionStep(
                    title = "Paso 3: Desactivar overclock de RAM (XMP / DOCP / EXPO) en BIOS",
                    instructions = listOf(
                        "Entra a la BIOS (Del o F2 al encender) y busca la opción 'XMP', 'DOCP' o 'EXPO'.",
                        "Cámbiala temporalmente a 'Disabled' (Auto/JEDEC base), guarda con F10 y prueba si las pantallas azules desaparecen."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 4: Qué hacer en laptops con RAM soldada",
                    instructions = listOf(
                        "Si la laptop no tiene ranuras removibles o falla aún sin módulo extra, mide con multímetro el voltaje de la bobina de RAM (VDDQ: 1.2V en DDR4 / 1.1V en DDR5). Si el voltaje es estable pero MemTest falla, un chip soldado está dañado."
                    )
                )
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "bsod_04",
            category = EncyclopediaCategory.BSOD,
            code = "0x000000D1",
            title = "DRIVER_IRQL_NOT_LESS_OR_EQUAL",
            vendor = "Windows 10 / 11",
            meaning = "Un controlador (driver) de algún dispositivo intentó usar memoria prohibida mientras atendía una tarea urgente y Windows frenó el sistema.",
            failingComponent = "Driver o tarjeta Wi-Fi (Realtek/Intel/MediaTek), driver de almacenamiento o chip de red en falla física.",
            solutionSteps = listOf(
                "Identificar el archivo .sys culpable en la pantalla azul o Minidump.",
                "Entrar a Modo Seguro y actualizar/revertir ese controlador.",
                "Retirar físicamente la tarjeta Wi-Fi M.2 para descartar corto."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Identificar qué controlador (.sys) provocó el pantallazo",
                    instructions = listOf(
                        "En la parte inferior de la pantalla azul busca la línea 'Qué produjo el error:' (ej. rtwlane.sys = Wi-Fi Realtek, nvlddmkm.sys = Nvidia, storport.sys = disco).",
                        "Si no alcanzaste a leerlo, entra a Windows y revisa la carpeta C:\\Windows\\Minidump con la app gratuita BlueScreenView para ver el archivo marcado en rojo."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Entrar a Modo Seguro y reinstalar o revertir el driver",
                    instructions = listOf(
                        "Mantén presionada Shift mientras das clic en Inicio -> Reiniciar. Ve a Solucionar problemas -> Opciones avanzadas -> Configuración de inicio -> Reiniciar y pulsa F4 (o 4) para Modo Seguro.",
                        "Presiona Win + X -> Administrador de dispositivos, busca el componente señalado, clic derecho -> Propiedades -> Controlador -> 'Revertir al controlador anterior' o 'Desinstalar el dispositivo'."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 3: Prueba física rápida si señala Wi-Fi o Bluetooth",
                    instructions = listOf(
                        "Muchas tarjetas Wi-Fi M.2 dañadas provocan 0xD1 aunque cambies drivers. Apaga el equipo, retira el tornillo de la tarjetita Wi-Fi M.2 (donde llegan 2 cables finos blanco/negro) y prueba encender sin ella."
                    )
                )
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "bsod_05",
            category = EncyclopediaCategory.BSOD,
            code = "0x00000116",
            title = "VIDEO_TDR_FAILURE",
            vendor = "Windows / GPU",
            meaning = "La tarjeta gráfica (GPU) se congeló por más de 2 segundos sin responder. Windows intentó reiniciarla, pero al no lograrlo mostró el pantallazo azul.",
            failingComponent = "Driver de video corrupto (nvlddmkm.sys / amdkmdag.sys), sobrecalentamiento de GPU, fuente de poder débil o daño físico en chip/VRAM.",
            solutionSteps = listOf(
                "Limpiar driver de video con DDU en Modo Seguro.",
                "Revisar temperaturas GPU y HotSpot con HWiNFO64.",
                "Verificar conectores de poder PCIe y línea +12V.",
                "Confirmar daño físico BGA/VRAM si falla tras limpieza."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Desinstalar por completo los drivers con DDU en Modo Seguro",
                    instructions = listOf(
                        "Descarga 'Display Driver Uninstaller (DDU)' y el instalador oficial nuevo de tu tarjeta gráfica (Nvidia/AMD/Intel). Desconecta internet para que Windows Update no meta drivers viejos.",
                        "Entra a Modo Seguro (Shift + Reiniciar -> Solucionar problemas -> Opciones avanzadas -> Configuración de inicio -> F4).",
                        "Abre DDU, elige 'GPU' a la derecha y pulsa 'Limpiar y reiniciar'. Al volver al escritorio normal, instala el driver oficial descargado."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Vigilar temperatura real del núcleo GPU y HotSpot",
                    instructions = listOf(
                        "Abre HWiNFO64 en modo 'Solo sensores'. Busca las temperaturas 'GPU Temperature' (normal <82°C) y 'GPU Hot Spot' (normal <95°C).",
                        "Si sube a 95°C-105°C en pocos segundos antes de dar pantallazo, cambia pasta térmica y revisa que los thermal pads de VRAM no tengan exceso de grosor."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 3: Revisar cables de energía en PC de escritorio",
                    instructions = listOf(
                        "Si es PC torre con gráfica dedicada, verifica que los cables PCIe de 6/8 pines estén bien insertados hasta el fondo (sin usar adaptadores Molex baratos) y que la línea +12V en BIOS/HWiNFO no caiga debajo de 11.4V."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 4: Cómo confirmar falla física de chip gráfico o VRAM",
                    instructions = listOf(
                        "Si tras usar DDU o probar en un Windows limpio recién instalado sigue dando 0x116 apenas entra el driver gráfico (pero funciona en video básico Microsoft), existe alta probabilidad de soldadura BGA fracturada o VRAM dañada."
                    )
                )
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "bsod_06",
            category = EncyclopediaCategory.BSOD,
            code = "0x00000119",
            title = "VIDEO_SCHEDULER_INTERNAL_ERROR",
            vendor = "Windows / GPU",
            meaning = "El coordinador interno que envía órdenes gráficas a la tarjeta de video detectó datos corruptos o desincronizados.",
            failingComponent = "Driver de video dañado, cable extensor (riser) PCIe defectuoso, archivos de sistema DirectX corruptos o GPU inestable.",
            solutionSteps = listOf(
                "Limpiar driver gráfico con DDU e instalar versión oficial.",
                "Reparar archivos DirectX y sistema con sfc /scannow.",
                "Cambiar PCIe Gen 4 a Gen 3 en BIOS si usas cable riser."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Reinstalar driver de video desde cero con DDU",
                    instructions = listOf(
                        "Arranca en Modo Seguro (Shift + Reiniciar -> Solucionar problemas -> Opciones avanzadas -> Configuración de inicio -> F4).",
                        "Ejecuta DDU con la opción 'Limpiar y reiniciar' e instala el driver gráfico recomendado por el fabricante de tu laptop o GPU."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Reparar archivos de sistema y DirectX desde CMD",
                    instructions = listOf(
                        "Haz clic derecho en el botón Inicio de Windows, elige 'Terminal (Administrador)' o 'Símbolo del sistema (Administrador)'.",
                        "Pega y ejecuta el siguiente comando y reinicia al terminar:"
                    ),
                    command = "sfc /scannow",
                    commandHint = "CMD COMO ADMINISTRADOR"
                ),
                GuidedSolutionStep(
                    title = "Paso 3: Revisar conector o cable riser PCIe en PC de escritorio",
                    instructions = listOf(
                        "Si tienes la tarjeta gráfica montada en vertical con cable extensor (riser), entra a la BIOS, busca 'PCIe Link Speed' o 'PCIEX16_1' y cámbialo de Auto/Gen4 a 'Gen 3'. Muchos risers pierden señal en Gen 4."
                    )
                )
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "bsod_07",
            category = EncyclopediaCategory.BSOD,
            code = "0x0000009F",
            title = "DRIVER_POWER_STATE_FAILURE",
            vendor = "Windows 10 / 11",
            meaning = "Cuando el equipo intenta suspenderse, apagarse o despertar, un componente no respondió a tiempo la orden de ahorrar energía.",
            failingComponent = "Driver de energía/chipset, tarjeta Wi-Fi, GPU secundaria en laptops, o algún dispositivo USB defectuoso.",
            solutionSteps = listOf(
                "Desactivar Inicio Rápido de Windows.",
                "Actualizar drivers de Chipset e Intel Management Engine.",
                "Desconectar periféricos USB y aislar Wi-Fi."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Desactivar el 'Inicio Rápido' de Windows",
                    instructions = listOf(
                        "Presiona Win + R, escribe 'control' y pulsa Enter para abrir el Panel de Control.",
                        "Ve a 'Opciones de energía' -> 'Elegir el comportamiento de los botones de inicio/apagado' -> 'Cambiar la configuración actualmente no disponible'.",
                        "Desmarca la casilla 'Activar inicio rápido (recomendado)' y guarda los cambios."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Ver qué dispositivo trabó el apagado desde CMD",
                    instructions = listOf(
                        "Abre CMD como Administrador y ejecuta el comando inferior para generar un informe detallado en tu escritorio llamado energy-report.html; ábrelo y revisa los cuadros rojos."
                    ),
                    command = "powercfg /energy",
                    commandHint = "CMD COMO ADMINISTRADOR"
                ),
                GuidedSolutionStep(
                    title = "Paso 3: Actualizar Chipset y probar sin periféricos USB",
                    instructions = listOf(
                        "Desconecta impresoras, hubs USB o receptores inalámbricos para probar si alguno impide la suspensión.",
                        "Instala desde la web oficial del fabricante el paquete de 'Chipset' e 'Intel Management Engine (ME)'."
                    )
                )
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "bsod_08",
            category = EncyclopediaCategory.BSOD,
            code = "0x00000133",
            title = "DPC_WATCHDOG_VIOLATION",
            vendor = "Windows 10 / 11",
            meaning = "Un controlador dejó esperando demasiado tiempo al procesador antes de responder, causando que el equipo se congele por segundos y luego salte pantalla azul.",
            failingComponent = "SSD saturado o firmware antiguo, controlador SATA/NVMe, tarjeta Wi-Fi o conflictos de programas de control RGB/antivirus.",
            solutionSteps = listOf(
                "Revisar salud y latencia del SSD con CrystalDiskInfo.",
                "Cambiar controlador SATA AHCI al estándar de Microsoft.",
                "Desinstalar utilidades RGB o antivirus de terceros."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Comprobar salud y tiempos del SSD",
                    instructions = listOf(
                        "Abre CrystalDiskInfo y verifica que el disco esté en 'Bueno' azul sin advertencias amarillas en 05, C5 o C6.",
                        "Instala la utilidad oficial de la marca de tu SSD (ej. Samsung Magician, Kingston SSD Manager, WD Dashboard) para revisar si hay actualización de firmware."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Cambiar a 'Controlador AHCI SATA estándar' en Administrador de dispositivos",
                    instructions = listOf(
                        "Pulsa Win + X -> 'Administrador de dispositivos' -> despliega 'Controladoras IDE ATA/ATAPI'.",
                        "Clic derecho en la controladora -> Actualizar controlador -> 'Examinar mi PC en busca de controladores' -> 'Elegir de una lista de controladores disponibles' y selecciona 'Controladora AHCI SATA estándar'."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 3: Limpiar software conflictivo en segundo plano",
                    instructions = listOf(
                        "Desinstala temporalmente programas de luces RGB (Armoury Crate, iCUE, Mystic Light) o antivirus extra y verifica estabilidad."
                    )
                )
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "bsod_09",
            category = EncyclopediaCategory.BSOD,
            code = "0x000000F4",
            title = "CRITICAL_OBJECT_TERMINATION",
            vendor = "Windows 7 / 10 / 11",
            meaning = "Un proceso esencial del sistema se cerró bruscamente, casi siempre porque el disco donde está Windows dejó de responder por un instante.",
            failingComponent = "Cable SATA flojo/dañado, disco mecánico con sectores dañados, SSD M.2 que se desconecta al calentarse o falta de 5V/3.3V estables.",
            solutionSteps = listOf(
                "Cambiar cable de datos SATA o reinsertar SSD M.2.",
                "Revisar estado SMART en CrystalDiskInfo / Victoria.",
                "Verificar voltajes +5V y +3.3V de la fuente."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Revisar conexión física del disco (cable SATA o ranura M.2)",
                    instructions = listOf(
                        "En PC de escritorio, reemplaza el cable plano SATA por uno nuevo y conéctalo en otro puerto SATA de la placa madre.",
                        "En laptops con SSD M.2, retira el SSD, limpia el conector con alcohol isopropílico y vuelve a atornillarlo firme."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Verificar si el disco tiene sectores dañados o lentitud extrema",
                    instructions = listOf(
                        "Abre CrystalDiskInfo: si ves sectores reasignados (05) o pendientes (C5) en amarillo/rojo, haz copia de seguridad de inmediato y reemplaza el disco."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 3: Confirmar alimentación eléctrica estable hacia el disco",
                    instructions = listOf(
                        "Si el disco suena como 'clic-clic' repetido o se apaga solo, mide los pines de energía SATA (+5V cable rojo y +12V cable amarillo en PC) o cambia de conector de la fuente."
                    )
                )
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "bsod_10",
            category = EncyclopediaCategory.BSOD,
            code = "0x00000124",
            title = "WHEA_UNCORRECTABLE_ERROR",
            vendor = "Hardware / CPU",
            meaning = "El propio procesador o la placa madre reportó un error físico grave en CPU, memoria caché, voltaje VCore o comunicación PCIe (como el SSD NVMe).",
            failingComponent = "SSD NVMe con falla en su controlador PCIe, sobrecalentamiento/overclock de CPU o circuito VRM inestable.",
            solutionSteps = listOf(
                "Restaurar BIOS de fábrica y quitar overclock/undervolt.",
                "Medir temperaturas CPU y VRM con HWiNFO64 / OCCT.",
                "Probar el equipo con otro SSD NVMe.",
                "Inspeccionar riel VCore y capacitores del VRM."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Quitar cualquier overclock o undervolt y restaurar la BIOS",
                    instructions = listOf(
                        "Entra a la BIOS (Del o F2 al encender) y busca la opción 'Load Optimized Defaults' (cargar valores predeterminados), pulsa Sí y guarda con F10.",
                        "Si usabas programas como ThrottleStop, Intel XTU o Ryzen Master dentro de Windows, desinstálalos para volver a voltajes seguros."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Comprobar si el procesador o VRM se sobrecalientan",
                    instructions = listOf(
                        "Abre HWiNFO64 y ejecuta una prueba de estrés de 5 minutos en OCCT. Vigila que la CPU no supere 95°C ni los MOSFET del VRM superen 100°C."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 3: Descartar falla del SSD NVMe (causa oculta muy común)",
                    instructions = listOf(
                        "En laptops AMD Ryzen e Intel modernas, un SSD NVMe defectuoso corta comunicación por PCIe y dispara exactamente el código 0x124.",
                        "Prueba arrancar un Windows portátil o instalar en otro SSD distinto; si deja de fallar, el culpable era el controlador del NVMe."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 4: Revisión electrónica en mesa si persiste",
                    instructions = listOf(
                        "Inspecciona los capacitores y bobinas alrededor del procesador buscando abultamientos o sobrecalentamiento desigual en alguna fase del VRM."
                    )
                )
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "bsod_11",
            category = EncyclopediaCategory.BSOD,
            code = "0x0000003B",
            title = "SYSTEM_SERVICE_EXCEPTION",
            vendor = "Windows 10 / 11",
            meaning = "Un programa o controlador hizo una petición incorrecta al núcleo de Windows y provocó un choque interno.",
            failingComponent = "Driver de video/audio antiguo, archivos de sistema dañados o módulos RAM con errores esporádicos.",
            solutionSteps = listOf(
                "Reparar archivos con sfc /scannow y DISM.",
                "Actualizar drivers de video/chipset y probar RAM.",
                "Desactivar overlays o software de grabación."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Reparar archivos de Windows con DISM y SFC",
                    instructions = listOf(
                        "Abre 'Terminal (Administrador)' o CMD como Administrador desde el menú Inicio.",
                        "Ejecuta primero el comando de reparación de imagen abajo y al llegar al 100% ejecuta 'sfc /scannow'."
                    ),
                    command = "DISM /Online /Cleanup-Image /RestoreHealth",
                    commandHint = "CMD COMO ADMINISTRADOR"
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Revisar RAM y actualizar drivers de video/chipset",
                    instructions = listOf(
                        "Actualiza el controlador gráfico oficial (Nvidia/AMD/Intel) y ejecuta 'mdsched.exe' desde Win + R para descartar fallos en la RAM."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 3: Desactivar superposiciones (overlays) o antivirus extra",
                    instructions = listOf(
                        "Cierra o desactiva overlays de juegos (Discord, GeForce Experience, MSI Afterburner/RivaTuner) que inyectan código en pantalla."
                    )
                )
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "bsod_12",
            category = EncyclopediaCategory.BSOD,
            code = "0x00000050",
            title = "PAGE_FAULT_IN_NONPAGED_AREA",
            vendor = "Windows 10 / 11",
            meaning = "Windows intentó leer un dato importante que debía estar disponible en memoria fija, pero la dirección no existía o estaba dañada.",
            failingComponent = "Memoria RAM dañada, archivo de paginación en disco con sectores dañados, o controlador incompatible.",
            solutionSteps = listOf(
                "Probar RAM módulo por módulo con MemTest86.",
                "Revisar disco y pagefile con chkdsk C: /f /r.",
                "Identificar el archivo .sys en Minidump."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Comprobar la memoria RAM por separado",
                    instructions = listOf(
                        "Si tienes 2 módulos RAM, retira uno y trabaja solo con el otro (y viceversa) o pasa MemTest86 desde USB.",
                        "También puedes lanzar el test rápido integrado de Windows ejecutando 'mdsched.exe' con Win + R."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Revisar errores en el disco y en la memoria virtual (Pagefile)",
                    instructions = listOf(
                        "Abre CMD como Administrador, pega el comando inferior y pulsa 'S' cuando te pregunte si deseas programar la comprobación al reiniciar."
                    ),
                    command = "chkdsk C: /f /r",
                    commandHint = "CMD COMO ADMINISTRADOR"
                ),
                GuidedSolutionStep(
                    title = "Paso 3: Verificar qué driver acompañó el error",
                    instructions = listOf(
                        "Si la pantalla azul muestra un archivo (ej. vgk.sys de antivirus/anti-cheat o driver de impresora), entra en Modo Seguro y desinstálalo."
                    )
                )
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "bsod_13",
            category = EncyclopediaCategory.BSOD,
            code = "0x0000000A",
            title = "IRQL_NOT_LESS_OR_EQUAL",
            vendor = "Windows 10 / 11",
            meaning = "Error clásico: un controlador o componente tocó una zona de memoria que no le correspondía mientras trabajaba a máxima prioridad.",
            failingComponent = "Memoria RAM sucia o dañada, driver antiguo de red/audio o voltajes inestables en BIOS.",
            solutionSteps = listOf(
                "Limpiar contactos de RAM y probar de uno en uno.",
                "Actualizar controladores de red, audio y chipset.",
                "Pasar Diagnóstico de Memoria de Windows o MemTest86."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Limpiar memoria RAM y probar en otro zócalo",
                    instructions = listOf(
                        "Apaga y desconecta la corriente. Limpia las patas doradas de la RAM con goma blanca y vuelve a colocarla firme.",
                        "Si la placa tiene 2 o 4 ranuras, prueba mover el módulo a otra ranura (ej. A2 y B2 en escritorio)."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Ejecutar prueba de memoria RAM",
                    instructions = listOf(
                        "Presiona Win + R, escribe el comando inferior y elige 'Reiniciar ahora y comprobar si existen problemas'. Si detecta fallos de hardware, cambia ese módulo."
                    ),
                    command = "mdsched.exe",
                    commandHint = "EJECUTAR (WIN + R)"
                ),
                GuidedSolutionStep(
                    title = "Paso 3: Actualizar drivers desde la web oficial",
                    instructions = listOf(
                        "Descarga los controladores recientes de Chipset, Red Ethernet/Wi-Fi y Audio directo de la página del fabricante de la laptop o placa madre."
                    )
                )
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "bsod_14",
            category = EncyclopediaCategory.BSOD,
            code = "0x0000001E",
            title = "KMODE_EXCEPTION_NOT_HANDLED",
            vendor = "Windows 10 / 11",
            meaning = "Un programa interno o controlador cometió una operación ilegal y el sistema no supo cómo recuperarse sin apagarse.",
            failingComponent = "Driver de red, touchpad o GPU defectuoso, RAM con fallos o BIOS desactualizada.",
            solutionSteps = listOf(
                "Probar estabilidad arrancando en Modo Seguro.",
                "Desactivar Inicio Rápido y actualizar BIOS.",
                "Verificar RAM con MemTest86."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Arrancar en Modo Seguro para aislar si es driver o hardware",
                    instructions = listOf(
                        "Mantén presionada Shift mientras haces clic en Reiniciar -> Solucionar problemas -> Opciones avanzadas -> Configuración de inicio -> Reiniciar -> presiona F4.",
                        "Si en Modo Seguro no se reinicia, el culpable es un controlador o programa instalado recientemente; desinstálalo desde Administrador de dispositivos."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Desactivar Inicio Rápido y actualizar BIOS",
                    instructions = listOf(
                        "Desactiva el Inicio Rápido en Panel de Control -> Opciones de energía -> Elegir el comportamiento de los botones de inicio.",
                        "Verifica en la web del fabricante si existe actualización oficial de BIOS (especialmente para corregir errores de energía/ACPI)."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 3: Descartar errores de memoria RAM",
                    instructions = listOf(
                        "Ejecuta MemTest86 o Diagnóstico de Memoria de Windows ('mdsched.exe') si la falla persiste incluso en Modo Seguro."
                    )
                )
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "bsod_15",
            category = EncyclopediaCategory.BSOD,
            code = "0x0000007E",
            title = "SYSTEM_THREAD_EXCEPTION_NOT_HANDLED",
            vendor = "Windows 10 / 11",
            meaning = "Una tarea de arranque de Windows falló de forma inesperada antes o justo al entrar al escritorio.",
            failingComponent = "Controlador de video, driver ACPI/batería, falta total de espacio en el disco C: o BIOS desactualizada.",
            solutionSteps = listOf(
                "Revisar qué archivo .sys aparece junto al error.",
                "Liberar al menos 15 GB en C: y actualizar drivers.",
                "Si señala ACPI.sys, actualizar BIOS o probar sin batería."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Leer el nombre del archivo .sys en la pantalla azul",
                    instructions = listOf(
                        "Fíjate si debajo del código aparece un archivo entre paréntesis: igdkmd64.sys (Video Intel), nvlddmkm.sys (Nvidia) o ACPI.sys (energía/placa).",
                        "Si es de video, límpialo con DDU desde Modo Seguro."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Verificar espacio libre en disco C: y limpiar temporales",
                    instructions = listOf(
                        "Un disco lleno al 99%-100% impide cargar drivers al iniciar. Asegúrate de dejar al menos 15 GB libres.",
                        "En Windows, abre el liberador de espacio ejecutando el comando:"
                    ),
                    command = "cleanmgr",
                    commandHint = "EJECUTAR (WIN + R)"
                ),
                GuidedSolutionStep(
                    title = "Paso 3: Qué revisar si menciona ACPI.sys",
                    instructions = listOf(
                        "Apaga la laptop, desconecta internamente la batería principal (deja solo el cargador conectado) y prueba encender. Muchas baterías en corto o descalibradas disparan errores ACPI.sys.",
                        "Actualiza la BIOS desde un entorno estable antes de volver a conectar todo."
                    )
                )
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "bsod_16",
            category = EncyclopediaCategory.BSOD,
            code = "0x000000ED",
            title = "UNMOUNTABLE_BOOT_VOLUME",
            vendor = "Windows 10 / 11",
            meaning = "Windows no logra abrir la unidad principal donde vive el sistema, normalmente tras un corte de luz o por daños en el disco.",
            failingComponent = "Estructura de archivos NTFS dañada tras apagón brusco, o disco duro/SSD con sectores muertos.",
            solutionSteps = listOf(
                "Entrar a CMD de recuperación y ejecutar chkdsk C: /f /r.",
                "Reconstruir arranque UEFI con bcdboot o bootrec.",
                "Verificar salud SMART antes de clonar archivos."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Revisar salud física del disco ANTES de repararlo (si hay datos valiosos)",
                    instructions = listOf(
                        "Si el cliente tiene archivos importantes sin respaldo, NO fuerces chkdsk de inmediato: saca el disco, revísalo en CrystalDiskInfo desde otra PC y respalda primero si marca Riesgo/Malo."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Abrir Símbolo del sistema en recuperación y reparar el sistema de archivos",
                    instructions = listOf(
                        "Arranca con una USB instaladora de Windows, en la primera pantalla pulsa Shift + F10 para abrir CMD (o entra desde WinRE -> Opciones avanzadas -> Símbolo del sistema).",
                        "Verifica la letra del disco Windows con 'dir C:\\Windows' y ejecuta:"
                    ),
                    command = "chkdsk C: /f /r",
                    commandHint = "CMD WINRE / USB WINDOWS"
                ),
                GuidedSolutionStep(
                    title = "Paso 3: Reparar el arranque si sigue sin entrar tras chkdsk",
                    instructions = listOf(
                        "Si tu equipo es moderno (UEFI/GPT), usa 'diskpart' -> 'list vol' para identificar la letra S: (EFI) y ejecuta 'bcdboot C:\\Windows /s S: /f UEFI'.",
                        "Si es un equipo antiguo (Legacy MBR), ejecuta estos tres comandos en orden:"
                    ),
                    command = "bootrec /rebuildbcd",
                    commandHint = "CMD WINRE (SOLO LEGACY MBR)"
                )
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "bsod_17",
            category = EncyclopediaCategory.BSOD,
            code = "0x00000024",
            title = "NTFS_FILE_SYSTEM",
            vendor = "Windows 10 / 11",
            meaning = "Ocurrió una falla grave leyendo o escribiendo la tabla que organiza las carpetas y archivos del disco (ntfs.sys).",
            failingComponent = "Partición NTFS corrupta, SSD degradado o memoria RAM alterando datos antes de escribirse.",
            solutionSteps = listOf(
                "Ejecutar chkdsk C: /f /r desde recuperación.",
                "Comprobar salud SMART en CrystalDiskInfo.",
                "Respaldar archivos si hay sectores C5 pendientes."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Comprobar estado SMART en CrystalDiskInfo",
                    instructions = listOf(
                        "Conecta el disco en otra PC (o revisa en Windows si alcanza a iniciar) y abre CrystalDiskInfo.",
                        "Si el atributo C5 (Sectores pendientes) o 05 (Reasignados) es mayor a 0, respalda primero las carpetas del usuario antes de correr reparaciones largas."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Reparar la tabla NTFS desde WinRE o USB de Windows",
                    instructions = listOf(
                        "Entra a WinRE -> Solucionar problemas -> Opciones avanzadas -> Símbolo del sistema.",
                        "Ejecuta el comando exacto para reparar errores lógicos y aislar sectores:"
                    ),
                    command = "chkdsk C: /f /r",
                    commandHint = "CMD EN WINRE"
                )
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "bsod_18",
            category = EncyclopediaCategory.BSOD,
            code = "0x000000C2",
            title = "BAD_POOL_CALLER",
            vendor = "Windows 10 / 11",
            meaning = "Un controlador pidió o intentó liberar memoria compartida del sistema de manera incorrecta.",
            failingComponent = "Programa VPN/antivirus antiguo, driver defectuoso de terceros o memoria RAM inestable.",
            solutionSteps = listOf(
                "Desinstalar VPN, antivirus o utilidades de placa.",
                "Limpiar o probar RAM con MemTest86.",
                "Aislar driver culpable con Driver Verifier brevemente."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Quitar programas que instalan drivers profundos (VPN, antivirus, RGB)",
                    instructions = listOf(
                        "Entra a Modo Seguro si no te deja trabajar en modo normal (Shift + Reiniciar -> Solucionar problemas -> Configuración de inicio -> F4).",
                        "Ve a Configuración -> Aplicaciones instaladas y desinstala clientes VPN, antivirus externos o programas recién instalados."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Comprobar la memoria RAM",
                    instructions = listOf(
                        "Ejecuta 'mdsched.exe' desde Win + R o pasa MemTest86 desde USB para confirmar que ningún módulo está corrompiendo direcciones."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 3: Desactivar Driver Verifier si lo usaste para rastrear",
                    instructions = listOf(
                        "Si activaste Driver Verifier para detectar un driver rebelde y ahora Windows no entra, abre CMD desde WinRE y apágalo con:"
                    ),
                    command = "verifier /reset",
                    commandHint = "CMD EN WINRE / ADMINISTRADOR"
                )
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "bsod_19",
            category = EncyclopediaCategory.BSOD,
            code = "0x00000019",
            title = "BAD_POOL_HEADER",
            vendor = "Windows 10 / 11",
            meaning = "La etiqueta de control de un bloque de memoria RAM compartido quedó dañada por un driver o falla eléctrica de RAM.",
            failingComponent = "Módulo RAM defectuoso o driver recién instalado (impresora, adaptador USB, red).",
            solutionSteps = listOf(
                "Limpiar/intercambiar módulos RAM y probar con MemTest86.",
                "Desinstalar drivers y dispositivos USB recientes."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Retirar dispositivos USB recién conectados y limpiar RAM",
                    instructions = listOf(
                        "Desconecta adaptadores Wi-Fi USB, capturadoras o impresoras y prueba si el fallo desaparece.",
                        "Apaga el equipo, limpia contactos de la RAM con goma blanca/alcohol isopropílico y prueba de un módulo a la vez."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Pasar test de memoria RAM",
                    instructions = listOf(
                        "Presiona Win + R, ejecuta 'mdsched.exe' para hacer la prueba al reiniciar (o usa MemTest86 para diagnóstico completo)."
                    ),
                    command = "mdsched.exe",
                    commandHint = "EJECUTAR (WIN + R)"
                )
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "bsod_20",
            category = EncyclopediaCategory.BSOD,
            code = "0x0000004E",
            title = "PFN_LIST_CORRUPT",
            vendor = "Windows 10 / 11",
            meaning = "El índice interno donde Windows anota qué zonas de la memoria RAM están libres u ocupadas se corrompió (alta probabilidad de RAM dañada).",
            failingComponent = "Memoria RAM físicamente dañada, overclock XMP inestable o archivo pagefile corrupto.",
            solutionSteps = listOf(
                "Probar cada RAM individualmente con MemTest86.",
                "Desactivar XMP/EXPO en BIOS.",
                "Ejecutar sfc /scannow y chkdsk /f."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Desactivar XMP/EXPO en BIOS y probar un módulo RAM a la vez",
                    instructions = listOf(
                        "Entra a BIOS (Del o F2) y pon el perfil de memoria XMP/DOCP/EXPO en 'Disabled'.",
                        "Deja conectado un solo módulo de RAM, pasa MemTest86 (o 'mdsched.exe') y luego repite con el segundo módulo para detectar cuál marca errores."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Reparar sistema y disco por secuelas de corrupción",
                    instructions = listOf(
                        "Una RAM con errores deja archivos dañados en el disco. Después de cambiar la RAM defectuosa, abre CMD como Administrador y ejecuta:"
                    ),
                    command = "sfc /scannow",
                    commandHint = "CMD COMO ADMINISTRADOR"
                )
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "bsod_21",
            category = EncyclopediaCategory.BSOD,
            code = "0x00000101",
            title = "CLOCK_WATCHDOG_TIMEOUT",
            vendor = "CPU / Placa",
            meaning = "Uno de los núcleos del procesador dejó de responder por completo y se quedó colgado.",
            failingComponent = "Overclock o undervolt inestable, sobrecalentamiento extremo del CPU, falla de energía VRM o procesador defectuoso.",
            solutionSteps = listOf(
                "Cargar valores de fábrica en BIOS.",
                "Verificar pasta térmica y giro de ventilador / bomba líquida.",
                "Actualizar BIOS a la última versión.",
                "Estresar por núcleo en OCCT."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Restaurar ajustes de BIOS a valores de fábrica",
                    instructions = listOf(
                        "Entra a BIOS (Del o F2 al iniciar) y selecciona 'Load Optimized Defaults', luego guarda con F10. Esto elimina cualquier overclock o curva de voltaje negativa inestable."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Verificar refrigeración física del procesador",
                    instructions = listOf(
                        "Comprueba que el ventilador del disipador gire libremente (o si tiene refrigeración líquida AIO, toca las mangueras y confirma que la bomba esté funcionando).",
                        "Si hace más de 1 año sin mantenimiento o llega a 95°C-100°C rápido, limpia y aplica pasta térmica nueva."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 3: Actualizar BIOS y probar estabilidad por núcleo",
                    instructions = listOf(
                        "Si es un CPU reciente (Intel 13/14 Gen o Ryzen), actualiza la BIOS oficial para corregir voltajes de microcódigo.",
                        "Usa OCCT -> CPU Test para ver si un núcleo específico falla bajo carga."
                    )
                )
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "bsod_22",
            category = EncyclopediaCategory.BSOD,
            code = "0x00000139",
            title = "KERNEL_SECURITY_CHECK_FAILURE",
            vendor = "Windows 10 / 11",
            meaning = "Windows detectó que un archivo interno o controlador alteró una estructura crítica de memoria protegida.",
            failingComponent = "Driver antiguo incompatible con seguridad de Windows 11, RAM defectuosa o archivos dañados.",
            solutionSteps = listOf(
                "Reparar archivos con sfc /scannow y DISM.",
                "Probar memoria RAM con MemTest86 / mdsched.",
                "Actualizar controladores críticos (red, GPU, audio)."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Reparar archivos protegidos de Windows",
                    instructions = listOf(
                        "Abre CMD como Administrador (Inicio -> escribe 'cmd' -> clic derecho -> Ejecutar como administrador).",
                        "Ejecuta primero 'DISM /Online /Cleanup-Image /RestoreHealth' y luego el siguiente comando:"
                    ),
                    command = "sfc /scannow",
                    commandHint = "CMD COMO ADMINISTRADOR"
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Comprobar RAM y actualizar drivers antiguos",
                    instructions = listOf(
                        "Ejecuta 'mdsched.exe' desde Win + R para descartar fallos de bits en RAM.",
                        "Si el error empezó al activar 'Integridad de memoria' en Seguridad de Windows, actualiza tus drivers de red, impresora o webcam antigua."
                    )
                )
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "bsod_23",
            category = EncyclopediaCategory.BSOD,
            code = "0x000000D4",
            title = "BAD_SYSTEM_CONFIG_INFO",
            vendor = "Windows 10 / 11",
            meaning = "La base de datos de configuración interna de Windows (el Registro: archivos SYSTEM y SOFTWARE) se dañó y no sabe cómo arrancar.",
            failingComponent = "Apagón brusco mientras Windows guardaba cambios, archivo BCD corrupto o SSD fallando al escribir.",
            solutionSteps = listOf(
                "Intentar Restaurar sistema desde WinRE.",
                "Revisar disco con chkdsk y reparar archivos desde WinRE.",
                "Verificar salud del SSD antes de reinstalar."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Usar 'Restaurar sistema' desde la pantalla azul de recuperación",
                    instructions = listOf(
                        "En la pantalla de error o WinRE ve a 'Solucionar problemas' -> 'Opciones avanzadas' -> 'Restaurar sistema'.",
                        "Elige un punto de restauración anterior a cuando comenzó el problema y deja que complete el proceso."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Verificar disco y reparar archivos desde CMD en WinRE",
                    instructions = listOf(
                        "Si no hay puntos de restauración, abre 'Símbolo del sistema' en WinRE y corre primero revisión de disco y luego SFC:"
                    ),
                    command = "chkdsk C: /f /r",
                    commandHint = "CMD EN WINRE"
                ),
                GuidedSolutionStep(
                    title = "Paso 3: Revisar salud del SSD antes de formatear",
                    instructions = listOf(
                        "Antes de reinstalar Windows de cero, confirma con CrystalDiskInfo (conectando el SSD en otra PC) que no tenga errores SMART 05/C5/C6."
                    )
                )
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "bsod_24",
            category = EncyclopediaCategory.BSOD,
            code = "0x0000009C",
            title = "MACHINE_CHECK_EXCEPTION",
            vendor = "Hardware / CPU",
            meaning = "El procesador detectó un fallo eléctrico o físico interno irrecuperable en sus circuitos, caché o placa madre.",
            failingComponent = "Fuente de poder inestable, pines doblados en socket de CPU, sobrecalentamiento o VRM/CPU dañado.",
            solutionSteps = listOf(
                "Medir voltajes de fuente ATX (+12V, +5V, +3.3V).",
                "Inspeccionar pines del socket de CPU con lupa.",
                "Revisar pasta térmica y resetear BIOS."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Resetear BIOS y descartar temperaturas extremas",
                    instructions = listOf(
                        "Apaga la PC, quita la corriente, retira la pila redonda CR2032 por 60 segundos y vuelve a colocarla.",
                        "Verifica que el disipador esté bien atornillado y el ventilador gire correctamente."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Medir estabilidad de la fuente de poder (PC escritorio)",
                    instructions = listOf(
                        "Con un multímetro en Voltaje DC (20V), mide con el equipo encendido los cables de la fuente: cable amarillo (+12V, tolerancia 11.4V–12.6V), rojo (+5V) y naranja (+3.3V). Si oscilan o caen bajo carga, prueba con otra fuente."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 3: Inspeccionar pines del socket con Lupa SMD",
                    instructions = listOf(
                        "Si es placa Intel o AM5 recién armada/golpeada, retira el CPU y usa la Lupa SMD para buscar pines doblados o sulfatados en el socket."
                    )
                )
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "bsod_25",
            category = EncyclopediaCategory.BSOD,
            code = "0x00000154",
            title = "UNEXPECTED_STORE_EXCEPTION",
            vendor = "Windows 10 / 11",
            meaning = "Windows intentó leer datos de la memoria comprimida guardada en el disco, pero la lectura falló de golpe.",
            failingComponent = "SSD NVMe/SATA que se desconecta o falla intermitentemente, o RAM inestable.",
            solutionSteps = listOf(
                "Comprobar salud SMART del SSD en CrystalDiskInfo.",
                "Reinsertar SSD M.2 o probar otra ranura.",
                "Ejecutar chkdsk C: /f /r y revisar firmware del SSD."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Revisar salud y temperatura del SSD con CrystalDiskInfo",
                    instructions = listOf(
                        "Abre CrystalDiskInfo apenas inicie Windows. Revisa que no esté en Riesgo/Malo ni presente valores distintos de cero en 05, C5, C6 o Media Errors.",
                        "Comprueba también que su temperatura no supere 70°C-75°C en reposo o uso ligero."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Limpiar y reinsertar físicamente el SSD",
                    instructions = listOf(
                        "Apaga la PC, retira el SSD M.2 (o cambia cable SATA), limpia sus contactos con alcohol isopropílico y vuelve a fijarlo con su tornillo."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 3: Reparar errores de archivo y comprobar memoria RAM",
                    instructions = listOf(
                        "Ejecuta este comando en CMD como Administrador y reinicia para que escanee antes de entrar a Windows:"
                    ),
                    command = "chkdsk C: /f /r",
                    commandHint = "CMD COMO ADMINISTRADOR"
                )
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "bsod_26",
            category = EncyclopediaCategory.BSOD,
            code = "0x000000F7",
            title = "DRIVER_OVERRAN_STACK_BUFFER",
            vendor = "Windows 10 / 11",
            meaning = "Un controlador escribió más datos de los que cabían en su espacio temporal, alterando un sello de seguridad interno de Windows.",
            failingComponent = "Driver de red o video corrupto, malware en el sistema o memoria RAM defectuosa.",
            solutionSteps = listOf(
                "Limpiar drivers críticos e instalar oficiales.",
                "Pasar Windows Defender Offline y reparar con sfc /scannow."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Reparar archivos de Windows y limpiar malware",
                    instructions = listOf(
                        "Abre Seguridad de Windows -> Protección contra virus y amenazas -> Opciones de examen -> 'Examen de Microsoft Defender (sin conexión)' para descartar rootkits.",
                        "Al volver, abre CMD como Administrador y ejecuta:"
                    ),
                    command = "sfc /scannow",
                    commandHint = "CMD COMO ADMINISTRADOR"
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Reinstalar drivers de red y video oficiales",
                    instructions = listOf(
                        "Si ocurrió después de instalar un driver nuevo, entra a Modo Seguro y reviértelo desde Administrador de dispositivos."
                    )
                )
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "bsod_27",
            category = EncyclopediaCategory.BSOD,
            code = "0x0000010E",
            title = "VIDEO_MEMORY_MANAGEMENT_INTERNAL",
            vendor = "Windows / GPU",
            meaning = "El administrador encargado de repartir la memoria de video (VRAM) detectó un error interno grave.",
            failingComponent = "Driver de tarjeta gráfica dañado, VRAM de la GPU defectuosa o sobrecalentamiento.",
            solutionSteps = listOf(
                "Desinstalar driver de video con DDU e instalar versión limpia.",
                "Probar estabilidad de VRAM con OCCT VRAM Test."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Limpiar drivers de video con DDU en Modo Seguro",
                    instructions = listOf(
                        "Entra a Modo Seguro (Shift + Reiniciar -> Solucionar problemas -> Configuración de inicio -> F4).",
                        "Ejecuta DDU para eliminar todo rastro del controlador actual, reinicia e instala la versión WHQL oficial más reciente."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Probar si la memoria física VRAM de la gráfica tiene errores",
                    instructions = listOf(
                        "Descarga OCCT, abre la pestaña 'VRAM', sube el uso al 85%-90% y ejecútalo 10 minutos.",
                        "Si aparecen errores o cuadros/líneas de colores en pantalla (artifacts) y la temperatura está normal, hay un chip de VRAM dañado o desoldado."
                    )
                )
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "bsod_28",
            category = EncyclopediaCategory.BSOD,
            code = "0x000000C5",
            title = "DRIVER_CORRUPTED_EXPOOL",
            vendor = "Windows 10 / 11",
            meaning = "Un controlador corrompió el área compartida de memoria y causó un fallo al intentar leerla.",
            failingComponent = "Controlador con errores de programación o módulo de memoria RAM inestable.",
            solutionSteps = listOf(
                "Actualizar drivers de chipset, red y almacenamiento.",
                "Verificar RAM con mdsched.exe / MemTest86."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Actualizar controladores principales del equipo",
                    instructions = listOf(
                        "Abre Administrador de dispositivos (Win + X) y actualiza especialmente adaptadores de red, controladoras de almacenamiento y chipset desde el sitio oficial del fabricante."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Descartar falla física en la memoria RAM",
                    instructions = listOf(
                        "Presiona Win + R, ejecuta el comando inferior y deja que analice la memoria al reiniciar:"
                    ),
                    command = "mdsched.exe",
                    commandHint = "EJECUTAR (WIN + R)"
                )
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "bsod_29",
            category = EncyclopediaCategory.BSOD,
            code = "0x0000007A",
            title = "KERNEL_DATA_INPAGE_ERROR (0x7A)",
            vendor = "Windows 10 / 11",
            meaning = "Windows intentó traer un bloque necesario desde el archivo oculto de paginación del disco hacia la RAM, pero el disco devolvió error de lectura.",
            failingComponent = "Sectores dañados en disco/SSD (muy frecuente), cable SATA flojo o falla del controlador del disco.",
            solutionSteps = listOf(
                "Revisar SMART en CrystalDiskInfo (atributos 05, C5, C6).",
                "Cambiar cable SATA / reinsertar SSD M.2.",
                "Reparar sectores lógicos con chkdsk C: /f /r."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Revisar estado SMART del disco antes de perder información",
                    instructions = listOf(
                        "Abre CrystalDiskInfo y verifica los contadores 05, C5 y C6. Este error 0x7A casi siempre avisa que el disco está desarrollando sectores malos físicos.",
                        "Si marca 'Riesgo' o 'Malo', respalda los archivos del cliente de inmediato y cotiza un SSD nuevo."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Revisar cable SATA o ranura M.2 y reparar tabla de archivos",
                    instructions = listOf(
                        "Reemplaza el cable SATA (o reencaja el SSD M.2) y luego ejecuta en CMD como Administrador:"
                    ),
                    command = "chkdsk C: /f /r",
                    commandHint = "CMD COMO ADMINISTRADOR"
                )
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "bsod_30",
            category = EncyclopediaCategory.BSOD,
            code = "0x000000C1",
            title = "SPECIAL_POOL_DETECTED_MEMORY_CORRUPTION",
            vendor = "Windows / Kernel",
            meaning = "La herramienta vigilante Driver Verifier atrapó a un controlador escribiendo fuera de su zona permitida.",
            failingComponent = "Driver de terceros defectuoso detectado mientras Driver Verifier estaba encendido.",
            solutionSteps = listOf(
                "Apagar Driver Verifier desde WinRE con verifier /reset.",
                "Actualizar o quitar el driver indicado en el volcado."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Desactivar Driver Verifier para que Windows vuelva a arrancar",
                    instructions = listOf(
                        "Si el equipo entra en bucle y no llega al escritorio, entra a WinRE (Solucionar problemas -> Opciones avanzadas -> Símbolo del sistema).",
                        "Escribe exactamente el siguiente comando, pulsa Enter y reinicia:"
                    ),
                    command = "verifier /reset",
                    commandHint = "CMD EN WINRE / ADMINISTRADOR"
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Quitar o actualizar el driver señalado",
                    instructions = listOf(
                        "Anota el nombre del archivo .sys que salió en la pantalla azul y actualiza o desinstala ese dispositivo desde Administrador de dispositivos."
                    )
                )
            ),
            severity = SeverityLevel.BAJA
        )
    )
}
