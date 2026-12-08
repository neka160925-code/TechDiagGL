package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.TechSkillLevel
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CoralError
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.LabCodeBg
import com.example.ui.theme.LabCodeBorder
import com.example.ui.theme.SlateBg
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateCardElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

private data class PowerSequenceNode(
    val index: Int,
    val title: String,
    val shortTitle: String,
    val expectedVoltage: String,
    val keySignals: String,
    val apprenticeNote: String,
    val expertNote: String,
    val faultReason: String,
    val faultSymptom: String,
    val normX: Float,
    val normY: Float
)

private val POWER_SEQUENCE_STAGES = listOf(
    PowerSequenceNode(
        index = 0,
        title = "1. Cargador 19V",
        shortTitle = "Cargador 19V",
        expectedVoltage = "19.0V VIN",
        keySignals = "VIN / DC_IN / AD_ID",
        apprenticeNote = "Es la entrada de corriente desde el conector del cargador. Si falla el cable o el jack, no entra energía a la placa.",
        expertNote = "Entrada primaria B+ en DC Jack antes de PQ1. Verificar fusible F1, pin central ID/PS_ID y caída en diodo > 0.350V.",
        faultReason = "Conector DC Jack roto o fusible de entrada abierto.",
        faultSymptom = "0.00V en la entrada; fuente de laboratorio consume 0.000A.",
        normX = 0.17f,
        normY = 0.25f
    ),
    PowerSequenceNode(
        index = 1,
        title = "2. MOSFETs Entrada",
        shortTitle = "MOSFETs Entrada",
        expectedVoltage = "19.0V CLR",
        keySignals = "ACDET (2.6V) · ACDRV (25V)",
        apprenticeNote = "Son dos llaves electrónicas de seguridad que dejan pasar los 19V solo si no hay peligro adelante.",
        expertNote = "Dual input FETs PQ1/PQ2 + resistencia shunt CLR (0.010 Ω). Si hay corto en B+ o falta ACDET/REGN, el charger bloquea ACDRV.",
        faultReason = "MOSFET de entrada abierto o bloqueado por falta de ACDET / corto en B+.",
        faultSymptom = "19V en el primer MOSFET pero 0V en la resistencia CLR; consumo 0.000A–0.002A.",
        normX = 0.50f,
        normY = 0.25f
    ),
    PowerSequenceNode(
        index = 2,
        title = "3. 3.3V / 5V ALW",
        shortTitle = "3.3V/5V ALW",
        expectedVoltage = "+3.3V / +5.0V",
        keySignals = "LDO3/5 · EN_ALW · PGOOD",
        apprenticeNote = "Fuentes siempre encendidas en reposo: alimentan el botón de encendido y el chip controlador principal.",
        expertNote = "Buck primario Always-On (S5). Mide LDO VREG3/VREG5 antes que las bobinas PL301/PL302. Caída normal > 0.200V.",
        faultReason = "Corto en bobina 3.3V ALW o IC regulador Buck primario dañado.",
        faultSymptom = "Sin voltaje en botón Power; consumo en standby 0.000A o > 0.150A con chip caliente.",
        normX = 0.83f,
        normY = 0.25f
    ),
    PowerSequenceNode(
        index = 3,
        title = "4. EC / KBC",
        shortTitle = "EC / KBC",
        expectedVoltage = "3.3V Lógica",
        keySignals = "RSMRST# · PWRBTN# · PM_SLP_S4#",
        apprenticeNote = "Es el cerebro de encendido: revisa el botón Power, la pila del reloj y la BIOS antes de despertar al resto.",
        expertNote = "Super I/O / EC lee SPI BIOS, libera RSMRST# (3.3V) y al pulsar PWRBTN# (3.3V->0V) recibe PM_SLP_S4#/SLP_S3# del PCH.",
        faultReason = "EC sin señal ACIN, firmware EC corrupto o pila CMOS descargada deteniendo RSMRST#.",
        faultSymptom = "Standby sano (~0.015A), 3.3V en botón Power, pero al pulsar NO reacciona ni enciende LED.",
        normX = 0.17f,
        normY = 0.76f
    ),
    PowerSequenceNode(
        index = 4,
        title = "5. RAM (S3)",
        shortTitle = "RAM VDDQ",
        expectedVoltage = "1.2V / 1.1V",
        keySignals = "PM_SLP_S4# -> VDDQ · VTT",
        apprenticeNote = "Alimenta los módulos de memoria RAM cuando presionas encendido. Si falta, la secuencia se corta.",
        expertNote = "Habilitada por SLP_S4# (estado S3). DDR4 = 1.2V (VTT 0.6V), DDR5 = 1.1V. Sin su PGOOD no arranca S0.",
        faultReason = "Regulador de RAM sin habilitación o capacitor SMD en corto en VDDQ.",
        faultSymptom = "Consumo sube a 0.120A–0.220A y cae inmediatamente a standby (reinicio en bucle).",
        normX = 0.50f,
        normY = 0.76f
    ),
    PowerSequenceNode(
        index = 5,
        title = "6. VCore CPU (S0)",
        shortTitle = "VCore CPU",
        expectedVoltage = "0.85V – 1.20V",
        keySignals = "SLP_S3# · VR_ON · PLT_RST#",
        apprenticeNote = "Última etapa de potencia: alimenta al procesador. Baja impedancia (2–25 Ω) aquí es normal, no la confundas con corto.",
        expertNote = "Estado S0: ALL_SYS_PWRGD habilita VR_ON (3.3V) al PWM de CPU -> genera VCore, VCCGT y libera PLT_RST# hacia POST.",
        faultReason = "Falta VR_ON, DrMOS perforado o falla en PWM de CPU impidiendo PLT_RST#.",
        faultSymptom = "Ventilador gira, consumo clavado en ~0.320A–0.450A sin imagen ni actividad USB.",
        normX = 0.83f,
        normY = 0.76f
    )
)

@Composable
fun PowerSequenceInteractiveDiagramCard(
    skillLevel: TechSkillLevel = TechSkillLevel.APPRENTICE,
    modifier: Modifier = Modifier
) {
    var selectedStageIdx by rememberSaveable { mutableIntStateOf(0) }
    var faultStageIdx by rememberSaveable { mutableStateOf<Int?>(null) }

    val selectedNode = POWER_SEQUENCE_STAGES[selectedStageIdx]
    val activeFaultIdx = faultStageIdx

    val flowTransition = rememberInfiniteTransition(label = "powerFlow")
    val flowPhase by flowTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "flowDot"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            1.dp,
            if (activeFaultIdx != null) CoralError.copy(alpha = 0.55f) else EmeraldAccent.copy(alpha = 0.45f)
        ),
        colors = CardDefaults.cardColors(containerColor = SlateCard)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountTree,
                        contentDescription = null,
                        tint = if (activeFaultIdx != null) CoralError else EmeraldAccent
                    )
                    Column {
                        Text(
                            text = "Flujo Interactivo de Encendido (Power Sequence)",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Toca cada bloque o pulsa 'Simular Falla' para ver dónde se detiene la corriente.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
                TechMonospaceBadge(
                    text = if (activeFaultIdx == null) "S0 OK" else "FALLA #${activeFaultIdx + 1}",
                    accentColor = if (activeFaultIdx == null) EmeraldAccent else CoralError,
                    showCopyIcon = false
                )
            }

            // Action controls: Simular Falla + Restaurar Normal
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        val nextFault = when (faultStageIdx) {
                            null -> 1
                            in 1..4 -> faultStageIdx!! + 1
                            else -> 0
                        }
                        faultStageIdx = nextFault
                        selectedStageIdx = nextFault
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberAccent,
                        contentColor = SlateBg
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("simulate_power_fault_button")
                ) {
                    Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (activeFaultIdx == null) "Simular Falla" else "Simular Otra Falla",
                        fontWeight = FontWeight.Bold
                    )
                }

                if (activeFaultIdx != null) {
                    OutlinedButton(
                        onClick = { faultStageIdx = null },
                        border = BorderStroke(1.dp, EmeraldAccent),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldAccent),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("restore_power_sequence_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Normal")
                    }
                }
            }

            // Canvas flow traces + interactive blocks
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(235.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(SlateBg)
                    .border(1.dp, LabCodeBorder, RoundedCornerShape(14.dp))
            ) {
                val canvasW = maxWidth
                val canvasH = maxHeight

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Segment connections 0->1, 1->2, 2->3 (bus), 3->4, 4->5
                    for (segIdx in 0 until POWER_SEQUENCE_STAGES.lastIndex) {
                        val fromNode = POWER_SEQUENCE_STAGES[segIdx]
                        val toNode = POWER_SEQUENCE_STAGES[segIdx + 1]
                        val fromOff = Offset(w * fromNode.normX, h * fromNode.normY)
                        val toOff = Offset(w * toNode.normX, h * toNode.normY)

                        val isEnergized = activeFaultIdx == null || segIdx < activeFaultIdx
                        val stopsRightAtFault = activeFaultIdx != null && segIdx == activeFaultIdx - 1

                        val path = Path().apply {
                            moveTo(fromOff.x, fromOff.y)
                            if (segIdx == 2) {
                                // Clean stepped schematic bus between top row right (2) and bottom row left (3)
                                val midY = h * 0.505f
                                lineTo(fromOff.x, midY)
                                lineTo(toOff.x, midY)
                                lineTo(toOff.x, toOff.y)
                            } else {
                                lineTo(toOff.x, toOff.y)
                            }
                        }

                        val lineColor = when {
                            stopsRightAtFault -> AmberAccent
                            isEnergized -> CyanAccent
                            else -> Color(0xFF1E293B)
                        }

                        if (isEnergized) {
                            drawPath(
                                path = path,
                                color = lineColor.copy(alpha = 0.25f),
                                style = Stroke(width = 10f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                            drawPath(
                                path = path,
                                brush = Brush.linearGradient(listOf(EmeraldAccent, lineColor)),
                                style = Stroke(width = 4f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )

                            // Traveling luminous pulse along the active segment
                            val dotPos = if (segIdx == 2) {
                                val midY = h * 0.505f
                                when {
                                    flowPhase < 0.25f -> {
                                        val t = flowPhase / 0.25f
                                        Offset(fromOff.x, fromOff.y + (midY - fromOff.y) * t)
                                    }
                                    flowPhase < 0.75f -> {
                                        val t = (flowPhase - 0.25f) / 0.50f
                                        Offset(fromOff.x + (toOff.x - fromOff.x) * t, midY)
                                    }
                                    else -> {
                                        val t = (flowPhase - 0.75f) / 0.25f
                                        Offset(toOff.x, midY + (toOff.y - midY) * t)
                                    }
                                }
                            } else {
                                Offset(
                                    fromOff.x + (toOff.x - fromOff.x) * flowPhase,
                                    fromOff.y + (toOff.y - fromOff.y) * flowPhase
                                )
                            }
                            drawCircle(
                                color = Color(0xFFF8FAFC),
                                radius = 5f,
                                center = dotPos
                            )
                            drawCircle(
                                color = lineColor.copy(alpha = 0.55f),
                                radius = 10f,
                                center = dotPos
                            )
                        } else {
                            // Unpowered downstream dashed trace
                            drawPath(
                                path = path,
                                color = Color(0xFF334155),
                                style = Stroke(
                                    width = 3f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                                )
                            )
                        }
                    }
                }

                // Interactive stage nodes overlaid accurately over trace endpoints
                POWER_SEQUENCE_STAGES.forEach { node ->
                    val isFaultHere = activeFaultIdx == node.index
                    val isDownstreamCut = activeFaultIdx != null && node.index > activeFaultIdx
                    val isSelected = selectedStageIdx == node.index

                    val borderColor by animateColorAsState(
                        targetValue = when {
                            isFaultHere -> CoralError
                            isDownstreamCut -> Color(0xFF334155)
                            isSelected -> CyanAccent
                            else -> EmeraldAccent.copy(alpha = 0.7f)
                        },
                        animationSpec = tween(220),
                        label = "nodeBorder"
                    )
                    val containerColor = when {
                        isFaultHere -> CoralError.copy(alpha = 0.20f)
                        isDownstreamCut -> SlateCard.copy(alpha = 0.55f)
                        isSelected -> CyanAccent.copy(alpha = 0.20f)
                        else -> LabCodeBg
                    }

                    val nodeW = minOf(canvasW * 0.29f, 138.dp)
                    val nodeH = 70.dp

                    Surface(
                        modifier = Modifier
                            .offset {
                                val cx = (canvasW.toPx() * node.normX).roundToInt()
                                val cy = (canvasH.toPx() * node.normY).roundToInt()
                                IntOffset(
                                    cx - (nodeW.toPx() / 2f).roundToInt(),
                                    cy - (nodeH.toPx() / 2f).roundToInt()
                                )
                            }
                            .size(width = nodeW, height = nodeH)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(11.dp))
                            .clickable { selectedStageIdx = node.index }
                            .semantics { contentDescription = "Etapa ${node.title}" }
                            .testTag("power_seq_node_${node.index}"),
                        shape = RoundedCornerShape(11.dp),
                        color = containerColor,
                        border = BorderStroke(if (isSelected || isFaultHere) 2.dp else 1.dp, borderColor)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 6.dp, vertical = 5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = node.shortTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isDownstreamCut) TextSecondary.copy(alpha = 0.55f) else TextPrimary,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = when {
                                    isFaultHere -> "✕ CORTE"
                                    isDownstreamCut -> "0.00 V"
                                    else -> node.expectedVoltage
                                },
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    isFaultHere -> CoralError
                                    isDownstreamCut -> TextSecondary.copy(alpha = 0.5f)
                                    else -> EmeraldAccent
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Selected stage detail panel (adapts to Aprendiz / Experto)
            val isFaultAtSelected = activeFaultIdx == selectedNode.index
            val isCutByUpstream = activeFaultIdx != null && selectedNode.index > activeFaultIdx
            val detailAccent = when {
                isFaultAtSelected -> CoralError
                isCutByUpstream -> AmberAccent
                else -> CyanAccent
            }

            Surface(
                color = SlateCardElevated,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, detailAccent.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = selectedNode.title,
                            style = MaterialTheme.typography.labelLarge,
                            color = detailAccent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        TechMonospaceBadge(
                            text = when {
                                isFaultAtSelected -> "FALLA ACTIVA"
                                isCutByUpstream -> "SIN ENERGÍA"
                                else -> selectedNode.expectedVoltage
                            },
                            accentColor = detailAccent,
                            showCopyIcon = false
                        )
                    }

                    Text(
                        text = "Señales clave: ${selectedNode.keySignals}",
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldAccent
                    )

                    Text(
                        text = if (skillLevel == TechSkillLevel.APPRENTICE) {
                            selectedNode.apprenticeNote
                        } else {
                            selectedNode.expertNote
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )

                    if (activeFaultIdx != null) {
                        val faultNode = POWER_SEQUENCE_STAGES[activeFaultIdx]
                        Surface(
                            color = LabCodeBg,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, CoralError.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.padding(9.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WarningAmber,
                                    contentDescription = null,
                                    tint = CoralError,
                                    modifier = Modifier.size(16.dp)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = if (isCutByUpstream) {
                                            "Energía detenida antes en: ${faultNode.title}"
                                        } else {
                                            "Diagnóstico de la falla simulada:"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CoralError,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${faultNode.faultReason} Síntoma: ${faultNode.faultSymptom}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
