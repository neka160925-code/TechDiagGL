package com.example.data

import com.example.model.ChecklistGuide
import com.example.model.ChecklistStep

object OfflineChecklistsData {
    val guides: List<ChecklistGuide> = listOf(
        ChecklistGuide(
            id = "cl_no_power",
            title = "Equipo Totalmente Muerto / No Enciende",
            subtitle = "Secuencia ordenada desde cargador hasta rieles primarios ALW y EC.",
            estimatedTime = "20-35 min",
            steps = listOf(
                ChecklistStep(
                    id = "np_1",
                    title = "1. Verificar cargador y conector DC/USB-C",
                    explanation = "Mide el voltaje en la punta del cargador (19V-20V DC). En cargadores Dell/HP revisa el pin central ID; en USB-C revisa con amperímetro si negocia 20V o se queda en 5V.",
                    expectedResult = "19.0V-20.0V estables sin caída al conectar."
                ),
                ChecklistStep(
                    id = "np_2",
                    title = "2. Prueba de consumo en fuente de laboratorio",
                    explanation = "Conecta la placa con fuente regulada a 19V limitando corriente a 2.0A-3.0A (sin batería). Observa el consumo inicial en mA antes de pulsar Power.",
                    expectedResult = "Consumo normal en standby: 0.005A a 0.030A (5-30 mA). >100 mA sin encender indica fuga o corto en ALW/VIN."
                ),
                ChecklistStep(
                    id = "np_3",
                    title = "3. Medir MOSFETs de entrada y resistencia de carga (CLR)",
                    explanation = "Mide voltaje en drenador y surtidor del primer y segundo MOSFET de entrada y en la resistencia shunt de 10 mΩ (CLR). Si el cargador se protege, mide modo diodo a tierra en la CLR.",
                    expectedResult = "19V presentes en CLR y lectura >0.350V en modo diodo."
                ),
                ChecklistStep(
                    id = "np_4",
                    title = "4. Confirmar voltajes primarios +3.3V_ALW y +5V_ALW",
                    explanation = "Ubica las dos bobinas principales cercanas al IC buck primario (ej. TPS51225). Mide voltaje DC en ambas y verifica que ninguna esté en corto en modo diodo.",
                    expectedResult = "3.3V y 5.0V presentes (o al menos LDO 3.3V en Standby según diseño)."
                ),
                ChecklistStep(
                    id = "np_5",
                    title = "5. Verificar botón Power (PWRBTN#) y chip BIOS",
                    explanation = "Mide voltaje en el pin del botón de encendido y en el pin 8 (VCC) del chip BIOS SPI. Al presionar Power el voltaje del botón debe caer momentáneamente a 0V.",
                    expectedResult = "3.3V en botón Power que cae a 0V al pulsar, y 3.3V/1.8V en pin 8 del BIOS."
                ),
                ChecklistStep(
                    id = "np_6",
                    title = "6. Revisar pila CMOS y cristal 32.768 kHz",
                    explanation = "Mide voltaje de la pila CMOS CR2032/ML1220 y prueba encender sin pila CMOS (algunas placas con pila <2.5V bloquean el encendido).",
                    expectedResult = "Pila >= 2.9V; descartar bloqueo de circuito RTC."
                )
            )
        ),
        ChecklistGuide(
            id = "cl_no_video",
            title = "Enciende pero No Da Video",
            subtitle = "Descarte rápido de RAM, salida externa, secuencia de bobinas y BIOS.",
            estimatedTime = "15-25 min",
            steps = listOf(
                ChecklistStep(
                    id = "nv_1",
                    title = "1. Probar monitor externo y respuesta de Caps Lock",
                    explanation = "Conecta un monitor por HDMI/DP y observa si el LED de Caps Lock o Num Lock cambia al pulsarlo (indica que el POST pasó y el problema es solo pantalla/cable eDP/backlight).",
                    expectedResult = "Si hay video externo o Caps Lock responde, revisar panel LCD, flex eDP o fusible de backlight."
                ),
                ChecklistStep(
                    id = "nv_2",
                    title = "2. Desconectar periféricos y unidades de almacenamiento",
                    explanation = "Retira SSD, HDD, módulo Wi-Fi, teclado y touchpad dejando únicamente placa, procesador y un módulo de RAM.",
                    expectedResult = "Descartar periférico en corto bloqueando el bus PCIe/USB."
                ),
                ChecklistStep(
                    id = "nv_3",
                    title = "3. Limpiar y rotar memoria RAM",
                    explanation = "Limpia los contactos del módulo SO-DIMM/DIMM con alcohol isopropílico y prueba un solo módulo conocido bueno en cada ranura.",
                    expectedResult = "Descarta memoria muerta o slot sucio."
                ),
                ChecklistStep(
                    id = "nv_4",
                    title = "4. Medir voltajes en TODAS las bobinas en estado S0",
                    explanation = "Con la placa encendida, mide una por una todas las bobinas: 3.3V, 5V, RAM (1.2V/1.1V), PCH (1.05V/1.8V), VCore (0.7V-1.2V) y VCCGT.",
                    expectedResult = "Todas las bobinas esenciales con voltaje estable; si falta VCore o RAM, ahí está la etapa detenida."
                ),
                ChecklistStep(
                    id = "nv_5",
                    title = "5. Verificar consumo en fuente y reprogramar BIOS",
                    explanation = "Un consumo estático en 0.25A-0.45A sin variaciones suele indicar falta de VCore o BIOS corrupta. Respalda el chip SPI original antes de flashear dump limpio.",
                    expectedResult = "Consumo dinámico con picos de lectura POST (>0.7A-1.5A)."
                )
            )
        ),
        ChecklistGuide(
            id = "cl_overheat",
            title = "Se Apaga Bajo Carga / Sobrecalentamiento",
            subtitle = "Control térmico, flujo de aire, VRM y pruebas de estrés.",
            estimatedTime = "25-40 min",
            steps = listOf(
                ChecklistStep(
                    id = "oh_1",
                    title = "1. Inspeccionar rejillas, disipador y curva de ventilador",
                    explanation = "Revisa si hay pelusa obstruyendo las aletas de cobre entre ventilador y radiador y confirma que el ventilador gire libremente sin vibración.",
                    expectedResult = "Flujo de aire libre y RPM acordes a temperatura."
                ),
                ChecklistStep(
                    id = "oh_2",
                    title = "2. Evaluar heatpipes (tubos de cobre)",
                    explanation = "Con el equipo caliente, toca con cuidado ambos extremos del heatpipe: si la zona sobre el CPU quema pero el extremo junto al ventilador está frío, el heatpipe perdió el gas interno.",
                    expectedResult = "Transferencia térmica uniforme en todo el heatpipe."
                ),
                ChecklistStep(
                    id = "oh_3",
                    title = "3. Renovar pasta térmica y thermal pads VRM/VRAM",
                    explanation = "Limpia pasta seca con alcohol isopropílico, aplica pasta de alta conductividad en CPU/GPU y respeta el espesor exacto (0.5mm/1.0mm/1.5mm) de los pads en VRM y VRAM.",
                    expectedResult = "Contacto uniforme sin dejar la matriz sin presión."
                ),
                ChecklistStep(
                    id = "oh_4",
                    title = "4. Monitorear sensores en HWiNFO64 + OCCT",
                    explanation = "Ejecuta prueba combinada CPU+GPU observando CPU Package, GPU HotSpot, VRM MOS y frecuencias para detectar Thermal Throttling o apagado súbito por OCP de fuente.",
                    expectedResult = "CPU < 88°C bajo carga sostenida sin caídas bruscas de voltaje."
                )
            )
        ),
        ChecklistGuide(
            id = "cl_bootloop",
            title = "Bucle de Reparación Automática / No Inicia Windows",
            subtitle = "Diagnóstico de unidad SSD, tabla EFI/BCD y reparación lógica.",
            estimatedTime = "20-30 min",
            steps = listOf(
                ChecklistStep(
                    id = "bl_1",
                    title = "1. Verificar orden de arranque y modo SATA/VMD en BIOS",
                    explanation = "Comprueba que el disco aparezca detectado en BIOS con su capacidad real y valida si el controlador está en AHCI o RAID/Intel VMD.",
                    expectedResult = "Unidad visible con nombre y capacidad correctos."
                ),
                ChecklistStep(
                    id = "bl_2",
                    title = "2. Revisar salud SMART antes de escribir en el disco",
                    explanation = "Arranca un USB Live (WinPE/Hiren's) y abre CrystalDiskInfo. Si el disco tiene errores críticos o sectores pendientes, resguarda archivos antes de ejecutar chkdsk.",
                    expectedResult = "Estado Bueno (azul) sin sectores pendientes ni reasignados crecientes."
                ),
                ChecklistStep(
                    id = "bl_3",
                    title = "3. Ejecutar CHKDSK y reparar archivos de sistema offline",
                    explanation = "Desde CMD en WinRE ejecuta: chkdsk C: /f y luego sfc /scannow /offbootdir=C:\\ /offwindir=C:\\Windows.",
                    expectedResult = "Sistema de archivos NTFS limpio y sin archivos protegidos dañados."
                ),
                ChecklistStep(
                    id = "bl_4",
                    title = "4. Reconstruir partición de arranque EFI / BCD",
                    explanation = "Usa diskpart para asignar letra S: al volumen FAT32 de ~100MB y ejecuta: bcdboot C:\\Windows /s S: /f UEFI.",
                    expectedResult = "'Boot files successfully created' y arranque normal."
                )
            )
        ),
        ChecklistGuide(
            id = "cl_maintenance",
            title = "Mantenimiento Preventivo Completo",
            subtitle = "Protocolo profesional de recepción, limpieza, calibración y entrega.",
            estimatedTime = "45-60 min",
            steps = listOf(
                ChecklistStep(
                    id = "mp_1",
                    title = "1. Recepción y prueba base de funciones",
                    explanation = "Antes de abrir el equipo verifica cámara, micrófono, teclado completo, touchpad, puertos USB, HDMI, audio, Wi-Fi y desgaste de batería con powercfg /batteryreport.",
                    expectedResult = "Registro completo de fallas previas antes de desarmar."
                ),
                ChecklistStep(
                    id = "mp_2",
                    title = "2. Desconexión inmediata de batería al abrir",
                    explanation = "Al retirar la tapa inferior, desconecta primero la batería principal y pulsa Power 5 segundos para descargar capacitores antes de manipular flex o disipador.",
                    expectedResult = "Placa sin energía residual antes de usar herramientas metálicas."
                ),
                ChecklistStep(
                    id = "mp_3",
                    title = "3. Limpieza interna, bisagras y sistema térmico",
                    explanation = "Sopletea ventiladores sujetando las aspas para no dañar el buje, lubrica/ajusta tensión de bisagras si están duras y reemplaza pasta térmica.",
                    expectedResult = "Disipación óptima y apertura suave sin tensión en carcasa."
                ),
                ChecklistStep(
                    id = "mp_4",
                    title = "4. Verificación final y estrés de entrega",
                    explanation = "Verifica tornillería completa sin tornillos largos en zonas cortas, confirma temperaturas en HWiNFO64, prueba carga de batería y limpieza exterior.",
                    expectedResult = "Equipo estable, silencioso y listo para entrega al cliente."
                )
            )
        )
    )
}
