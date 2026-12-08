package com.example.data

import com.example.model.IcComponentEntry

object OfflineIcCatalog {

    val categories = listOf(
        "Todos",
        "IC de Carga",
        "MOSFET Canal P",
        "MOSFET Canal N",
        "Regulador ALW",
        "PWM VCore / DrMOS",
        "USB-C / BIOS / EC"
    )

    val entries: List<IcComponentEntry> = listOf(
        IcComponentEntry(
            id = "bq24780s",
            partNumber = "BQ24780S",
            category = "IC de Carga",
            packageType = "WQFN-28",
            apprenticeSummary = "Controlador inteligente del cargador y batería. Decide si dejar pasar los 19V hacia la placa y controla la carga de la batería.",
            expertSummary = "SMBus Hybrid Power Boost Battery Charger (TI). Gestiona ACDET, ACDRV/CMSRC para gate drive de PQ1/PQ2, LDO REGN 6V y comunicación SMBus hacia EC.",
            criticalPins = listOf(
                "Pin 28 (VCC)" to "19.0V entrada directa tras diodo doble",
                "Pin 6 (ACDET)" to "2.40V – 2.80V (divisor resistivo de 19V; si < 2.4V bloquea todo)",
                "Pin 24 (REGN)" to "6.0V LDO interno (si 0V o en corto -> IC dañado)",
                "Pin 4 (ACDRV)" to "~24.5V–25V (charge pump para abrir MOSFETs N de entrada)",
                "Pin 5 (ACOK)" to "3.3V activo hacia el EC indicando cargador válido"
            ),
            compatibleReplacements = listOf("BQ24780", "BQ24773 (verificar SMBus/pinout)", "No compatible pin-a-pin con BQ24735"),
            replacementNotes = "Antes de cambiar BQ24780S por falta de ACDRV, verifica las resistencias del divisor de Pin 6 ACDET y que no haya corto en CLR."
        ),
        IcComponentEntry(
            id = "bq24735",
            partNumber = "BQ24735",
            category = "IC de Carga",
            packageType = "VQFN-20",
            apprenticeSummary = "Chip encargado de habilitar el paso de 19V de entrada y cargar baterías de 1 a 4 celdas en muchas laptops Dell, Lenovo y Asus.",
            expertSummary = "1-4 Cell SMBus Battery Charger (TI). Controla puerta de MOSFETs N-Ch de entrada via ACDRV (~25V) y genera ACOK hacia el Super I/O.",
            criticalPins = listOf(
                "Pin 20 (VCC)" to "19.0V VIN",
                "Pin 6 (ACDET)" to "2.4V – 3.1V",
                "Pin 16 (REGN)" to "6.0V LDO interno",
                "Pin 4 (ACDRV)" to "~24V–25V",
                "Pin 5 (ACOK)" to "3.3V cuando el adaptador es válido"
            ),
            compatibleReplacements = listOf("BQ24725A", "BQ24725", "ISL88732 (NO compatible directo, cambia pinout)"),
            replacementNotes = "BQ24725A y BQ24735 comparten arquitectura similar de 20 pines; confirma resistencias de compensación ILIM/IOUT en placa."
        ),
        IcComponentEntry(
            id = "bq25703a",
            partNumber = "BQ25703A",
            category = "IC de Carga",
            packageType = "WQFN-32",
            apprenticeSummary = "Controlador moderno de carga rápida por USB-C Power Delivery (5V a 20V) capaz de subir o bajar voltaje (Buck-Boost).",
            expertSummary = "I2C Narrow VDC Buck-Boost Charger (TI) muy común en laptops USB-C y MacBook/ultrabooks. Regula VBUS desde 3.5V–24V.",
            criticalPins = listOf(
                "VBUS" to "5.0V inicial -> 20.0V tras negociación PD",
                "REGN" to "6.0V LDO interno",
                "CHRG_OK" to "3.3V hacia EC indicando VBUS válido",
                "VSYS" to "Voltaje de sistema (~8.4V–13V según celdas)"
            ),
            compatibleReplacements = listOf("BQ25713 (revisar I2C address)", "BQ25700A (SMBus, NO intercambiable con I2C)"),
            replacementNotes = "No confundir BQ25703A (interfaz I2C) con BQ25700A (interfaz SMBus)."
        ),
        IcComponentEntry(
            id = "isl88739",
            partNumber = "ISL88739",
            category = "IC de Carga",
            packageType = "TQFN-32",
            apprenticeSummary = "Integrado de carga Intersil/Renesas usado en laptops USB-C modernas para negociar energía de entrada y cargar la batería.",
            expertSummary = "Buck-Boost Narrow VDC Charger (Renesas). Frecuente en Acer, Lenovo y HP USB-C; controla ACIN y salida VSYS.",
            criticalPins = listOf(
                "DCIN" to "5V–20V desde USB-C / Jack",
                "ACIN" to "> 1.5V umbral de adaptador válido",
                "VDDP / VDD" to "5.0V regulado interno"
            ),
            compatibleReplacements = listOf("ISL88739A", "ISL88739B", "ISL9237 (revisar revisión exacta)"),
            replacementNotes = "Muy común en placas con entrada USB-C donde VBUS se queda bloqueado en 5V 0.02A."
        ),
        IcComponentEntry(
            id = "ao4407a",
            partNumber = "AO4407A",
            category = "MOSFET Canal P",
            packageType = "SOIC-8 (SO-8)",
            apprenticeSummary = "Llave electrónica Canal P muy popular en la entrada de 19V de laptops. Pines 1-3 son Source, Pin 4 Gate y Pines 5-8 Drain.",
            expertSummary = "MOSFET P-Channel -30V, -12A, Rds(on) ~14 mΩ (Alpha & Omega). Se activa con Gate más bajo que Source (ej. Gate ~8V–10V cuando VIN = 19V).",
            criticalPins = listOf(
                "Pines 1–3 (Source)" to "19.0V de entrada; en diodo con ROJA a Drain y NEGRA a Source ~0.48V",
                "Pin 4 (Gate)" to "~8V–10V para conducir (19V = bloqueado); nunca 0 Ω a S/D",
                "Pines 5–8 (Drain)" to "19.0V hacia línea B+ / CLR cuando conduce"
            ),
            compatibleReplacements = listOf("SI4435BDY", "TPC8107", "AM4407P", "FDS4435BZ", "AO4409"),
            replacementNotes = "Cuidado: AO4407A es Canal P (número impar). Nunca lo reemplaces por AO4406A o AO4410 que son Canal N."
        ),
        IcComponentEntry(
            id = "ao4406a",
            partNumber = "AO4406A",
            category = "MOSFET Canal N",
            packageType = "SOIC-8 (SO-8)",
            apprenticeSummary = "MOSFET Canal N de 8 pines usado en fuentes Buck (ALW, RAM) o como MOSFET de entrada controlado por carga de bomba (~25V).",
            expertSummary = "MOSFET N-Channel 30V, 11.5A, Rds(on) ~11.5 mΩ. Conduce cuando Gate supera Source en > 4.5V (ej. Gate ~25V para entrada 19V).",
            criticalPins = listOf(
                "Pines 1–3 (Source)" to "En diodo: ROJA a Source, NEGRA a Drain -> ~0.45V–0.58V (inverso OL)",
                "Pin 4 (Gate)" to "~24V–25V en entrada 19V, o pulsos PWM en fuentes Buck",
                "Pines 5–8 (Drain)" to "19.0V en alta / nodo SW en baja"
            ),
            compatibleReplacements = listOf("SI4406DY", "AO4402", "AON6414A (cambia empaque DFN)", "FDS6680A", "AO4468"),
            replacementNotes = "Verifica que el reemplazo sea Canal N >= 30V y Rds(on) igual o menor; respeta el empaque SO-8."
        ),
        IcComponentEntry(
            id = "aon7410",
            partNumber = "AON7410",
            category = "MOSFET Canal N",
            packageType = "DFN 3x3 (QFN-8)",
            apprenticeSummary = "MOSFET compacto cuadrado sin patitas sobresalientes (DFN 3x3) presente en entrada de 19V y fuentes de 3.3V/5V/RAM.",
            expertSummary = "N-Channel 30V, 24A, Rds(on) 6.5 mΩ, DFN 3.3x3.3mm. Pin 1-3 Source, Pin 4 Gate, pad térmico grande 5-8 Drain.",
            criticalPins = listOf(
                "Pines 1–3 (Source)" to "Diodo ROJA a S, NEGRA a D -> ~0.46V",
                "Pin 4 (Gate)" to "Aislado de Drain/Source (> 0.4V en diodo a GND)",
                "Pad inferior (Drain)" to "19V VIN o salida de etapa de potencia"
            ),
            compatibleReplacements = listOf("AON7408", "EMB20N03V", "FDMC8884", "NTMFS4C029N (verificar tamaño 3x3 vs 5x6)"),
            replacementNotes = "AON74xx es 3x3mm; NO confundir con AON64xx que mide 5x6mm."
        ),
        IcComponentEntry(
            id = "aon6414a",
            partNumber = "AON6414A",
            category = "MOSFET Canal N",
            packageType = "DFN 5x6",
            apprenticeSummary = "MOSFET de potencia grande (5x6mm) muy común en fases de VCore, GPU y entrada de laptops gamer.",
            expertSummary = "N-Channel 30V, 30A, baja Rds(on) ~5.8 mΩ, DFN 5x6. Soporta corrientes elevadas de VRM y GPU.",
            criticalPins = listOf(
                "Pines 1–3 (Source)" to "Conectado a bobina SW (alta) o GND (baja)",
                "Pin 4 (Gate)" to "Pulsos PWM desde driver/controlador",
                "Pad 5–8 (Drain)" to "19V VIN (alta) o nodo fase SW (baja)"
            ),
            compatibleReplacements = listOf("AON6508", "AON6428", "FDMS7682", "SIR426DP", "QM3004D"),
            replacementNotes = "Si el MOSFET de alta de una fase VCore está en corto D-S, inyectó 19V al CPU: revisa resistencia de VCore antes de reparar."
        ),
        IcComponentEntry(
            id = "tps51225",
            partNumber = "TPS51225",
            category = "Regulador ALW",
            packageType = "QFN-20",
            apprenticeSummary = "Chip maestro que fabrica las fuentes principales de 3.3V y 5V Always-On para que el equipo tenga energía de reposo.",
            expertSummary = "Dual Synchronous Buck Controller (TI) para +3.3V_ALW y +5V_ALW con reguladores LDO VREG3/VREG5 integrados (100mA).",
            criticalPins = listOf(
                "Pin 12 (VIN)" to "19.0V B+ (alimentación principal)",
                "Pin 3 (VREG3)" to "3.30V LDO estable (nace antes que las bobinas)",
                "Pin 13 (VREG5)" to "5.00V LDO estable",
                "Pin 20 (EN1) / Pin 6 (EN2)" to "3.3V habilitación desde EC/divisor",
                "Pin 7 (PGOOD)" to "3.3V confirmando 3.3V y 5V ALW listos"
            ),
            compatibleReplacements = listOf("TPS51225C", "TPS51225B (verificar polaridad EN)", "RT8249A (revisar compatibilidad pinout según variante)"),
            replacementNotes = "Mide siempre VREG3 y VREG5 en diodo antes de encender: un EC en corto suele matar VREG3."
        ),
        IcComponentEntry(
            id = "rt8206",
            partNumber = "RT8206A / RT8206B",
            category = "Regulador ALW",
            packageType = "WQFN-32",
            apprenticeSummary = "Regulador doble clásico de 3.3V y 5V en placas Asus, Acer y Toshiba de gama media.",
            expertSummary = "Dual Synchronous Buck + LDO 5V/3.3V (Richtek). Controla MOSFETs externos de alta y baja para las bobinas primarias.",
            criticalPins = listOf(
                "Pin 6 (VIN)" to "19.0V B+",
                "Pin 7 (LDO)" to "5.0V interno",
                "Pin 4 (ONLDO)" to "Habilitación LDO (~3V–5V)",
                "Pin 14/27 (EN1/EN2)" to "3.3V activación de bobinas"
            ),
            compatibleReplacements = listOf("TPS51125 (revisar sufijo y resistencias TON/VREF)", "UP1585", "PM6686"),
            replacementNotes = "RT8206A y RT8206B difieren en habilitación interna del LDO/orden; respeta el sufijo A vs B."
        ),
        IcComponentEntry(
            id = "rt8223p",
            partNumber = "RT8223P / TPS51123",
            category = "Regulador ALW",
            packageType = "WQFN-24",
            apprenticeSummary = "Controlador muy usado para generar 3.3V y 5V en placas madre Dell, HP y Lenovo.",
            expertSummary = "Dual Step-Down Controller 3.3V/5V + VREG3/VREG5 (Richtek/TI equivalente funcional).",
            criticalPins = listOf(
                "Pin 16 (VIN)" to "19.0V",
                "Pin 8 (VREG3)" to "3.3V",
                "Pin 17 (VREG5)" to "5.0V",
                "Pin 13 (EN0)" to "Habilita LDO (> 1.2V)"
            ),
            compatibleReplacements = listOf("TPS51123", "UP6182", "RT8223M (revisar pines ENTrip)"),
            replacementNotes = "Código serigráfico típico en Richtek: 'EQ=' o '20=' seguido del lote."
        ),
        IcComponentEntry(
            id = "sy8286",
            partNumber = "SY8286 / SY8288",
            category = "Regulador ALW",
            packageType = "QFN-20 (Con MOSFET integrado)",
            apprenticeSummary = "Regulador todo-en-uno con sus MOSFETs por dentro: entrega 3.3V o 5V directo a la bobina sin necesidad de chips externos.",
            expertSummary = "High-Efficiency 6A–8A Synchronous Buck Regulator integrado (Silergy). Muy común en Lenovo/Asus modernos como SY8286B (3.3V) y SY8286C (5V).",
            criticalPins = listOf(
                "VIN" to "19.0V",
                "VCC / LDO" to "3.3V o 5.0V",
                "EN" to "3.3V",
                "LX / SW" to "Salida pulsada directo a la bobina PL"
            ),
            compatibleReplacements = listOf("SY8286B <-> TLV62130 (NO pin-compatible)", "SY8286BRAC <-> JW5068A (verificar código SMD)", "SY8288CRAC (versión mayor corriente)"),
            replacementNotes = "¡OJO!: SY8286B (3.3V) y SY8286C (5V) NO son intercambiables entre sí."
        ),
        IcComponentEntry(
            id = "isl95858",
            partNumber = "ISL95858",
            category = "PWM VCore / DrMOS",
            packageType = "TQFN-48",
            apprenticeSummary = "Cerebro controlador de la energía del procesador (VCore y gráficos integrados). Si falta su señal VR_ON o el chip falla, no hay video.",
            expertSummary = "IMVP8 1+2 / 2+1 Phase PWM Controller (Intersil). Recibe bus SVID del CPU, habilitación VR_ON y genera VCore + VCCGT.",
            criticalPins = listOf(
                "VR_ON" to "3.3V entrada desde EC/ALL_SYS_PWRGD",
                "VCC / VDD" to "5.0V alimentación de control",
                "VR_READY / PGOOD" to "3.3V salida hacia PCH tras estabilizar VCore",
                "SVID (CLK/DATA/ALERT#)" to "1.0V bus digital hacia procesador"
            ),
            compatibleReplacements = listOf("ISL95859", "ISL95857 (verificar número de fases SVID)"),
            replacementNotes = "Si VR_ON = 3.3V y VCC = 5.0V pero VCore = 0V y SVID está en 1.0V, verifica primero un DrMOS en corto antes de cambiar el PWM."
        ),
        IcComponentEntry(
            id = "sic632",
            partNumber = "SiC632 / SiC620",
            category = "PWM VCore / DrMOS",
            packageType = "PowerPAK MLP 5x5",
            apprenticeSummary = "Etapa de potencia inteligente (DrMOS) que integra dos MOSFETs y su driver en un solo chip de CPU/GPU.",
            expertSummary = "50A–60A Integrated DrMOS Power Stage (Vishay). Usado en VRM de laptops gamer y motherboards ATX.",
            criticalPins = listOf(
                "VIN" to "19.0V (laptop) o 12.0V (desktop)",
                "VDD / VCC" to "5.0V",
                "PWM" to "Señal modulada desde controlador IMVP",
                "VSWH / PHASE" to "Salida hacia bobina VCore (baja impedancia 2–15 Ω)"
            ),
            compatibleReplacements = listOf("SiC631", "SiC634", "FDMF5820DC (verificar pinout exacto de datasheet)"),
            replacementNotes = "Si un DrMOS presenta corto entre VIN (19V) y PHASE (VCore), el procesador suele quedar en corto definitivo."
        ),
        IcComponentEntry(
            id = "cd3217",
            partNumber = "CD3217B12",
            category = "USB-C / BIOS / EC",
            packageType = "BGA-54",
            apprenticeSummary = "Controlador USB-C Power Delivery muy común en MacBook y ultrabooks; negocia pasar de 5V a 20V en el cargador.",
            expertSummary = "USB Type-C PD Controller (TI). Si falla uno en una placa con múltiples puertos USB-C, todos los puertos pueden quedarse bloqueados en 5V.",
            criticalPins = listOf(
                "PP3V3_UPC_LDO" to "3.3V LDO interno (caída diodo > 0.35V)",
                "PP1V5_UPC_LDO" to "1.5V LDO interno",
                "CC1 / CC2" to "Diodo ~0.48V–0.65V simétricos (si 0.00V -> ESD/chip quemado)",
                "PP20V_USBC" to "5.0V -> 20.0V tras handshake"
            ),
            compatibleReplacements = listOf("CD3217B12 exacto (CD3215 NO es compatible; cambia empaque y firmware ROM)"),
            replacementNotes = "Debe coincidir exactamente la terminación B12 (el firmware interno difiere de B13/A00)."
        ),
        IcComponentEntry(
            id = "w25q64fw",
            partNumber = "W25Q64FW / W25Q128JW",
            category = "USB-C / BIOS / EC",
            packageType = "SOIC-8 / WSON-8",
            apprenticeSummary = "Chip de memoria Flash BIOS de 1.8V. ¡Peligro!: requiere adaptador de 1.8V al programarlo con CH341A o se quema.",
            expertSummary = "Serial NOR Flash SPI 1.8V (Winbond, sufijos FW/JW). Almacena UEFI/BIOS y región Intel ME.",
            criticalPins = listOf(
                "Pin 8 (VCC)" to "1.80V (¡NUNCA 3.3V!)",
                "Pin 4 (GND)" to "0.00V tierra",
                "Pin 1 (CS#)" to "1.8V en reposo, pulsa al arrancar",
                "Pin 6 (CLK)" to "Reloj SPI breve al pulsar encendido"
            ),
            compatibleReplacements = listOf("GD25LQ64C (1.8V)", "MX25U6435F (1.8V)", "W25Q64JW (1.8V). NUNCA usar W25Q64FV/JV (3.3V)"),
            replacementNotes = "La letra F/J + W/U en Winbond/Macronix suele indicar 1.8V; FV/JV indican 3.3V."
        ),
        IcComponentEntry(
            id = "it8586e",
            partNumber = "IT8586E / KB9022Q",
            category = "USB-C / BIOS / EC",
            packageType = "LQFP-128",
            apprenticeSummary = "Microcontrolador EC / Super I/O (128 patitas) encargado del teclado, botón Power, sensores de carga y secuencia de encendido.",
            expertSummary = "Embedded Controller (ITE / ENE) con memoria flash interna programable de 128KB. Requiere programación tras reemplazo nuevo.",
            criticalPins = listOf(
                "VCC / AVCC / VSTBY" to "3.30V ALW",
                "ACIN / AC_OK" to "3.3V adaptador conectado",
                "EC_ON / ALW_ON" to "3.3V salida habilitadora",
                "RSMRST# / PBTN_OUT#" to "3.3V hacia PCH"
            ),
            compatibleReplacements = listOf("IT8586E (mismo sufijo FXA/FXS recomendado)", "KB9022Q D <-> KB9022Q C (compatible; requiere grabar firmware EC)"),
            replacementNotes = "Tanto IT8586E como KB9022Q llevan firmware interno: si compras un chip virgen sin programar, la placa no encenderá hasta flashearlo por teclado/SPI."
        )
    )

    fun search(query: String, category: String): List<IcComponentEntry> {
        val q = query.trim().lowercase()
        return entries.filter { item ->
            val catOk = category == "Todos" || item.category == category
            val queryOk = q.isEmpty() ||
                item.partNumber.lowercase().contains(q) ||
                item.category.lowercase().contains(q) ||
                item.apprenticeSummary.lowercase().contains(q) ||
                item.expertSummary.lowercase().contains(q) ||
                item.compatibleReplacements.any { it.lowercase().contains(q) }
            catOk && queryOk
        }
    }
}
