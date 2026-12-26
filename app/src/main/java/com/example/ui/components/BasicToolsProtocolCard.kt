package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MeasurementGuideStep
import com.example.model.MeterScaleType
import com.example.model.TechEquipmentMode
import com.example.model.TechSkillLevel
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CoralError
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.LabCodeBg
import com.example.ui.theme.LabCodeBorder
import com.example.ui.theme.SlateBg
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateCardElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Selector global de equipamiento en la cabecera de Enseñanza y Diagnóstico:
 * "🧰 Solo Multímetro + Cargador" vs "🔬 Taller Completo" (guardado en DataStore).
 */
@Composable
fun EquipmentModeSelectorBar(
    equipmentMode: TechEquipmentMode,
    onEquipmentModeChange: (TechEquipmentMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val isBasic = equipmentMode == TechEquipmentMode.MULTIMETER_AND_CHARGER
    val activeAccent by animateColorAsState(
        targetValue = if (isBasic) CyanAccent else EmeraldAccent,
        animationSpec = tween(220),
        label = "equipmentModeAccent"
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SlateCard,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, activeAccent.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Build,
                        contentDescription = null,
                        tint = activeAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "🧰 Mi Equipo de Banco",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    color = activeAccent.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, activeAccent.copy(alpha = 0.48f))
                ) {
                    Text(
                        text = if (isBasic) "SIN FUENTE DE BANCO" else "LABORATORIO COMPLETO",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = activeAccent,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(SlateBg)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1.15f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isBasic) CyanAccent else Color.Transparent)
                        .clickable { onEquipmentModeChange(TechEquipmentMode.MULTIMETER_AND_CHARGER) }
                        .padding(vertical = 10.dp, horizontal = 6.dp)
                        .testTag("equipment_mode_basic_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🧰 Solo Multímetro + Cargador",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isBasic) SlateBg else TextSecondary,
                        maxLines = 1,
                        fontSize = 11.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(0.85f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (!isBasic) EmeraldAccent else Color.Transparent)
                        .clickable { onEquipmentModeChange(TechEquipmentMode.FULL_WORKSHOP) }
                        .padding(vertical = 10.dp, horizontal = 6.dp)
                        .testTag("equipment_mode_full_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🔬 Taller Completo",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (!isBasic) SlateBg else TextSecondary,
                        maxLines = 1,
                        fontSize = 11.sp
                    )
                }
            }

            Text(
                text = if (isBasic) {
                    "Guías, multímetro y Gemini IA adaptados: solo escalas 20V⎓, 🔊, ->|- y 200 Ω + cargador original (sin pedir mA de fuente ni osciloscopio)."
                } else {
                    "Incluye fuente de laboratorio (mA/A), inyección controlada, osciloscopio y análisis avanzado completo."
                },
                style = MaterialTheme.typography.labelSmall,
                color = activeAccent
            )
        }
    }
}

/**
 * Protocolo práctico de 3 Fases para el modo "🧰 Solo Multímetro + Cargador":
 * - Fase 1: Inspección Visual y Medición en Frío (Sin energía)
 * - Fase 2: Seguimiento de Voltajes en Caliente (Con cargador original conectado)
 * - Fase 3: Detección Segura de Cortos Sin Fuente de Banco (200 Ω + Step-Down máx 1.2V/1.2A + alerta crítica CPU/RAM)
 */
@Composable
fun BasicToolsThreePhaseProtocolCard(
    skillLevel: TechSkillLevel,
    initiallyExpanded: Boolean = true,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(initiallyExpanded) }
    var selectedPhase by remember { mutableIntStateOf(0) }
    val isApprentice = skillLevel == TechSkillLevel.APPRENTICE

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SlateCard,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.52f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { expanded = !expanded }
                    .padding(vertical = 2.dp)
                    .testTag("basic_protocol_toggle_header"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "🧰 Protocolo de 3 Fases · Solo Multímetro + Cargador",
                        style = MaterialTheme.typography.titleSmall,
                        color = CyanAccent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Diagnóstico completo sin fuente de laboratorio ni osciloscopio",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Contraer protocolo" else "Expandir protocolo",
                    tint = CyanAccent
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HorizontalDivider(color = SlateBorder)

                    // Selector de las 3 fases
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PhaseTabChip(
                            label = "❄️ Fase 1\nEn Frío",
                            selected = selectedPhase == 0,
                            accentColor = CyanAccent,
                            onClick = { selectedPhase = 0 },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("basic_protocol_phase_1")
                        )
                        PhaseTabChip(
                            label = "⚡ Fase 2\nEn Caliente",
                            selected = selectedPhase == 1,
                            accentColor = EmeraldAccent,
                            onClick = { selectedPhase = 1 },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("basic_protocol_phase_2")
                        )
                        PhaseTabChip(
                            label = "🛡️ Fase 3\nCortos",
                            selected = selectedPhase == 2,
                            accentColor = AmberAccent,
                            onClick = { selectedPhase = 2 },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("basic_protocol_phase_3")
                        )
                    }

                    when (selectedPhase) {
                        0 -> PhaseOneColdMeasurementsContent(isApprentice = isApprentice)
                        1 -> PhaseTwoHotVoltageTraceContent(isApprentice = isApprentice)
                        else -> PhaseThreeSafeShortDetectionContent(isApprentice = isApprentice)
                    }
                }
            }
        }
    }
}

@Composable
private fun PhaseTabChip(
    label: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        color = if (selected) accentColor.copy(alpha = 0.2f) else SlateBg,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) accentColor else LabCodeBorder
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontFamily = FontFamily.Monospace,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) accentColor else TextSecondary,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
private fun PhaseOneColdMeasurementsContent(isApprentice: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(
            color = SlateBg,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.4f))
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "FASE 1 — INSPECCIÓN VISUAL Y MEDICIÓN EN FRÍO (SIN ENERGÍA)",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = CyanAccent
                )
                Text(
                    text = "Desconecta cargador y batería principal antes de tocar la placa.",
                    style = MaterialTheme.typography.labelSmall,
                    color = AmberAccent,
                    fontWeight = FontWeight.Bold
                )
                ProtocolStepRow(
                    badge = "1 · OJO",
                    title = "Inspección visual y olfativa",
                    detail = if (isApprentice) {
                        "Busca con buena luz capacitores café agrietados, manchas oscuras, óxido verdoso o chips con un puntito quemado."
                    } else {
                        "Revisar MLCC fracturados en riel B+, corrosión en IC Charger/EC, pistas abiertas y soldaduras frías en jack DC."
                    },
                    accent = CyanAccent
                )
                ProtocolStepRow(
                    badge = "2 · 🔊 / 200Ω",
                    title = "Impedancia a tierra en bobinas (PL) y entrada B+",
                    detail = "Punta negra ⚫ a chasis metálico (GND) y roja 🔴 en cada bobina. Si pita y marca < 5 Ω en entrada 19V o 3.3V/5V = corto franco. (En CPU/GPU es normal leer 3–25 Ω).",
                    accent = CyanAccent
                )
                ProtocolStepRow(
                    badge = "3 · ->|-",
                    title = "Modo Diodo inverso (Roja a GND, Negra al punto)",
                    detail = "Compara la caída de tensión en rieles: B+ normal ~0.400–0.550 V; 3.3V/5V ALW ~0.280–0.450 V. Lectura 0.000–0.015 V confirma corto directo a tierra.",
                    accent = EmeraldAccent
                )
            }
        }
    }
}

@Composable
private fun PhaseTwoHotVoltageTraceContent(isApprentice: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(
            color = SlateBg,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.42f))
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "FASE 2 — SEGUIMIENTO DE VOLTAJES EN CALIENTE (CARGADOR ORIGINAL)",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = EmeraldAccent
                )
                Text(
                    text = "Escala fija: Voltaje DC 20V⎓ · Punta Negra ⚫ fija en chasis metálico (GND) · Solo si Fase 1 NO detectó corto en 19V.",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyanAccent,
                    fontWeight = FontWeight.SemiBold
                )
                ProtocolStepRow(
                    badge = "1 · JACK",
                    title = "Jack de entrada (19V – 20V DC)",
                    detail = "Confirma 19.0V–20.0V estables en el pin positivo del jack. Si cae a 0V o pulsa al conectar, el cargador se protege por corto en entrada.",
                    accent = EmeraldAccent
                )
                ProtocolStepRow(
                    badge = "2 · MOSFET",
                    title = "MOSFETs de entrada (PQ1 / PQ2) y compuerta (Gate)",
                    detail = if (isApprentice) {
                        "Mide la entrada y salida de los dos interruptores de entrada. Si entran 19V pero salen 0V, revisa si el Gate tiene ~24V–25V para abrir el paso."
                    } else {
                        "Verificar 19V en Drain/Source de PQ1/PQ2 y ACDRV ~24–25V (N-channel) o ~6–9V (P-channel) en Pin 4 Gate."
                    },
                    accent = EmeraldAccent
                )
                ProtocolStepRow(
                    badge = "3 · PR",
                    title = "Resistencia sensor de corriente (PR / R010)",
                    detail = "Debes leer ~19V en ambos lados de la resistencia ancha R010/R020. Eso confirma que el riel principal B+ está alimentado.",
                    accent = CyanAccent
                )
                ProtocolStepRow(
                    badge = "4 · ALW",
                    title = "Fuentes 3.3V y 5V Always (bobinas PL3 / PL5)",
                    detail = "Busca 3.3V y 5.0V en las dos bobinas principales standby (o sus salidas LDO VREG3/VREG5 si el equipo genera 3/5V solo al encender).",
                    accent = CyanAccent
                )
                ProtocolStepRow(
                    badge = "5 · BIOS/BTN",
                    title = "BIOS Pin 8 y Botón de Encendido (PWR_BTN)",
                    detail = "Pin 8 del chip BIOS debe tener 3.3V (o 1.8V según modelo). El botón de encendido debe marcar 3.3V en reposo y bajar a 0V al presionarlo.",
                    accent = AmberAccent
                )
            }
        }
    }
}

@Composable
private fun PhaseThreeSafeShortDetectionContent(isApprentice: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Alerta crítica roja obligatoria
        Surface(
            color = CoralError.copy(alpha = 0.14f),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.5.dp, CoralError)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Default.WarningAmber,
                    contentDescription = "Alerta de seguridad crítica",
                    tint = CoralError,
                    modifier = Modifier.size(20.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "🚨 PROHIBIDO INYECTAR 19V O 5V EN CPU O RAM",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = CoralError
                    )
                    Text(
                        text = "NUNCA apliques 19V ni 5V directo en rieles de CPU, GPU, PCH o RAM (trabajan entre 0.8V y 1.5V). Hacerlo destruye el procesador de forma irreversible.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp
                    )
                }
            }
        }

        Surface(
            color = SlateBg,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.48f))
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = AmberAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "FASE 3 — DETECCIÓN SEGURA DE CORTOS SIN FUENTE DE BANCO",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AmberAccent
                    )
                }

                ProtocolStepRow(
                    badge = "MÉTODO A",
                    title = "Comparación en escala baja de Ohmios (200 Ω)",
                    detail = if (isApprentice) {
                        "Junta las puntas del multímetro para anotar su propia resistencia (ej. 0.3 Ω). Luego mide varios capacitores de la línea en corto: el capacitor más cercano al culpable marcará el valor en Ohmios MÁS BAJO (ej. 0.4 Ω frente a 0.9 Ω en los más lejanos)."
                    } else {
                        "Medir delta de resistencia en escala 200 Ω restando tara de puntas. Desoldar/levantar la bobina (PL) o resistencia shunt (PR) para saber de qué lado está el corto (lado regulador vs lado carga)."
                    },
                    accent = CyanAccent
                )

                ProtocolStepRow(
                    badge = "MÉTODO B",
                    title = "Módulo económico Step-Down regulado (Máx. 1.2V / 1.2A)",
                    detail = "Si necesitas ubicar qué pieza calienta (con alcohol isopropílico o resina) y no tienes fuente de banco, usa un módulo Step-Down económico (tipo XL4015 con límite de corriente) AJUSTADO CON TU MULTÍMETRO ANTES DE CONECTAR a máximo 1.2V y 1.2A. A 1.2V proteges cualquier línea (incluso RAM/VCore) mientras el capacitor en corto se entibia suavemente.",
                    accent = AmberAccent
                )
            }
        }
    }
}

@Composable
private fun ProtocolStepRow(
    badge: String,
    title: String,
    detail: String,
    accent: Color
) {
    Surface(
        color = SlateCardElevated,
        shape = RoundedCornerShape(9.dp),
        border = BorderStroke(1.dp, LabCodeBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(9.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Surface(
                    color = accent.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(5.dp),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = badge,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                fontSize = 11.5.sp,
                lineHeight = 16.sp
            )
        }
    }
}

/**
 * Adapta automáticamente cualquier paso de medición cuando está activo el modo
 * "🧰 Solo Multímetro + Cargador", reemplazando referencias a fuente de laboratorio u osciloscopio
 * por el equivalente seguro en multímetro estándar (20V⎓, 🔊, ->|-, 200 Ω) + cargador original.
 */
fun adaptMeasurementStepForEquipmentMode(
    step: MeasurementGuideStep,
    equipmentMode: TechEquipmentMode
): MeasurementGuideStep {
    if (equipmentMode == TechEquipmentMode.FULL_WORKSHOP) return step

    val combined = "${step.title} ${step.toolAndSetting} ${step.normalReading} ${step.faultReading} ${step.expertTip}".lowercase()
    val usesLabSupply = combined.contains("fuente de laboratorio") ||
        combined.contains("fuente de banco") ||
        combined.contains("inyecc") ||
        combined.contains("consumo") ||
        combined.contains("amper") ||
        combined.contains(" ma")
    val usesOscilloscope = combined.contains("osciloscopio") ||
        combined.contains("forma de onda") ||
        combined.contains("pulso pwm") ||
        combined.contains("cristal") && combined.contains("mhz")

    return when {
        usesOscilloscope -> step.copy(
            title = "${step.title} (Verificación con Multímetro)",
            toolAndSetting = "Multímetro en ${MeterScaleType.V_DC_20V.standardLabel} · Sin osciloscopio",
            normalReading = "Voltaje DC estable presente en la línea/pin esperado (sin caídas a 0V).",
            faultReading = "0.00V o lectura inestable; revisa alimentación del IC y resistencia en frío (200 Ω).",
            safetyWarning = "🧰 Modo Básico: Sin osciloscopio, verifica presencia y estabilidad de voltaje DC con cargador original antes de sospechar señal de reloj.",
            expertTip = "Sin osciloscopio: valida VCC del IC en 20V⎓ y caída de tensión en modo Diodo (->|-) para descartar pin dañado a tierra.",
            meterScale = MeterScaleType.V_DC_20V
        )
        usesLabSupply -> step.copy(
            title = "${step.title} (En Frío · Sin Fuente de Banco)",
            toolAndSetting = "Multímetro en ${MeterScaleType.OHMS.standardLabel} / ${MeterScaleType.DIODE.standardLabel}",
            blackProbePlacement = "Chasis metálico USB/HDMI (GND) · Placa totalmente desconectada",
            redProbePlacement = step.redProbePlacement.ifBlank { "Bobina (PL) o terminal positivo de la línea bajo prueba" },
            normalReading = "Sin pitido de corto (> 30 Ω en 200 Ω; en Diodo > 0.250V en rieles auxiliares).",
            faultReading = "Pitido continuo / < 5 Ω en escala 200 Ω (usa comparación de Ohmios bajos o Step-Down máx 1.2V/1.2A).",
            safetyWarning = "⚡ SIN CARGADOR NI BATERÍA: Mide primero en frío (200 Ω / ->|-). Si necesitas localizar calor, NUNCA inyectes 19V/5V en CPU o RAM (Step-Down máx 1.2V / 1.2A).",
            expertTip = "Protocolo básico: compara la lectura en 200 Ω entre capacitores del riel para acercarte al punto de menor resistencia sin fuente de laboratorio.",
            meterScale = MeterScaleType.OHMS,
            normalLcdValue = "OL / >50Ω",
            faultLcdValue = "00.4 Ω",
            isFaultBeep = true
        )
        else -> step.copy(
            toolAndSetting = "Multímetro Estándar · ${step.meterScale.standardLabel}"
        )
    }
}
