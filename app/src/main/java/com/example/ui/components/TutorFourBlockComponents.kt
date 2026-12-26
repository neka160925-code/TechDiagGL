package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SchematicGlossaryData
import com.example.model.MeasurementGuideStep
import com.example.model.SchematicTermDef
import com.example.model.TechEquipmentMode
import com.example.model.TechSkillLevel
import com.example.model.TutorFourBlockContent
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
 * Interruptor superior "🌱 Modo Aprendiz / ⚡ Modo Técnico" compartido en Enseñanza y Diagnóstico Guiado.
 */
@Composable
fun TutorModeToggleBar(
    skillLevel: TechSkillLevel,
    onSkillLevelChange: (TechSkillLevel) -> Unit,
    modifier: Modifier = Modifier
) {
    val isApprentice = skillLevel == TechSkillLevel.APPRENTICE
    val activeAccent by animateColorAsState(
        targetValue = if (isApprentice) EmeraldAccent else AmberAccent,
        animationSpec = tween(220),
        label = "modeToggleAccent"
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SlateCard,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, activeAccent.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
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
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isApprentice) EmeraldAccent else Color.Transparent)
                        .clickable { onSkillLevelChange(TechSkillLevel.APPRENTICE) }
                        .padding(vertical = 10.dp, horizontal = 8.dp)
                        .testTag("tutor_mode_apprentice_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🌱 Modo Aprendiz",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isApprentice) SlateBg else TextSecondary,
                        maxLines = 1
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (!isApprentice) AmberAccent else Color.Transparent)
                        .clickable { onSkillLevelChange(TechSkillLevel.EXPERT) }
                        .padding(vertical = 10.dp, horizontal = 8.dp)
                        .testTag("tutor_mode_expert_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "⚡ Modo Técnico",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (!isApprentice) SlateBg else TextSecondary,
                        maxLines = 1
                    )
                }
            }

            Text(
                text = if (isApprentice) {
                    "Explicaciones claras con analogías de agua/electricidad y alertas paso a paso."
                } else {
                    "Directo a esquemáticos, rieles B+/ALW/VCore, señales # y caídas en Modo Diodo."
                },
                style = MaterialTheme.typography.labelSmall,
                color = activeAccent
            )
        }
    }
}

/**
 * Texto enriquecido donde cualquier sigla de esquemático (MOSFET, PWM, LDO, EC, BIOS, PCH, CLR, B+, etc.)
 * es tocable directamente para abrir su tarjeta de definición rápida.
 */
@Composable
fun TappableTechnicalText(
    text: String,
    onAcronymClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodySmall,
    color: Color = TextPrimary
) {
    val annotated = remember(text) {
        buildAnnotatedString {
            var lastIdx = 0
            SchematicGlossaryData.inlineAcronymRegex.findAll(text).forEach { match ->
                if (match.range.first > lastIdx) {
                    append(text.substring(lastIdx, match.range.first))
                }
                val token = match.value
                pushLink(
                    LinkAnnotation.Clickable(
                        tag = token,
                        styles = TextLinkStyles(
                            style = SpanStyle(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = CyanAccent,
                                background = LabCodeBg,
                                textDecoration = TextDecoration.Underline
                            )
                        ),
                        linkInteractionListener = { onAcronymClick(token) }
                    )
                )
                append(token)
                pop()
                lastIdx = match.range.last + 1
            }
            if (lastIdx < text.length) {
                append(text.substring(lastIdx))
            }
        }
    }

    Text(
        text = annotated,
        style = style.copy(color = color, lineHeight = 19.sp),
        modifier = modifier
    )
}

/**
 * Barra horizontal de siglas tocables (MOSFET, PWM, LDO, EC, BIOS, PCH...) que abren la tarjeta emergente.
 */
@Composable
fun TappableGlossaryChipsRow(
    acronyms: List<String>,
    onAcronymClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    headerLabel: String = "Glosario tocable (toca una sigla):"
) {
    val resolved = remember(acronyms) {
        val list = SchematicGlossaryData.resolveTags(acronyms)
        if (list.isEmpty()) SchematicGlossaryData.resolveTags(SchematicGlossaryData.coreQuickAcronyms) else list
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Default.HelpOutline,
                contentDescription = null,
                tint = CyanAccent,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = headerLabel,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            resolved.forEach { def ->
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onAcronymClick(def.acronym) }
                        .testTag("glossary_chip_${def.acronym}"),
                    color = LabCodeBg,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.48f))
                ) {
                    Text(
                        text = def.acronym,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyanAccent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
            }
        }
    }
}

/**
 * Tarjeta emergente rápida al tocar cualquier sigla de esquemático (MOSFET, PWM, LDO, EC, BIOS, PCH, etc.).
 */
@Composable
fun SchematicTermPopupDialog(
    term: SchematicTermDef,
    skillLevel: TechSkillLevel,
    onDismiss: () -> Unit
) {
    val isApprentice = skillLevel == TechSkillLevel.APPRENTICE
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateCard,
        titleContentColor = CyanAccent,
        textContentColor = TextPrimary,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TechMonospaceBadge(
                        text = term.acronym,
                        accentColor = CyanAccent,
                        showCopyIcon = false
                    )
                    TechMonospaceBadge(
                        text = if (isApprentice) "🌱 Aprendiz" else "⚡ Técnico",
                        accentColor = if (isApprentice) EmeraldAccent else AmberAccent,
                        showCopyIcon = false
                    )
                }
                Text(
                    text = term.fullName,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isApprentice) term.apprenticeDefinition else term.expertDefinition,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
                Surface(
                    color = LabCodeBg,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "📏 REFERENCIA RÁPIDA EN MESA",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldAccent
                        )
                        Text(
                            text = term.typicalMeasurement,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text("Entendido", color = CyanAccent, fontWeight = FontWeight.Bold)
            }
        }
    )
}

/**
 * Motor unificado de los 4 Bloques Visuales Claros (usado en cada Lección del Curso y en cada Falla del Diagnóstico Guiado):
 * - Bloque 1: 💡 Qué pasa en palabras simples (+ analogía eléctrica + siglas tocables)
 * - Bloque 2: 🗺️ Flujo Visual del Circuito (Canvas interactivo con TP1/TP2 tocables y puntas iluminadas)
 * - Bloque 3: 🔧 Guía Exacta de Medición Paso a Paso (con Multímetro Vectorial Canvas + Puntas + Normal vs Falla + Seguridad + Guía SMD Física vs Símbolo)
 * - Bloque 4: ✅ Checklist Interactivo de Comprobación
 */
@Composable
fun TutorFourBlockSection(
    content: TutorFourBlockContent,
    skillLevel: TechSkillLevel,
    checkedState: Map<String, Boolean>,
    onToggleCheck: (String, Boolean) -> Unit,
    onAcronymClick: (String) -> Unit,
    showSmdVisualCard: Boolean = true,
    equipmentMode: TechEquipmentMode = TechEquipmentMode.FULL_WORKSHOP,
    modifier: Modifier = Modifier
) {
    val isApprentice = skillLevel == TechSkillLevel.APPRENTICE
    val isBasicToolsMode = equipmentMode == TechEquipmentMode.MULTIMETER_AND_CHARGER

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // =========================================================================
        // BLOQUE 1 — 💡 Qué pasa en palabras simples
        // =========================================================================
        BlockContainerCard(
            blockNumber = "BLOQUE 1",
            blockTitle = if (isApprentice) "💡 Qué pasa en palabras simples" else "⚡ Arquitectura y Causa Técnica",
            accentColor = EmeraldAccent
        ) {
            TappableTechnicalText(
                text = if (isApprentice) content.simpleExplanationApprentice else content.simpleExplanationExpert,
                onAcronymClick = onAcronymClick,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )

            if (isApprentice && content.analogyText.isNotBlank()) {
                Surface(
                    color = EmeraldAccent.copy(alpha = 0.09f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = null,
                            tint = EmeraldAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = content.analogyTitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldAccent,
                                fontWeight = FontWeight.Bold
                            )
                            TappableTechnicalText(
                                text = content.analogyText,
                                onAcronymClick = onAcronymClick,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }

            if (content.glossaryTags.isNotEmpty()) {
                TappableGlossaryChipsRow(
                    acronyms = content.glossaryTags,
                    onAcronymClick = onAcronymClick
                )
            }
        }

        // =========================================================================
        // BLOQUE 2 — 🗺️ Flujo Visual del Circuito (Canvas Interactivo)
        // =========================================================================
        BlockContainerCard(
            blockNumber = "BLOQUE 2",
            blockTitle = "🗺️ Flujo Visual del Circuito",
            accentColor = CyanAccent
        ) {
            InteractiveSchematicFlowCanvas(
                title = content.circuitFlowTitle,
                summary = content.circuitFlowSummary,
                stages = content.circuitFlowStages,
                onAcronymClick = onAcronymClick
            )
        }

        // =========================================================================
        // BLOQUE 3 — 🔧 Guía Exacta de Medición Paso a Paso + Multímetro Vectorial
        // =========================================================================
        BlockContainerCard(
            blockNumber = "BLOQUE 3",
            blockTitle = if (isBasicToolsMode) {
                "🔧 Guía con Solo Multímetro + Cargador"
            } else {
                "🔧 Guía Exacta de Medición Paso a Paso"
            },
            accentColor = AmberAccent
        ) {
            if (isBasicToolsMode) {
                Surface(
                    color = CyanAccent.copy(alpha = 0.10f),
                    shape = RoundedCornerShape(9.dp),
                    border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "🧰 Adaptado a Multímetro Estándar (20V⎓, 🔊, ->|-, 200 Ω) + Cargador Original. Sin fuente de banco ni osciloscopio.",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanAccent,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 9.dp, vertical = 7.dp)
                    )
                }
            }

            content.measurementSteps.forEach { rawStep ->
                val adaptedStep = remember(rawStep, equipmentMode) {
                    adaptMeasurementStepForEquipmentMode(rawStep, equipmentMode)
                }
                MeasurementStepVisualCard(
                    step = adaptedStep,
                    skillLevel = skillLevel,
                    equipmentMode = equipmentMode,
                    onAcronymClick = onAcronymClick
                )
            }

            if (showSmdVisualCard) {
                SmdPhysicalVsSymbolCard(
                    initialComponent = content.featuredSmdComponent
                )
            }
        }

        // =========================================================================
        // BLOQUE 4 — ✅ Checklist Interactivo de Comprobación
        // =========================================================================
        if (content.checklistItems.isNotEmpty()) {
            val doneCount = content.checklistItems.count { checkedState[it.id] == true }
            val ratio = doneCount.toFloat() / content.checklistItems.size.coerceAtLeast(1).toFloat()

            BlockContainerCard(
                blockNumber = "BLOQUE 4",
                blockTitle = "✅ Checklist Interactivo de Comprobación",
                accentColor = EmeraldAccent,
                trailingBadge = "$doneCount / ${content.checklistItems.size}"
            ) {
                LinearProgressIndicator(
                    progress = { ratio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = EmeraldAccent,
                    trackColor = SlateBg
                )

                content.checklistItems.forEach { item ->
                    val isChecked = checkedState[item.id] == true
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onToggleCheck(item.id, !isChecked) }
                            .testTag("tutor_check_${item.id}"),
                        color = if (isChecked) EmeraldAccent.copy(alpha = 0.12f) else SlateBg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isChecked) EmeraldAccent.copy(alpha = 0.6f) else LabCodeBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (isChecked) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                                contentDescription = if (isChecked) "Comprobación marcada" else "Marcar comprobación",
                                tint = if (isChecked) EmeraldAccent else TextSecondary,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isChecked) EmeraldAccent else TextPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Esperado: ${item.expectedCheck}",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.5.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BlockContainerCard(
    blockNumber: String,
    blockTitle: String,
    accentColor: Color,
    trailingBadge: String? = null,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SlateCard,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.42f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                    Surface(
                        color = accentColor.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = blockNumber,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = accentColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = blockTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (trailingBadge != null) {
                    TechMonospaceBadge(
                        text = trailingBadge,
                        accentColor = accentColor,
                        showCopyIcon = false
                    )
                }
            }
            HorizontalDivider(color = SlateBorder)
            content()
        }
    }
}

@Composable
private fun MeasurementStepVisualCard(
    step: MeasurementGuideStep,
    skillLevel: TechSkillLevel,
    equipmentMode: TechEquipmentMode,
    onAcronymClick: (String) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SlateCardElevated,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, LabCodeBorder)
    ) {
        Column(
            modifier = Modifier.padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            // Step Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CircularStepBadge(number = step.stepNumber, accentColor = CyanAccent)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Paso ${step.stepNumber}: ${step.title}",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Build,
                            contentDescription = null,
                            tint = CyanAccent,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = step.toolAndSetting,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = CyanAccent,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Safety Warning FIRST before measuring!
            Surface(
                color = AmberAccent.copy(alpha = 0.12f),
                shape = RoundedCornerShape(9.dp),
                border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.52f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.WarningAmber,
                        contentDescription = null,
                        tint = AmberAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = step.safetyWarning,
                        style = MaterialTheme.typography.bodySmall,
                        color = AmberAccent,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp
                    )
                }
            }

            // Interactive Vector Digital Multimeter Canvas
            StepVectorMultimeterCanvas(
                scale = step.meterScale,
                normalLcdValue = step.normalLcdValue,
                faultLcdValue = step.faultLcdValue,
                isFaultBeep = step.isFaultBeep,
                testTagPrefix = "step_${step.stepNumber}_meter",
                equipmentMode = equipmentMode
            )

            // Probe Placement Side-by-Side (Black Probe vs Red Probe)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    color = SlateBg,
                    shape = RoundedCornerShape(9.dp),
                    border = BorderStroke(1.dp, SlateBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "⚫ PUNTA NEGRA",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextSecondary
                        )
                        TappableTechnicalText(
                            text = step.blackProbePlacement,
                            onAcronymClick = onAcronymClick,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                            color = TextPrimary
                        )
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    color = CoralError.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(9.dp),
                    border = BorderStroke(1.dp, CoralError.copy(alpha = 0.42f))
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "🔴 PUNTA ROJA",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = CoralError
                        )
                        TappableTechnicalText(
                            text = step.redProbePlacement,
                            onAcronymClick = onAcronymClick,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                            color = TextPrimary
                        )
                    }
                }
            }

            // Normal Reading vs Fault Reading Side-by-Side
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    color = EmeraldAccent.copy(alpha = 0.10f),
                    shape = RoundedCornerShape(9.dp),
                    border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "✅ LECTURA NORMAL",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldAccent
                        )
                        Text(
                            text = step.normalReading,
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.5.sp,
                            color = TextPrimary
                        )
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    color = CoralError.copy(alpha = 0.10f),
                    shape = RoundedCornerShape(9.dp),
                    border = BorderStroke(1.dp, CoralError.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "❌ LECTURA FALLA",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = CoralError
                        )
                        Text(
                            text = step.faultReading,
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.5.sp,
                            color = TextPrimary
                        )
                    }
                }
            }

            // Expert schematic note shown in ⚡ Modo Técnico
            if (skillLevel == TechSkillLevel.EXPERT && step.expertTip.isNotBlank()) {
                Surface(
                    color = LabCodeBg,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "⚡",
                            fontSize = 12.sp
                        )
                        TappableTechnicalText(
                            text = step.expertTip,
                            onAcronymClick = onAcronymClick,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                            color = CyanAccent
                        )
                    }
                }
            }
        }
    }
}
