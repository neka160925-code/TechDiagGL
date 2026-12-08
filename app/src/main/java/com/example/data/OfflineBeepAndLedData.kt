package com.example.data

import com.example.model.EncyclopediaCategory
import com.example.model.EncyclopediaItem
import com.example.model.GuidedSolutionStep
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
            meaning = "Al encender, la placa madre no logra comunicarse bien con el primer bloque de memoria RAM y detiene el arranque.",
            failingComponent = "Módulo RAM mal encajado, contactos dorados sucios o ranura DIMM con polvo.",
            solutionSteps = listOf(
                "Retirar y limpiar pines de la RAM con alcohol isopropílico.",
                "Probar un solo módulo en el slot A2/B2.",
                "Verificar voltaje VDDQ en ranura DIMM."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Retirar la RAM y limpiar sus pines dorados",
                    instructions = listOf(
                        "Desconecta el cable de corriente de la PC y presiona el botón Power 5 segundos para descargar energía.",
                        "Abre las pestañas laterales del zócalo de RAM, saca el módulo y limpia sus contactos dorados con una goma blanca suave o alcohol isopropílico."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Probar un solo módulo en la ranura recomendada",
                    instructions = listOf(
                        "Si tienes 2 o más memorias, instala solo una en la ranura A2 (segunda contando desde el procesador) presionando hasta que haga clic arriba y abajo."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 3: Medir voltaje de la memoria si sigue pitando",
                    instructions = listOf(
                        "Con multímetro en Voltaje DC (20V), punta negra a chasis metálico y roja en la bobina cercana a la RAM: verifica 1.2V (DDR4), 1.1V (DDR5) o 1.5V/1.35V (DDR3)."
                    )
                )
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "beep_ami_2",
            category = EncyclopediaCategory.BEEP_BIOS,
            code = "AMI: 2 cortos",
            title = "Error de paridad en circuito de memoria",
            vendor = "AMI BIOS",
            meaning = "La comprobación rápida inicial de la memoria RAM arrojó errores de lectura apenas encendió el equipo.",
            failingComponent = "Módulo RAM dañado o configuración de frecuencia guardada corrupta en CMOS.",
            solutionSteps = listOf(
                "Resetear CMOS retirando pila CR2032 60 segundos.",
                "Probar con otro módulo DDR conocido en buen estado."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Borrar ajustes de memoria (Reset CMOS)",
                    instructions = listOf(
                        "Desenchufa el cable de corriente de la pared, ubica la pila redonda plateada (CR2032) en la placa madre y sácala con cuidado.",
                        "Espera 60 segundos (o presiona el botón de encendido 10 segundos sin cable), vuelve a colocar la pila y enciende."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Probar módulo de taller conocido bueno",
                    instructions = listOf(
                        "Coloca una memoria RAM de prueba funcional en tu banco para confirmar si el módulo del cliente está dañado."
                    )
                )
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "beep_ami_3",
            category = EncyclopediaCategory.BEEP_BIOS,
            code = "AMI: 3 cortos",
            title = "Fallo en los primeros 64KB de RAM base",
            vendor = "AMI BIOS",
            meaning = "La placa intentó escribir y leer los primeros bloques de la memoria RAM y falló por completo.",
            failingComponent = "RAM defectuosa, suciedad en ranura DIMM o pines doblados en el socket del CPU.",
            solutionSteps = listOf(
                "Intercambiar módulos de ranura y probar uno por uno.",
                "Revisar pines del socket de CPU si es plataforma LGA."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Probar un módulo por cada ranura",
                    instructions = listOf(
                        "Limpia los contactos con alcohol isopropílico y prueba un solo módulo en cada slot por separado para saber si falló la RAM o una ranura específica de la placa."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Inspeccionar pines del procesador",
                    instructions = listOf(
                        "Como el controlador de memoria vive dentro del CPU, si ninguna ranura funciona con una RAM buena, retira el procesador y revisa con la Lupa SMD si hay pines doblados o pasta térmica sucia."
                    )
                )
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "beep_ami_4",
            category = EncyclopediaCategory.BEEP_BIOS,
            code = "AMI: 4 cortos",
            title = "Fallo del temporizador del sistema (System Timer)",
            vendor = "AMI BIOS",
            meaning = "El reloj interno que marca el ritmo de trabajo de la placa madre (cristal de 32.768 kHz o chipset) no está latiendo.",
            failingComponent = "Pila CMOS agotada, cristal RTC 32.768 kHz o falla en PCH / Super I/O.",
            solutionSteps = listOf(
                "Medir pila CMOS (>2.9V) y reemplazar si está baja.",
                "Verificar oscilación en cristal 32.768 kHz y capacitores cercanos."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Medir y cambiar la pila redonda CMOS (CR2032)",
                    instructions = listOf(
                        "Saca la pila CR2032 de la placa madre y pon tu multímetro en Voltaje DC (20V): punta negra abajo, roja arriba.",
                        "Si marca menos de 2.8V, cámbiala por una nueva de 3.0V (algunas placas fallan en reloj interno cuando baja mucho)."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Inspeccionar zona del cristal 32.768 kHz en placa",
                    instructions = listOf(
                        "Busca el pequeño cilindro metálico plateado cerca del PCH/chipset y revisa con la Lupa SMD si hay humedad, sulfato o condensadores diminutos en corto alrededor."
                    )
                )
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "beep_ami_5",
            category = EncyclopediaCategory.BEEP_BIOS,
            code = "AMI: 5 cortos",
            title = "Error del procesador (CPU)",
            vendor = "AMI BIOS",
            meaning = "El procesador no logra despertar: le falta energía, tiene mal contacto en el socket o la BIOS es demasiado vieja para reconocerlo.",
            failingComponent = "Cable CPU_PWR de 4/8 pines suelto, pines doblados, falta de voltaje VCore o BIOS desactualizada.",
            solutionSteps = listOf(
                "Medir alimentación CPU_PWR (8 pines) y fases VCore.",
                "Reinsertar CPU e inspeccionar pines del socket.",
                "Verificar si la versión de BIOS soporta ese procesador."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Verificar el conector superior de energía CPU_PWR (4+4 o 8 pines)",
                    instructions = listOf(
                        "Confirma que el conector cerca de la esquina superior izquierda de la placa madre esté conectado hasta el fondo (muchos olvidan conectarlo al armar).",
                        "Mide 12V en los pines amarillos del cable CPU_PWR respecto a chasis."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Revisar compatibilidad de BIOS y pines del socket",
                    instructions = listOf(
                        "Si acaban de actualizar el procesador (ej. Ryzen 5000 en placa B450), la BIOS vieja no lo reconoce y lanza 5 pitidos; requiere actualizar BIOS con un CPU anterior o botón BIOS Flashback.",
                        "Si no se cambió CPU, retíralo e inspecciona pines del socket con lupa."
                    )
                )
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "beep_ami_6",
            category = EncyclopediaCategory.BEEP_BIOS,
            code = "AMI: 6 cortos",
            title = "Fallo de controlador de teclado / Gate A20",
            vendor = "AMI BIOS",
            meaning = "El chip encargado del teclado y control básico (Super I/O / EC) está bloqueado o no responde.",
            failingComponent = "Teclado USB/PS2 en corto, puerto USB dañado o chip Super I/O con sulfatación.",
            solutionSteps = listOf(
                "Desconectar todos los periféricos USB y teclado PS/2.",
                "Inspeccionar EC/Super I/O por sulfatación o temperatura."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Desconectar todos los accesorios USB y frontales",
                    instructions = listOf(
                        "Desenchufa teclado, mouse, impresora y desconecta el cable USB frontal del gabinete en la placa madre. Un teclado con fuga o puerto USB roto bloquea el chip Super I/O."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Inspección visual del chip Super I/O (EC)",
                    instructions = listOf(
                        "Usa la Lupa SMD sobre el chip cuadrado grande de ~128 pines (ej. ITE / Nuvoton) buscando patitas verdes oxidadas o humedad."
                    )
                )
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "beep_ami_8",
            category = EncyclopediaCategory.BEEP_BIOS,
            code = "AMI: 8 cortos",
            title = "Error de memoria de video (Display Memory)",
            vendor = "AMI BIOS",
            meaning = "La placa madre no detecta respuesta de la tarjeta gráfica o falló su prueba inicial de memoria de video.",
            failingComponent = "Tarjeta gráfica dedicada mal encajada, falta de cables PCIe de 6/8 pines o VRAM dañada.",
            solutionSteps = listOf(
                "Limpiar contactos PCIe de la GPU y asegurar conectores de 6/8 pines.",
                "Probar con video integrado retirando la GPU dedicada."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Reinsertar la tarjeta gráfica y revisar sus cables de fuente",
                    instructions = listOf(
                        "Apaga la PC, saca la GPU del puerto PCIe x16, limpia su peine dorado con alcohol isopropílico y vuelve a insertarla firme hasta que trabe el seguro.",
                        "Asegúrate de conectar TODOS los enchufes de energía PCIe (6 u 8 pines) que pide la tarjeta."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Probar arrancando sin la tarjeta gráfica",
                    instructions = listOf(
                        "Si tu procesador tiene gráficos integrados, retira la tarjeta dedicada y conecta el cable HDMI/VGA directo a la placa madre para confirmar si da imagen."
                    )
                )
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "beep_ami_9",
            category = EncyclopediaCategory.BEEP_BIOS,
            code = "AMI: 9 cortos",
            title = "Error de suma de verificación ROM BIOS",
            vendor = "AMI BIOS",
            meaning = "El programa guardado dentro del chip BIOS está dañado (corrupto), normalmente por un corte de luz durante una actualización.",
            failingComponent = "Chip BIOS SPI con datos corruptos o falla física.",
            solutionSteps = listOf(
                "Respaldar y reprogramar el chip BIOS SPI con programador externo (CH341A / RT809F).",
                "Verificar alimentación 3.3V / 1.8V del chip BIOS."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Verificar voltaje de alimentación del chip BIOS",
                    instructions = listOf(
                        "Ubica el chip SPI de 8 pines (ej. Winbond 25Q64/25Q128) y mide con multímetro el pin 8 (VCC): debe tener 3.3V o 1.8V según modelo antes de intentar grabarlo."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Reprogramar el archivo BIOS limpio con CH341A",
                    instructions = listOf(
                        "SIEMPRE guarda primero una copia del archivo original (.bin) aunque esté corrupto (ahí viven números de serie y región ME).",
                        "Usa adaptador de 1.8V si el chip es de 1.8V para no quemarlo, borra, graba el dump verificado y verifica checksum."
                    )
                )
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
            meaning = "La placa madre no encontró la tarjeta de video al encender.",
            failingComponent = "Tarjeta gráfica mal asentada, ranura PCIe sucia o falla física de GPU.",
            solutionSteps = listOf(
                "Reinsertar tarjeta gráfica y limpiar slot PCIe.",
                "Probar con otra GPU o salida integrada."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Limpiar conector y reencajar la tarjeta de video",
                    instructions = listOf(
                        "Saca la tarjeta de video, limpia sus pines con goma blanca y sopla el polvo del puerto PCIe. Insértala firme y atorníllala bien al gabinete."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Probar con salida integrada o gráfica de prueba",
                    instructions = listOf(
                        "Retira la tarjeta dedicada y conecta el monitor a la placa madre (o coloca una gráfica básica de prueba) para aislar si el fallo es la GPU o el puerto PCIe."
                    )
                )
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "beep_award_2",
            category = EncyclopediaCategory.BEEP_BIOS,
            code = "Award: 1 largo + 3 cortos",
            title = "No se detecta video / Falla VRAM",
            vendor = "Award BIOS",
            meaning = "No se pudo encender el circuito de imagen o la memoria propia de la tarjeta gráfica respondió con errores.",
            failingComponent = "Tarjeta de video o sus conectores de corriente auxiliar.",
            solutionSteps = listOf(
                "Verificar alimentación auxiliar PCIe de la tarjeta gráfica.",
                "Probar tarjeta en otro equipo."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Comprobar conectores de energía y reencajar GPU",
                    instructions = listOf(
                        "Verifica que los conectores de 6/8 pines de la gráfica tengan +12V estables y que la GPU entre recta hasta el tope."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Descartar GPU probándola en otra PC",
                    instructions = listOf(
                        "Monta la tarjeta gráfica en otro equipo de taller: si en el otro equipo tampoco da imagen, confirma falla física en la GPU/VRAM."
                    )
                )
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "beep_award_3",
            category = EncyclopediaCategory.BEEP_BIOS,
            code = "Award: Pitidos largos continuos",
            title = "RAM no detectada o mal asentada",
            vendor = "Award BIOS",
            meaning = "El equipo repite pitidos largos porque no detecta ningún módulo de memoria RAM usable.",
            failingComponent = "RAM mal encajada, pines sucios o falta de voltaje DRAM.",
            solutionSteps = listOf(
                "Presionar firmemente ambos seguros del DIMM.",
                "Probar con otro módulo conocido bueno."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Reinsertar limpiando contactos dorados",
                    instructions = listOf(
                        "Retira la RAM, pasa una goma blanca por los pines, limpia los residuos y empújala firme hasta que ambos seguros cierren por sí solos."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Probar módulo alternativo",
                    instructions = listOf(
                        "Prueba una memoria RAM funcional de tu taller para descartar que la del cliente murió."
                    )
                )
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "beep_award_4",
            category = EncyclopediaCategory.BEEP_BIOS,
            code = "Award: Pitidos agudos/graves alternados",
            title = "Sobrecalentamiento o falla crítica de CPU",
            vendor = "Award BIOS",
            meaning = "Suena como sirena de policía: el procesador superó la temperatura crítica o su ventilador/voltaje está fallando.",
            failingComponent = "Disipador despegado, ventilador CPU_FAN desconectado o falla en VRM.",
            solutionSteps = listOf(
                "Verificar giro del ventilador CPU_FAN y fijación del disipador.",
                "Cambiar pasta térmica y medir temperaturas."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Revisar al instante el ventilador y anclajes del disipador",
                    instructions = listOf(
                        "Apaga inmediatamente. Comprueba que el cable del ventilador esté en el conector llamado 'CPU_FAN' y que las 4 patas del disipador estén firmes sin holgura."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Renovar pasta térmica",
                    instructions = listOf(
                        "Limpia la pasta seca vieja con alcohol isopropílico y coloca una gota nueva del tamaño de un guisante en el centro del CPU antes de fijar el disipador."
                    )
                )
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
            meaning = "El patrón de grupos de pitidos avisa un problema leyendo o refrescando la memoria RAM.",
            failingComponent = "Módulo RAM sucio o ranura de memoria.",
            solutionSteps = listOf(
                "Retirar módulos, limpiar zócalos y probar de uno en uno.",
                "Comprobar alimentación VDDQ de memoria."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Limpiar módulos y probar individualmente",
                    instructions = listOf(
                        "Apaga y quita la batería/cable. Limpia contactos de RAM con alcohol isopropílico y prueba de un módulo a la vez."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Medir voltaje VDDQ en bobina de RAM",
                    instructions = listOf(
                        "Si ninguno funciona, mide el riel de RAM en la placa (1.2V DDR4, 1.35V DDR3L, 1.5V DDR3) con multímetro en DC."
                    )
                )
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "beep_phoenix_2",
            category = EncyclopediaCategory.BEEP_BIOS,
            code = "Phoenix: 3-3-4 / 3-2-4",
            title = "Fallo de video o controlador de teclado",
            vendor = "Phoenix BIOS",
            meaning = "3-3-4 significa que falló la pantalla/video; 3-2-4 significa que el controlador del teclado (EC/KBC) no responde.",
            failingComponent = "Chip de video / cable pantalla eDP o teclado en corto bloqueando el EC.",
            solutionSteps = listOf(
                "Para 3-3-4: probar monitor externo, reinsertar GPU o revisar LCD/eDP.",
                "Para 3-2-4: desconectar teclado interno de laptop y probar encendido."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Si suena 3-3-4 (Video)",
                    instructions = listOf(
                        "Conecta un monitor por HDMI o VGA para ver si da video externo. Si es PC torre, reencaja la gráfica; si es laptop, revisa el cable flex eDP."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Si suena 3-2-4 (Controlador de Teclado)",
                    instructions = listOf(
                        "Desconecta el cable flex ancho del teclado interno en la laptop (y los USB) y enciende con botón o puente para descartar que un teclado sulfatado esté bloqueando la placa."
                    )
                )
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
            meaning = "La luz de Mayúsculas (Caps Lock) parpadea 2 veces lentas y 2 rápidas porque el programa BIOS está dañado.",
            failingComponent = "Chip SPI BIOS corrupto o actualización de BIOS interrumpida.",
            solutionSteps = listOf(
                "Recuperación con teclas Win + B + Power.",
                "Crear USB de recuperación HP BIOS Recovery.",
                "Flashear chip BIOS con programador CH341A."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Intentar recuperación de emergencia HP con combinación de teclas",
                    instructions = listOf(
                        "Apaga la laptop por completo y deja conectado el cargador.",
                        "Mantén presionadas las teclas Windows + B al mismo tiempo, y sin soltarlas presiona el botón de encendido por 3 segundos; luego suelta Power pero sigue sosteniendo Win + B unos 10 segundos hasta que pite o aparezca 'HP BIOS Update'."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Usar memoria USB HP BIOS Recovery desde otra PC",
                    instructions = listOf(
                        "Si no arranca sola, descarga en otro PC el archivo BIOS oficial de HP de ese modelo exacto, ejecútalo y elige la opción 'Crear unidad USB de recuperación', conéctala en la HP dañada y repite Win + B + Power."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 3: Reprogramación directa con programador SPI (CH341A)",
                    instructions = listOf(
                        "Si sigue el parpadeo 2.2, desuelda el chip SPI BIOS de 8 pines, guarda respaldo del archivo original y graba un dump limpio."
                    )
                )
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "led_hp_2",
            category = EncyclopediaCategory.LED_CODE,
            code = "HP: 3 largos + 2 cortos (Caps Lock)",
            title = "Error de memoria RAM (3.2)",
            vendor = "HP",
            meaning = "La luz de Mayúsculas parpadea 3 veces lentas y 2 rápidas porque la laptop no reconoce o rechaza la memoria RAM.",
            failingComponent = "Módulo SO-DIMM sucio/dañado, zócalo flojo o falta de alimentación VDDQ.",
            solutionSteps = listOf(
                "Limpiar contactos de SO-DIMM y probar en otro slot.",
                "Medir voltaje en bobina de RAM (1.2V / 1.1V / 1.35V)."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Limpiar y probar cada módulo RAM en una sola ranura",
                    instructions = listOf(
                        "Desconecta cargador y batería interna. Retira la RAM, limpia los contactos dorados con alcohol isopropílico o goma blanca y prueba un solo módulo a la vez."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Medir voltaje en la bobina de la RAM",
                    instructions = listOf(
                        "Pon multímetro en Voltaje DC (20V), punta negra a tierra y roja en la bobina cercana al zócalo de RAM: confirma 1.2V (DDR4), 1.1V (DDR5) o 1.35V (DDR3L)."
                    )
                )
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "led_hp_3",
            category = EncyclopediaCategory.LED_CODE,
            code = "HP: 5 parpadeos blancos/ámbar",
            title = "Fallo general de placa base (System Board)",
            vendor = "HP",
            meaning = "El circuito controlador detectó que uno de los voltajes internos principales nunca encendió o la placa tiene protección activa.",
            failingComponent = "Fuente interna 3.3V/5V ALW o VCore, MOSFET en corto o chip EC.",
            solutionSteps = listOf(
                "Hacer descarga eléctrica (Hard Reset 30s).",
                "Medir secuencia de bobinas (3.3V/5V ALW -> RAM -> VCore)."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Realizar descarga estática completa (Hard Reset)",
                    instructions = listOf(
                        "Desenchufa el cargador, abre la tapa trasera y desconecta el conector de la batería interna.",
                        "Mantén presionado el botón de encendido durante 30 segundos seguidos, conecta solo el cargador (sin batería) e intenta encender."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Revisar cortos y voltajes en bobinas en placa",
                    instructions = listOf(
                        "Sin corriente, mide en Modo Diodo cada bobina gris contra tierra para hallar cortos (<0.005V en líneas de 3.3V/5V/1.2V). Luego con cargador verifica en orden: 3.3V/5V ALW -> 1.2V RAM -> VCore."
                    )
                )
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
            meaning = "El LED de batería/encendido parpadea 2 veces ámbar y 1 blanco: el procesador no arranca o le falta su voltaje principal.",
            failingComponent = "Etapa VCore del procesador, señal VR_ON ausente o CPU/SoC soldado dañado.",
            solutionSteps = listOf(
                "Medir impedancia y voltaje en bobinas VCore y VCCGT.",
                "Verificar señal VR_ON hacia el IC controlador PWM."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Medir resistencia y voltaje en bobinas del CPU (VCore)",
                    instructions = listOf(
                        "Con multímetro en ohmios (sin corriente), verifica que VCore no marque 0.0 Ω exactos (un VCore sano suele medir entre 2 Ω y 15 Ω en laptops modernas; 0.0 Ω indica MOSFET o CPU en corto).",
                        "Al encender, verifica si aparece ~0.8V–1.1V en esas bobinas."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Revisar activación del controlador PWM (VR_ON)",
                    instructions = listOf(
                        "Si hay 0V en VCore pero sin corto, busca en el esquemático la señal VR_ON (3.3V) llegando al controlador PWM del procesador."
                    )
                )
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "led_dell_2",
            category = EncyclopediaCategory.LED_CODE,
            code = "Dell: 2 Ámbar + 3 Blanco",
            title = "No se detecta memoria RAM",
            vendor = "Dell",
            meaning = "2 destellos ámbar y 3 blancos indican que el sistema no detecta ningún módulo de RAM conectado o legible.",
            failingComponent = "RAM suelta o sucia, ranura dañada o falta de voltaje DRAM.",
            solutionSteps = listOf(
                "Limpiar módulos y probar uno a la vez.",
                "Revisar voltajes VDDQ y VREF_DQ en el slot."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Limpiar pines y probar una memoria por slot",
                    instructions = listOf(
                        "Desconecta cargador y batería. Limpia la memoria con goma blanca/alcohol isopropílico e insértala firme hasta hacer clic."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Comprobar alimentación de la ranura RAM",
                    instructions = listOf(
                        "Si probaste con una RAM buena de taller y sigue igual, mide en Voltaje DC la bobina de alimentación DRAM (1.2V DDR4 / 1.1V DDR5)."
                    )
                )
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "led_dell_3",
            category = EncyclopediaCategory.LED_CODE,
            code = "Dell: 2 Ámbar + 4 Blanco",
            title = "Fallo de memoria / RAM inválida",
            vendor = "Dell",
            meaning = "2 ámbar y 4 blancos significan que Dell ve la memoria, pero el módulo falla la prueba o es del voltaje equivocado (ej. DDR3 normal en lugar de DDR3L).",
            failingComponent = "Módulo RAM incompatible (1.5V vs 1.35V) o módulo defectuoso.",
            solutionSteps = listOf(
                "Confirmar etiqueta exacta (PC3L = 1.35V vs PC3 = 1.5V, o DDR4).",
                "Reemplazar por módulo compatible."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Verificar compatibilidad exacta en la etiqueta de la RAM",
                    instructions = listOf(
                        "Lee la etiqueta del módulo: en Dell antiguos suele exigir 'PC3L' (1.35V de bajo voltaje); si pones 'PC3' (1.5V) dará exactamente 2 ámbar + 4 blanco."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Probar otro módulo compatible",
                    instructions = listOf(
                        "Sustituye por un módulo del tipo y frecuencia correctos para ese modelo."
                    )
                )
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "led_dell_4",
            category = EncyclopediaCategory.LED_CODE,
            code = "Dell: 2 Ámbar + 7 Blanco",
            title = "Fallo de pantalla LCD / cable eDP",
            vendor = "Dell",
            meaning = "2 ámbar y 7 blancos indican que la laptop enciende pero no recibe respuesta de la pantalla interna.",
            failingComponent = "Cable flex eDP flojo/cortado, panel LCD dañado o fusible de pantalla en placa.",
            solutionSteps = listOf(
                "Probar imagen por HDMI externo.",
                "Desconectar batería y revisar conector eDP y fusibles LCDVDD/Backlight."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Conectar monitor externo por HDMI para confirmar que el equipo sí da video",
                    instructions = listOf(
                        "Conecta un monitor o TV por HDMI/DisplayPort: si ahí sí se ve Windows/BIOS, la placa y GPU están bien y el fallo está solo en pantalla o flex."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Reencajar cable eDP y revisar fusibles (SIEMPRE sin batería)",
                    instructions = listOf(
                        "IMPORTANTE: Desconecta SIEMPRE el cargador y la batería interna antes de tocar el cable de la pantalla (un chispazo quema el procesador).",
                        "Revisa el conector eDP por pines doblados y mide continuidad en los microfusibles de 3.3V LCD_VDD y 19V_BKLT junto al conector."
                    )
                )
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "led_dell_5",
            category = EncyclopediaCategory.LED_CODE,
            code = "Dell: 3 Ámbar + 1 Blanco",
            title = "Falla de batería CMOS",
            vendor = "Dell",
            meaning = "3 ámbar y 1 blanco avisan que la pila redonda que guarda la hora y BIOS está agotada.",
            failingComponent = "Pila botón CR2032 descargada.",
            solutionSteps = listOf(
                "Medir pila CR2032 y cambiarla por una nueva de 3.0V."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Medir y sustituir pila CMOS CR2032",
                    instructions = listOf(
                        "Localiza la pila botón (a veces viene envuelta en plástico negro con cablecito rojo/negro de 2 pines).",
                        "Mide con multímetro en Voltaje DC (20V): si marca menos de 2.7V, reemplázala por una nueva de 3.0V y configura fecha/hora al entrar a BIOS."
                    )
                )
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
            meaning = "Secuencia 1-3-3-1 en ThinkPad/IdeaPad avisa que no se detecta memoria RAM válida al arrancar.",
            failingComponent = "Módulo SO-DIMM mal asentado o memoria soldada en placa.",
            solutionSteps = listOf(
                "Presionar agujero de reset (Emergency Reset Hole) 10 segundos.",
                "Limpiar ranura SO-DIMM y probar módulo funcional."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Usar el botón oculto 'Emergency Reset Hole' en la base",
                    instructions = listOf(
                        "Desenchufa el cargador, voltea la laptop y busca un pequeño orificio junto a un ícono de flecha circular o chip.",
                        "Introduce un clip suavemente y mantenlo presionado 10 segundos para reiniciar el EC."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Limpiar y probar módulo SO-DIMM",
                    instructions = listOf(
                        "Abre la tapa, desconecta batería interna, limpia pines de la RAM con alcohol isopropílico y prueba con otra memoria funcional."
                    )
                )
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "led_lenovo_2",
            category = EncyclopediaCategory.LED_CODE,
            code = "Lenovo: LED Power parpadea 3 veces al conectar cargador",
            title = "Cargador validado / Falla de encendido posterior",
            vendor = "Lenovo",
            meaning = "Que parpadee 3 veces al enchufar el cargador es NORMAL (significa que reconoció el cargador). Si luego no prende al pulsar Power, el fallo está en la etapa de encendido.",
            failingComponent = "Teclado/botón de encendido dañado, falla USB-C PD o corrupción de BIOS.",
            solutionSteps = listOf(
                "Probar encender usando el botón lateral 'Novo'.",
                "Medir consumo USB-C (20V) o puente directo al pin PWRBTN."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Intentar encender con el botón lateral 'Novo' (agujero con flecha curva)",
                    instructions = listOf(
                        "En el costado de muchas Lenovo hay un mini orificio con una flecha en U invertida. Púlsalo 1 vez con un clip mientras el cargador está conectado.",
                        "Si enciende así pero no con la tecla normal, el botón de encendido del teclado está dañado."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Medir negociación USB-C PD o pines del botón",
                    instructions = listOf(
                        "Con un tester USB-C verifica que el cargador suba de 5V a 20V. Si se queda en 5V, revisa el controlador USB-C PD."
                    )
                )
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
            meaning = "El LED de batería parpadea en naranja rápido cuando la placa detecta batería dañada, sensor de temperatura alterado o pérdida de datos con la batería.",
            failingComponent = "Batería agotada/en corto, sensor NTC o circuito de carga (BQ24780S / ISL88739).",
            solutionSteps = listOf(
                "Desconectar batería interna y probar solo con cargador.",
                "Medir comunicación SDA/SCL (~3.3V) en conector de batería."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Descartar batería dañada encendiendo solo con cargador",
                    instructions = listOf(
                        "Abre la tapa inferior, desconecta con cuidado el cable de la batería de la placa madre y conecta solo el cargador original. Prueba encender.",
                        "Si así deja de fallar y trabaja estable, la batería tiene celdas muertas o BMS bloqueado y debe cambiarse."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Medir líneas de datos en conector de batería si persiste sin batería",
                    instructions = listOf(
                        "En Voltaje DC mide las líneas SDA y SCL en los pines centrales del conector de batería: deben marcar ~3.3V estables hacia las resistencias pull-up."
                    )
                )
            ),
            severity = SeverityLevel.MEDIA
        ),
        EncyclopediaItem(
            id = "led_acer_1",
            category = EncyclopediaCategory.LED_CODE,
            code = "Acer: LED Batería Ámbar parpadeante + No enciende",
            title = "Batería crítica o bloqueo de protección EC",
            vendor = "Acer",
            meaning = "En muchas laptops Acer Aspire/Nitro, si la tapa trasera queda floja o la batería falla, un interruptor de seguridad interno corta el encendido.",
            failingComponent = "Microswitch de seguridad de tapa inferior, batería bloqueada o cargador insuficiente.",
            solutionSteps = listOf(
                "Verificar que la carcasa presione el microswitch de tapa.",
                "Presionar agujero de reset de batería 15 segundos."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Verificar el famoso micro-interruptor de tapa en Acer",
                    instructions = listOf(
                        "Muchas Acer NO encienden si intentas prenderla abierta sin la tapa trasera puesta, porque llevan un diminuto botón negro junto a la RAM que debe estar oprimido.",
                        "Con la Lupa SMD ubica el switch, mantenlo presionado con cinta Kapton para probar en mesa o atornilla la tapa antes de encender."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Resetear batería desde el pinhole inferior",
                    instructions = listOf(
                        "Voltea la laptop, ubica el agujero con ícono de batería, presiona con un clip 15 segundos, espera 1 minuto, conecta cargador hasta que el LED cambie y prueba encender."
                    )
                )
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
            meaning = "El tester USB-C muestra solo 5V con muy bajo consumo y nunca sube a 20V porque un chip de carga o la línea principal PPBUS_G3H está bloqueada o en corto.",
            failingComponent = "Chip controlador USB-C (CD3215/CD3217) o condensador cerámico en corto en PPBUS_G3H.",
            solutionSteps = listOf(
                "Comparar consumo en todos los puertos USB-C con amperímetro.",
                "Medir en modo diodo PPBUS_G3H y líneas CC1/CC2.",
                "Buscar calor con alcohol isopropílico o cámara térmica."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Comparar todos los puertos USB-C con un tester",
                    instructions = listOf(
                        "Conecta el amperímetro USB-C puerto por puerto. Si todos muestran 5.0V y ~0.02A o 0.00A, o uno reinicia el tester cada segundo, sospecha de los chips CD3215/CD3217 o corto en PPBUS_G3H."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Medir Modo Diodo en PPBUS_G3H y buscar condensador en corto",
                    instructions = listOf(
                        "Sin cargador ni batería, pon el multímetro en Modo Diodo (punta roja a tierra, negra en el fusible F7000 / PPBUS_G3H). Un valor sano suele ser ~0.400V; si marca ~0.000V hay corto directo a tierra."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 3: Detectar qué componente se calienta",
                    instructions = listOf(
                        "Aplica una fina capa de alcohol isopropílico (o usa cámara térmica) alrededor de los CD3215/CD3217 y condensadores de PPBUS_G3H para ver cuál evapora el alcohol primero."
                    )
                )
            ),
            severity = SeverityLevel.ALTA
        ),
        EncyclopediaItem(
            id = "led_mac_2",
            category = EncyclopediaCategory.LED_CODE,
            code = "Mac (Intel): 3 pitidos cada 5s / SOS en LED",
            title = "Fallo de verificación de RAM o BootROM",
            vendor = "Apple Mac",
            meaning = "Los 3 tonos cortos repetidos cada 5 segundos indican que ninguna memoria RAM pasó la comprobación eléctrica al iniciar.",
            failingComponent = "Módulo SO-DIMM suelto/dañado (en iMac/MacBook antiguos) o chips de RAM soldados / alimentación VDDQ.",
            solutionSteps = listOf(
                "Reinsertar o cambiar módulos SO-DIMM.",
                "Si la RAM va soldada, medir VDDQ y buscar soldadura fría."
            ),
            guidedSteps = listOf(
                GuidedSolutionStep(
                    title = "Paso 1: Limpiar y probar módulos removibles (si el modelo lo permite)",
                    instructions = listOf(
                        "En iMac o MacBook Pro no-Retina, retira los módulos RAM, limpia contactos con alcohol isopropílico y prueba un módulo a la vez en cada ranura."
                    )
                ),
                GuidedSolutionStep(
                    title = "Paso 2: Si la RAM está soldada en placa",
                    instructions = listOf(
                        "Mide la bobina de voltaje de memoria (VDDQ ~1.2V o 1.35V). Si el voltaje existe pero persisten los 3 pitidos, un chip de memoria DRAM tiene soldadura BGA fisurada o daño interno."
                    )
                )
            ),
            severity = SeverityLevel.ALTA
        )
    )

    val allItems: List<EncyclopediaItem> =
        OfflineBsodData.items + beepItems + ledItems
}
