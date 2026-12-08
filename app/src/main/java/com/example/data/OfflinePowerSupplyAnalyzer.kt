package com.example.data

import com.example.model.TechSkillLevel

data class PowerConsumptionDiagnosis(
    val id: String,
    val title: String,
    val haltedStage: String,
    val severityLabel: String,
    val stageIndex: Int, // 0=VIN, 1=MOSFETs Entrada, 2=ALW, 3=EC/KBC, 4=RAM(S3), 5=VCore(S0), 6=POST/Video
    val apprenticeExplanation: String,
    val expertExplanation: String,
    val nextChecks: List<String>,
    val criticalMeasurements: List<String>
)

data class PowerConsumptionPreset(
    val label: String,
    val standbyAmps: String,
    val powerPressAmps: String,
    val behaviorNote: String
)

object OfflinePowerSupplyAnalyzer {

    val presets = listOf(
        PowerConsumptionPreset("0.000A total", "0.000", "0.000", "Sin reacción"),
        PowerConsumptionPreset("0.020A sin prender", "0.020", "0.020", "LED apagado / no reacciona"),
        PowerConsumptionPreset("0.180A fuga ALW", "0.180", "0.180", "Calienta en reposo"),
        PowerConsumptionPreset("0.350A fijo", "0.015", "0.350", "Clavado sin video"),
        PowerConsumptionPreset("Sube y cae (loop)", "0.015", "0.240", "Sube y cae a 0.015A"),
        PowerConsumptionPreset("Corto total (CC)", "2.500", "2.500", "Voltaje cae a ~1.2V")
    )

    fun parseToAmps(raw: String, isMilliamps: Boolean): Double? {
        val cleaned = raw.trim()
            .replace(",", ".")
            .lowercase()
            .replace("ma", "")
            .replace("a", "")
            .trim()
        val value = cleaned.toDoubleOrNull() ?: return null
        return if (isMilliamps) value / 1000.0 else value
    }

    fun analyze(
        standbyAmps: Double?,
        powerPressAmps: Double?,
        isTotalShortCC: Boolean,
        isBounceLoop: Boolean,
        appliedVolts: Double = 19.0
    ): PowerConsumptionDiagnosis {
        val sb = standbyAmps ?: 0.0
        val pp = powerPressAmps ?: sb

        if (isTotalShortCC || sb >= 1.2 || pp >= 4.0) {
            return PowerConsumptionDiagnosis(
                id = "short_cc",
                title = "Corto Franco en Riel Principal (${appliedVolts}V VIN / B+)",
                haltedStage = "Etapa 1–2: Entrada 19V VIN / B+",
                severityLabel = "CORTO TOTAL",
                stageIndex = 1,
                apprenticeExplanation = "Tu fuente de laboratorio entró en protección (CC) porque la corriente encontró un camino directo al negativo antes de empezar a encender. Es como una tubería abierta: la presión (voltaje) se desploma y todo el amperaje se fuga por una pieza dañada, casi siempre un capacitor cerámico o MOSFET.",
                expertExplanation = "Corto franco en B+ / VIN (resistencia < 2 Ω a GND; caída en diodo ~0.000V–0.010V). Antes de inyectar corriente confirma que el corto NO esté atravesando un MOSFET high-side de VCore hacia el CPU.",
                nextChecks = listOf(
                    "Desconecta la fuente y mide en Modo Diodo o Continuidad la resistencia CLR (PR101/PR301) respecto a GND.",
                    "Mide en diodo las bobinas de VCore y RAM para descartar cruce entre B+ (19V) y CPU.",
                    "Si B+ está en corto franco aislado de VCore, limita la fuente a 1.0V–2.0V / 2.0A e inspecciona con alcohol isopropílico o cámara térmica qué capacitor SMD o MOSFET calienta."
                ),
                criticalMeasurements = listOf(
                    "B+ / CLR en diodo: ~0.000V (esperado > 0.350V)",
                    "Alta/Baja PQ1-PQ2 y capacitores PC de entrada"
                )
            )
        }

        if (sb <= 0.003 && pp <= 0.003) {
            return PowerConsumptionDiagnosis(
                id = "zero_draw",
                title = "Consumo Nulo (0.000A): Corte en Entrada o Sin ALW",
                haltedStage = "Etapa 1–3: Jack / MOSFETs Entrada / ALW",
                severityLabel = "BLOQUEO EN ENTRADA",
                stageIndex = 1,
                apprenticeExplanation = "No está entrando absolutamente nada de corriente a la placa (0.000A). Significa que la energía se quedó atascada en la puerta de entrada: puede ser el conector roto, un fusible quemado, o las llaves de entrada (MOSFETs) bloqueadas protegiendo el circuito.",
                expertExplanation = "Consumo 0.000A indica línea VIN interrumpida antes del Buck primario o charger bloqueando ACDRV por ausencia de ACDET/REGN, o apertura de 3.3V/5V ALW sin fuga.",
                nextChecks = listOf(
                    "Con ${appliedVolts}V conectados, mide voltaje DC en el DC Jack, tras el primer MOSFET (PQ1) y en la resistencia shunt CLR.",
                    "Si hay 19V antes de PQ2 pero 0V en CLR, revisa los pines ACDET (2.4V–2.8V), VCC y REGN (6.0V) del IC de carga.",
                    "Si sí hay 19V en CLR, verifica si el regulador primario 3.3V/5V ALW tiene alimentación VIN y genera sus LDOs internos (VREG3 / VREG5)."
                ),
                criticalMeasurements = listOf(
                    "DC Jack y Drain PQ1: ${appliedVolts}V DC",
                    "Resistencia CLR: debe haber ${appliedVolts}V; si 0V -> charger/MOSFET",
                    "ACDET: 2.4V–2.8V | REGN: 6.0V | VREG3/5: 3.3V / 5.0V"
                )
            )
        }

        if (sb >= 0.070 && kotlin.math.abs(pp - sb) < 0.04) {
            return PowerConsumptionDiagnosis(
                id = "standby_leak",
                title = "Fuga o Semicorto en Standby (${String.format("%.3f", sb)}A en reposo)",
                haltedStage = "Etapa 3: Riel Always-On (3.3V/5V ALW o LDO)",
                severityLabel = "FUGA EN STANDBY",
                stageIndex = 2,
                apprenticeExplanation = "Aunque todavía no presionas el botón de encendido, la placa ya está gastando demasiada corriente. En reposo sano debería consumir entre 0.005A y 0.025A. Algo conectado a las fuentes iniciales (3.3V/5V o el chip EC) se está calentando.",
                expertExplanation = "Sobreconsumo en S5 (> 70 mA) sin disparar PWRBTN#. Falla típica por fuga parcial en +3.3V_ALW, +5V_ALW, LDO interno del Buck primario, EC/KBC dañado, controlador USB o codec/LAN alimentado en S5.",
                nextChecks = listOf(
                    "Toca con precaución (o usa cámara térmica/alcohol) el chip EC/KBC, el IC de 3.3V/5V ALW, puerto USB y chip de red/audio para detectar el integrado tibio.",
                    "Sin energía, mide caída de tensión en Modo Diodo en las bobinas de 3.3V ALW y 5V ALW (normal > 0.200V).",
                    "Verifica con cargador si las líneas LDO de 3.3V/5V caen por debajo de su valor nominal (ej. 2.1V en vez de 3.3V)."
                ),
                criticalMeasurements = listOf(
                    "Standby sano: 0.005A – 0.025A",
                    "Bobina +3.3V_ALW en diodo: > 0.200V",
                    "VREG3 / LDO3: debe sostener 3.30V estables"
                )
            )
        }

        if (isBounceLoop || (sb <= 0.04 && pp in 0.08..0.60 && pp > sb + 0.04 && pp < 0.28)) {
            return PowerConsumptionDiagnosis(
                id = "bounce_loop",
                title = "Sube y Cae / Bucle de Protección (S3 -> S0)",
                haltedStage = "Etapa 5–6: Fuentes Secundarias (RAM / S0)",
                severityLabel = "CORTE SECUNDARIO",
                stageIndex = 4,
                apprenticeExplanation = "La placa intenta arrancar cuando presionas encendido, pero detecta un problema en las fuentes internas (como la de memoria RAM o 1.8V) y se apaga de golpe para protegerse.",
                expertExplanation = "Corte por protección OCP/UVP o ausencia de ALL_SYS_PWRGD al habilitar fuentes S3 (RAM VDDQ) o S0 (1.8V/1.05V/VCore). Una de las fuentes secundarias tiene corto aguas abajo o no devuelve su señal PGOOD.",
                nextChecks = listOf(
                    "Sin energía, mide en Modo Diodo todas las bobinas secundarias (RAM 1.2V/1.1V, 1.8V, 1.05V PCH, GPU, VCore) comparando contra valores normales.",
                    "Observa qué bobina alcanza a dar un pulso breve de voltaje antes del corte al pulsar Power.",
                    "Desmonta módulos de RAM removibles y periféricos (SSD, Wi-Fi, teclado, flex de pantalla) para descartar carga externa."
                ),
                criticalMeasurements = listOf(
                    "RAM DDR4 VDDQ (1.2V): diodo > 0.060V | DDR5 (1.1V): > 0.050V",
                    "1.8V_SYS: diodo > 0.180V | PGOOD debe subir a 3.3V"
                )
            )
        }

        if (sb in 0.004..0.045 && kotlin.math.abs(pp - sb) <= 0.015) {
            return PowerConsumptionDiagnosis(
                id = "no_trigger_s5",
                title = "Standby Sano (${String.format("%.3f", sb)}A) pero No Reacciona al Botón Power",
                haltedStage = "Etapa 4: EC / KBC / Botón Power / BIOS",
                severityLabel = "TRABADA EN S5 (EC)",
                stageIndex = 3,
                apprenticeExplanation = "La entrada y las fuentes iniciales están vivas y sanas (por eso consume ~0.015A–0.025A), pero cuando oprimes encendido el chip encargado (EC) no da la orden de despertar. Puede ser el propio botón dañado, pila CMOS agotada o chip BIOS corrupto.",
                expertExplanation = "Placas con consumo S5 normal sin transición al pulsar Power: verificar 3.3V en PWRBTN# y caída a 0V al pulsar, señal ACIN/ACOK al EC, RSMRST# (3.3V), pila CMOS RTC (>= 2.8V) y actividad SPI hacia chip BIOS.",
                nextChecks = listOf(
                    "Mide en el pin del botón de encendido si hay 3.3V y si cae exactamente a 0.0V al presionarlo (descarta flex/botón roto).",
                    "Verifica que la pila de reloj (CR2032 / RTC) tenga entre 2.8V y 3.2V (muchas HP/Dell/Lenovo no disparan S5 con CMOS muerta).",
                    "Mide en el EC si están presentes RSMRST# = 3.3V y ACIN = 3.3V, y si el EC libera PBTN_OUT# hacia el PCH."
                ),
                criticalMeasurements = listOf(
                    "Botón PWRBTN#: 3.3V en reposo -> 0.0V al presionar",
                    "Pila CMOS RTC: >= 2.8V | RSMRST#: 3.3V",
                    "BIOS Pin 8 VCC: 3.3V o 1.8V en standby"
                )
            )
        }

        if (pp in 0.25..0.58) {
            return PowerConsumptionDiagnosis(
                id = "stuck_350ma",
                title = "Consumo Clavado (${String.format("%.3f", pp)}A Fijo) Sin Video",
                haltedStage = "Etapa 6: BIOS / VCore / PLT_RST# (S0)",
                severityLabel = "ESTANCADA EN S0",
                stageIndex = 5,
                apprenticeExplanation = "El equipo ya encendió sus primeras etapas y el ventilador puede girar, pero se queda congelado en ~0.35A sin mostrar imagen ni cambiar el consumo. En taller esto apunta casi siempre a memoria BIOS dañada, problema de RAM o procesador sin su voltaje final.",
                expertExplanation = "Consumo estático entre 250 mA y 550 mA sin oscilación POST: el equipo alcanzó S3/S0 parcial pero falta VCore/VCCGT o la secuencia abortó antes de PLT_RST# / lectura SPI BIOS.",
                nextChecks = listOf(
                    "Mide voltaje DC en todas las bobinas con el equipo en ese consumo: confirma si existe RAM (1.2V/1.1V) y VCore (0.85V–1.2V).",
                    "Si falta VCore, mide la señal habilitadora VR_ON (debe estar en 3.3V) en el controlador PWM de CPU.",
                    "Si VCore y todas las fuentes S0 están presentes pero el consumo no oscila, respalda el .bin original y reprograma el chip BIOS (revisando si es 1.8V o 3.3V)."
                ),
                criticalMeasurements = listOf(
                    "RAM VDDQ: 1.2V (DDR4) / 1.1V (DDR5)",
                    "VR_ON: 3.3V -> VCore: 0.85V–1.20V | PLT_RST#: 3.3V",
                    "BIOS SPI Pin 1/6: actividad al encender"
                )
            )
        }

        if (pp in 0.59..2.20) {
            return PowerConsumptionDiagnosis(
                id = "active_post_check",
                title = "Consumo Dinámico Alto (${String.format("%.3f", pp)}A): Etapa POST / Video",
                haltedStage = "Etapa 6+: POST, RAM o Circuito de Video / Backlight",
                severityLabel = "S0 ACTIVO",
                stageIndex = 6,
                apprenticeExplanation = "La placa madre sí está encendiendo todas sus etapas principales y el procesador está trabajando. Si no ves imagen en pantalla, haz la prueba de video externo (HDMI) y la prueba de linterna sobre la pantalla.",
                expertExplanation = "Consumo en rango operativo normal S0 (> 600 mA). Si hay ausencia de video: aislar entre fallo de inicialización DRAM/POST (sin actividad CapsLock/USB) vs fallo exclusivo de panel/backlight eDP.",
                nextChecks = listOf(
                    "Conecta un monitor por HDMI/USB-C y observa si el teclado USB responde con la tecla Bloq Mayús (Caps Lock).",
                    "Ilumina la pantalla de lado con la linterna del celular para descartar falla de fusible Backlight (BL_PWR / BL_ON).",
                    "Prueba memoria RAM limpia por un módulo a la vez y revisa temperaturas en VRM/CPU."
                ),
                criticalMeasurements = listOf(
                    "VCore: 0.80V–1.25V | VCCGT (iGPU): 0.7V–1.0V al haber video",
                    "eDP (con equipo armado): BL_PWR 19V, LCD_VDD 3.3V, BL_ON 3.3V"
                )
            )
        }

        return PowerConsumptionDiagnosis(
            id = "custom_high",
            title = "Consumo Elevado (${String.format("%.3f", pp)}A)",
            haltedStage = "Etapa 6: Carga Alta / Posible Fuga Secundaria",
            severityLabel = "REVISAR TEMPERATURA",
            stageIndex = 5,
            apprenticeExplanation = "El consumo es alto para una placa sin sistema operativo cargado o en reposo. Revisa qué zona de la placa (procesador, GPU o reguladores) se calienta demasiado rápido.",
            expertExplanation = "Corriente superior a 2.2A en arranque sin carga pesada o GPU discreta activa: verificar equilibrio de fases DrMOS, GPU VCore y disipación térmica.",
            nextChecks = listOf(
                "Verifica si el equipo entrega imagen por HDMI o entra a BIOS normalmente.",
                "Monitorea si un DrMOS de VCore o chip de GPU dedicada calienta de forma desproporcionada.",
                "Comprueba consumo tras retirar batería, disco NVMe y periféricos."
            ),
            criticalMeasurements = listOf(
                "Fases VCore: voltajes idénticos y balance térmico uniforme",
                "GPU VCore: ~0.75V–0.95V (impedancia baja normal 1–10 Ω)"
            )
        )
    }
}
