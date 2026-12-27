package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
                    "Guías, multímetro y Gemini IA adaptados: solo escalas 20V⎓, 🔊, ->|- y 200 Ω + cargador original."
                } else {
                    "Incluye fuente de laboratorio (mA/A), inyección controlada, osciloscopio y análisis avanzado."
                },
                style = MaterialTheme.typography.labelSmall,
                color = activeAccent
            )
        }
    }
}

private data class PhaseResultActionSpec(
    val normalLcd: String,
    val faultLcd: String,
    val normalActionLine1: String,
    val normalActionLine2: String,
    val faultActionLine1: String,
    val faultActionLine2: String
)

/**
 * Guía Gráfica Interactiva en Canvas para "🧰 Protocolo de 3 Fases · Solo Multímetro + Cargador":
 * 1. Mapa Visual Interactivo horizontal conectado (Fase 1 ➔ Fase 2 ➔ Fase 3)
 * 2. Ilustración Canvas en vivo por fase con Multímetro Vectorial integrado
 * 3. Tarjeta "Qué ves en tu multímetro" con botones ✅ Lectura Normal vs ❌ Lectura con Falla y acción en 2 líneas
 */
@Composable
fun BasicToolsThreePhaseProtocolCard(
    skillLevel: TechSkillLevel,
    initiallyExpanded: Boolean = true,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(initiallyExpanded) }
    var selectedPhase by remember { mutableIntStateOf(0) } // 0=Fase 1, 1=Fase 2, 2=Fase 3
    var phase1UseDiode by remember { mutableStateOf(true) }
    var phase2StageIndex by remember { mutableIntStateOf(0) } // 0=Jack 19V, 1=MOSFET, 2=3.3/5V, 3=BIOS Pin 8
    var isFaultSelected by remember(selectedPhase, phase1UseDiode, phase2StageIndex) { mutableStateOf(false) }

    val isApprentice = skillLevel == TechSkillLevel.APPRENTICE

    val resultSpec = remember(selectedPhase, phase1UseDiode, phase2StageIndex, isApprentice) {
        when (selectedPhase) {
            0 -> if (phase1UseDiode) {
                PhaseResultActionSpec(
                    normalLcd = "0.415 V",
                    faultLcd = "0.002 V",
                    normalActionLine1 = "Sin corto en bobinas ni capacitores principales.",
                    normalActionLine2 = "Avanza a Fase 2 y conecta el cargador original.",
                    faultActionLine1 = "Corto directo a tierra detectado (NO conectes cargador).",
                    faultActionLine2 = "Pasa a Fase 3 para ubicar el capacitor culpable en 200 Ω."
                )
            } else {
                PhaseResultActionSpec(
                    normalLcd = "OL (No pita)",
                    faultLcd = "00.4Ω 🔊",
                    normalActionLine1 = "Línea libre de corto franco a tierra.",
                    normalActionLine2 = "Avanza a Fase 2 para seguir voltajes con el cargador.",
                    faultActionLine1 = "Pitido fijo a tierra en riel de entrada o 3.3V/5V.",
                    faultActionLine2 = "NO energices la placa: salta directo a Fase 3 (Cortos)."
                )
            }
            1 -> when (phase2StageIndex) {
                0 -> PhaseResultActionSpec(
                    normalLcd = "19.04 V",
                    faultLcd = "0.00 V",
                    normalActionLine1 = "El cargador entrega voltaje limpio al jack DC.",
                    normalActionLine2 = "Toca MOSFETs en el mapa para medir el siguiente salto.",
                    faultActionLine1 = "Sin 19V en el jack o el cargador se apaga por protección.",
                    faultActionLine2 = "Prueba otro cargador o vuelve a Fase 1 a medir corto en entrada."
                )
                1 -> PhaseResultActionSpec(
                    normalLcd = "19.02 V",
                    faultLcd = "0.00 V",
                    normalActionLine1 = "MOSFETs de entrada abiertos y alimentando la línea B+.",
                    normalActionLine2 = "Toca 3.3/5V ALW en el mapa para validar fuentes standby.",
                    faultActionLine1 = if (isApprentice) "Los 19V entran al primer MOSFET pero no cruzan." else "PQ1/PQ2 bloqueados: revisa Gate (ACDRV ~24V) e IC Charger.",
                    faultActionLine2 = "Desconecta cargador y mide MOSFETs en Diodo (->|-) o corto en B+."
                )
                2 -> PhaseResultActionSpec(
                    normalLcd = "3.32 V",
                    faultLcd = "0.00 V",
                    normalActionLine1 = "Fuentes 3.3V y 5V Always activas y listas para arranque.",
                    normalActionLine2 = "Toca BIOS Pin 8 en el mapa para verificar el arranque.",
                    faultActionLine1 = "Falta 3.3V o 5V en bobinas principales de standby.",
                    faultActionLine2 = "Revisa en frío (Fase 1) si PL3/PL5 tienen corto a tierra."
                )
                else -> PhaseResultActionSpec(
                    normalLcd = "3.30 V",
                    faultLcd = "0.00 V",
                    normalActionLine1 = "Chip BIOS alimentado: verifica botón de encendido (3.3V ➔ 0V).",
                    normalActionLine2 = "Si no da video al encender, sospecha BIOS corrupta o RAM.",
                    faultActionLine1 = "Pin 8 del BIOS sin voltaje: la placa no puede leer el arranque.",
                    faultActionLine2 = "Comprueba resistencia/pista desde 3.3V ALW hacia Pin 8 BIOS."
                )
            }
            else -> PhaseResultActionSpec(
                normalLcd = "> 50 Ω",
                faultLcd = "00.3 Ω",
                normalActionLine1 = "Impedancia recuperada tras retirar el componente dañado.",
                normalActionLine2 = "Reemplaza la pieza y verifica voltajes en Fase 2 (20V⎓).",
                faultActionLine1 = "Mide 3 capacitores en 200 Ω: el valor más bajo señala la zona.",
                faultActionLine2 = "Step-Down máx 1.2V/1.2A solo en puntos verdes (NUNCA 19V/5V en CPU/RAM)."
            )
        }
    }

    val activeLcd = if (isFaultSelected) resultSpec.faultLcd else resultSpec.normalLcd

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SlateCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Cabecera compacta desplegable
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
                        text = "🧰 Protocolo Visual · Solo Multímetro + Cargador",
                        style = MaterialTheme.typography.titleSmall,
                        color = CyanAccent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Mapa interactivo de 3 fases en Canvas + multímetro en vivo",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Contraer protocolo visual" else "Expandir protocolo visual",
                    tint = CyanAccent
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HorizontalDivider(color = SlateBorder)

                    // 1. MAPA VISUAL INTERACTIVO DE LAS 3 FASES (Selector Gráfico Horizontal Conectado)
                    ConnectedThreePhaseVisualMap(
                        selectedPhase = selectedPhase,
                        onSelectPhase = { selectedPhase = it }
                    )

                    // Controles rápidos táctiles específicos de la fase activa
                    when (selectedPhase) {
                        0 -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FilterChip(
                                    selected = phase1UseDiode,
                                    onClick = { phase1UseDiode = true },
                                    label = { Text("Perilla: Diodo ->|-", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CyanAccent,
                                        selectedLabelColor = SlateBg,
                                        containerColor = SlateBg,
                                        labelColor = TextSecondary
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("phase1_scale_diode_chip")
                                )
                                FilterChip(
                                    selected = !phase1UseDiode,
                                    onClick = { phase1UseDiode = false },
                                    label = { Text("Perilla: Pitido 🔊", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AmberAccent,
                                        selectedLabelColor = SlateBg,
                                        containerColor = SlateBg,
                                        labelColor = TextSecondary
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("phase1_scale_continuity_chip")
                                )
                            }

                            PhaseOneColdBoardCanvas(
                                useDiodeScale = phase1UseDiode,
                                isFaultReading = isFaultSelected,
                                lcdValue = activeLcd
                            )
                        }

                        1 -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    0 to "1) Jack 19V",
                                    1 to "2) MOSFETs",
                                    2 to "3) 3.3V/5V",
                                    3 to "4) BIOS Pin 8"
                                ).forEach { (idx, lbl) ->
                                    FilterChip(
                                        selected = phase2StageIndex == idx,
                                        onClick = { phase2StageIndex = idx },
                                        label = { Text(lbl, fontSize = 10.5.sp, fontWeight = FontWeight.Bold) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = EmeraldAccent,
                                            selectedLabelColor = SlateBg,
                                            containerColor = SlateBg,
                                            labelColor = TextSecondary
                                        ),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("phase2_stage_chip_$idx")
                                    )
                                }
                            }

                            PhaseTwoHotVoltageFlowCanvas(
                                selectedStageIndex = phase2StageIndex,
                                onSelectStage = { phase2StageIndex = it },
                                isFaultReading = isFaultSelected,
                                lcdValue = activeLcd
                            )
                        }

                        else -> {
                            PhaseThreeShortIsolationCanvas(
                                isFaultReading = isFaultSelected,
                                lcdValue = activeLcd
                            )
                        }
                    }

                    // 2. TARJETA DE RESULTADO VISUAL "Qué ves en tu multímetro"
                    MultimeterResultVisualCard(
                        spec = resultSpec,
                        isFaultSelected = isFaultSelected,
                        onSelectResult = { isFaultSelected = it },
                        quickNextLabel = when {
                            selectedPhase == 0 && !isFaultSelected -> "Ir a Fase 2 ⚡"
                            selectedPhase == 0 && isFaultSelected -> "Ir a Fase 3 🛡️"
                            selectedPhase == 1 && !isFaultSelected && phase2StageIndex < 3 -> "Siguiente salto ➔"
                            selectedPhase == 1 && isFaultSelected -> "Revisar en Fase 1 / 3"
                            selectedPhase == 2 && !isFaultSelected -> "Probar en Fase 2 ⚡"
                            else -> null
                        },
                        onQuickNext = {
                            when {
                                selectedPhase == 0 && !isFaultSelected -> selectedPhase = 1
                                selectedPhase == 0 && isFaultSelected -> selectedPhase = 2
                                selectedPhase == 1 && !isFaultSelected && phase2StageIndex < 3 -> phase2StageIndex += 1
                                selectedPhase == 1 && isFaultSelected -> selectedPhase = 0
                                selectedPhase == 2 && !isFaultSelected -> selectedPhase = 1
                            }
                        }
                    )
                }
            }
        }
    }
}

/**
 * Mapa Gráfico Horizontal de las 3 Fases conectadas por trazos luminosos.
 */
@Composable
private fun ConnectedThreePhaseVisualMap(
    selectedPhase: Int,
    onSelectPhase: (Int) -> Unit
) {
    val phases = listOf(
        Triple(0, "❄️ Fase 1", "En Frío"),
        Triple(1, "⚡ Fase 2", "En Caliente"),
        Triple(2, "🛡️ Fase 3", "Cortos")
    )
    val accents = listOf(CyanAccent, EmeraldAccent, AmberAccent)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SlateBg)
            .padding(horizontal = 8.dp, vertical = 10.dp)
    ) {
        // Connecting horizontal circuit tracks behind the 3 phase nodes
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .align(Alignment.TopCenter)
                .padding(top = 13.dp)
        ) {
            val y = size.height / 2f
            val x1 = size.width * 0.17f
            val x2 = size.width * 0.50f
            val x3 = size.width * 0.83f

            drawLine(
                color = if (selectedPhase >= 1) CyanAccent else SlateBorder,
                start = Offset(x1, y),
                end = Offset(x2, y),
                strokeWidth = 5f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = if (selectedPhase >= 2) EmeraldAccent else SlateBorder,
                start = Offset(x2, y),
                end = Offset(x3, y),
                strokeWidth = 5f,
                cap = StrokeCap.Round
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            phases.forEachIndexed { idx, (phaseId, title, subtitle) ->
                val isSelected = selectedPhase == phaseId
                val accent = accents[idx]
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectPhase(phaseId) }
                        .padding(horizontal = 2.dp, vertical = 2.dp)
                        .testTag("basic_protocol_phase_${idx + 1}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (isSelected) accent else SlateCardElevated,
                        border = BorderStroke(if (isSelected) 2.dp else 1.2.dp, accent),
                        modifier = Modifier.size(30.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${idx + 1}",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                color = if (isSelected) SlateBg else accent
                            )
                        }
                    }
                    Text(
                        text = title,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isSelected) accent else TextPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                    Text(
                        text = subtitle,
                        fontSize = 9.5.sp,
                        color = if (isSelected) TextPrimary else TextSecondary,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Tarjeta Visual "Qué ves en tu multímetro":
 * Dos botones gráficos (✅ Lectura Normal vs ❌ Lectura con Falla) que actualizan la LCD
 * del multímetro dibujado y muestran en exactamente 2 líneas qué hacer a continuación.
 */
@Composable
private fun MultimeterResultVisualCard(
    spec: PhaseResultActionSpec,
    isFaultSelected: Boolean,
    onSelectResult: (Boolean) -> Unit,
    quickNextLabel: String?,
    onQuickNext: () -> Unit
) {
    val activeAccent by animateColorAsState(
        targetValue = if (isFaultSelected) CoralError else EmeraldAccent,
        animationSpec = tween(200),
        label = "resultCardAccent"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SlateBg,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.2.dp, activeAccent.copy(alpha = 0.55f))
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
                Text(
                    text = "📟 ¿Qué ves en tu multímetro?",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    color = activeAccent.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, activeAccent.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = if (isFaultSelected) "LCD: ${spec.faultLcd}" else "LCD: ${spec.normalLcd}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = activeAccent,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            // Two graphical toggle buttons: ✅ Lectura Normal vs ❌ Lectura con Falla
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val normalActive = !isFaultSelected
                val faultActive = isFaultSelected

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectResult(false) }
                        .testTag("protocol_result_normal_btn"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (normalActive) EmeraldAccent.copy(alpha = 0.22f) else SlateCardElevated,
                    border = BorderStroke(if (normalActive) 1.8.dp else 1.dp, if (normalActive) EmeraldAccent else SlateBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (normalActive) EmeraldAccent else TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "✅ Lectura Normal",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (normalActive) EmeraldAccent else TextSecondary,
                            maxLines = 1
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectResult(true) }
                        .testTag("protocol_result_fault_btn"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (faultActive) CoralError.copy(alpha = 0.22f) else SlateCardElevated,
                    border = BorderStroke(if (faultActive) 1.8.dp else 1.dp, if (faultActive) CoralError else SlateBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = if (faultActive) CoralError else TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "❌ Lectura con Falla",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (faultActive) CoralError else TextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }

            // 2-line concise visual action card ("Qué hacer a continuación")
            Surface(
                color = LabCodeBg,
                shape = RoundedCornerShape(9.dp),
                border = BorderStroke(1.dp, activeAccent.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = if (isFaultSelected) "• ${spec.faultActionLine1}" else "• ${spec.normalActionLine1}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp
                        )
                        Text(
                            text = if (isFaultSelected) "➔ ${spec.faultActionLine2}" else "➔ ${spec.normalActionLine2}",
                            style = MaterialTheme.typography.bodySmall,
                            color = activeAccent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp
                        )
                    }
                    if (quickNextLabel != null) {
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onQuickNext)
                                .testTag("protocol_quick_next_btn"),
                            color = activeAccent.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, activeAccent)
                        ) {
                            Text(
                                text = quickNextLabel,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = activeAccent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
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
