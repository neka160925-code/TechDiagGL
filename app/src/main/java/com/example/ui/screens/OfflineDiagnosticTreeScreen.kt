package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DiagnosticOutcomeNode
import com.example.data.DiagnosticQuestionNode
import com.example.data.DiagnosticTreeTutorData
import com.example.data.OfflineDiagnosticTreeData
import com.example.data.SchematicGlossaryData
import com.example.model.SchematicTermDef
import com.example.model.TechEquipmentMode
import com.example.model.TechSkillLevel
import com.example.ui.components.BasicToolsThreePhaseProtocolCard
import com.example.ui.components.CircularStepBadge
import com.example.ui.components.EquipmentModeSelectorBar
import com.example.ui.components.InteractiveShortCircuitHuntCard
import com.example.ui.components.SchematicTermPopupDialog
import com.example.ui.components.TechMonospaceBadge
import com.example.ui.components.TutorFourBlockSection
import com.example.ui.components.TutorModeToggleBar
import com.example.ui.components.formatTechnicalAnnotatedString
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CoralError
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.SlateBg
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private data class TreeHistoryStep(
    val nodeId: String,
    val question: String,
    val answeredYes: Boolean
)

/**
 * Diagnóstico Guiado Offline rediseñado con estructura visual de 4 Bloques:
 * - Interruptor superior "🌱 Modo Aprendiz / ⚡ Modo Técnico" + Glosario tocable
 * - Cada pregunta y cada falla aislada incluye:
 *   Bloque 1 (Palabras simples + analogía)
 *   Bloque 2 (Diagrama Esquemático Interactivo Canvas con TPs tocables y puntas iluminadas)
 *   Bloque 3 (Guía de Medición con Multímetro Vectorial Canvas + Puntas + Normal vs Falla + SMD)
 *   Bloque 4 (Checklist interactivo antes de contestar SÍ / NO o ejecutar la reparación)
 */
@Composable
fun OfflineDiagnosticTreeScreen(
    skillLevel: TechSkillLevel,
    onSkillLevelChange: (TechSkillLevel) -> Unit,
    equipmentMode: TechEquipmentMode,
    onEquipmentModeChange: (TechEquipmentMode) -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val history = remember { mutableStateListOf<TreeHistoryStep>() }
    val localChecks = remember { mutableStateMapOf<String, Boolean>() }
    var popupTerm by remember { mutableStateOf<SchematicTermDef?>(null) }

    val currentNodeId = history.lastOrNull()?.let { last ->
        val prevQuestion = OfflineDiagnosticTreeData.nodes[last.nodeId] as? DiagnosticQuestionNode
        if (last.answeredYes) prevQuestion?.yesNextId else prevQuestion?.noNextId
    } ?: OfflineDiagnosticTreeData.ROOT_ID

    val currentNode = OfflineDiagnosticTreeData.nodes[currentNodeId]
        ?: OfflineDiagnosticTreeData.nodes[OfflineDiagnosticTreeData.ROOT_ID]!!

    val clipboard = LocalClipboardManager.current

    val openAcronymPopup: (String) -> Unit = { token ->
        SchematicGlossaryData.findByToken(token)?.let { popupTerm = it }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Interruptor 🌱 Modo Aprendiz / ⚡ Modo Técnico + Selector Global de Equipo
            item {
                TutorModeToggleBar(
                    skillLevel = skillLevel,
                    onSkillLevelChange = onSkillLevelChange
                )
            }

            item {
                EquipmentModeSelectorBar(
                    equipmentMode = equipmentMode,
                    onEquipmentModeChange = onEquipmentModeChange
                )
            }

            if (equipmentMode == TechEquipmentMode.MULTIMETER_AND_CHARGER) {
                item(key = "tree_basic_tools_protocol") {
                    BasicToolsThreePhaseProtocolCard(
                        skillLevel = skillLevel,
                        initiallyExpanded = false
                    )
                }
            }

            // 2. Cabecera del Diagnóstico Guiado + Controles Atrás/Reiniciar
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.5f)),
                    colors = CardDefaults.cardColors(containerColor = SlateCard)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                Icon(Icons.Default.AccountTree, contentDescription = null, tint = CyanAccent)
                                Column {
                                    Text(
                                        text = "Diagnóstico Guiado Paso a Paso",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Mide cada punto con el multímetro gráfico y responde SÍ o NO.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                            TechMonospaceBadge(
                                text = "100% OFFLINE",
                                accentColor = EmeraldAccent,
                                showCopyIcon = false
                            )
                        }

                        if (history.isNotEmpty()) {
                            HorizontalDivider(color = SlateBorder)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = {
                                        if (history.isNotEmpty()) history.removeAt(history.lastIndex)
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Paso anterior",
                                        tint = CyanAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("Paso anterior", color = CyanAccent)
                                }
                                TextButton(
                                    onClick = {
                                        history.clear()
                                        localChecks.clear()
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        Icons.Default.Refresh,
                                        contentDescription = "Reiniciar diagnóstico",
                                        tint = AmberAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("Reiniciar", color = AmberAccent)
                                }
                            }
                        }
                    }
                }
            }

            // 3. Tarjeta Activa del Árbol con Estructura Completa de 4 Bloques Visuales
            item {
                AnimatedContent(targetState = currentNode, label = "guided_tutor_node") { node ->
                    when (node) {
                        is DiagnosticQuestionNode -> {
                            GuidedQuestionVisualCard(
                                stepNumber = history.size + 1,
                                node = node,
                                skillLevel = skillLevel,
                                equipmentMode = equipmentMode,
                                checkedState = localChecks,
                                onToggleCheck = { id, checked -> localChecks[id] = checked },
                                onAcronymClick = openAcronymPopup,
                                onAnswerYes = {
                                    history.add(TreeHistoryStep(node.id, node.question, true))
                                },
                                onAnswerNo = {
                                    history.add(TreeHistoryStep(node.id, node.question, false))
                                }
                            )
                        }

                        is DiagnosticOutcomeNode -> {
                            GuidedOutcomeVisualCard(
                                node = node,
                                skillLevel = skillLevel,
                                equipmentMode = equipmentMode,
                                checkedState = localChecks,
                                onToggleCheck = { id, checked -> localChecks[id] = checked },
                                onAcronymClick = openAcronymPopup,
                                onCopySummary = {
                                    val summary = buildString {
                                        appendLine(node.isolatedStage)
                                        appendLine(node.summary)
                                        appendLine("Componentes sospechosos: ${node.probableComponents.joinToString("; ")}")
                                        appendLine("Verificación: ${node.multimeterVerification}")
                                        appendLine("Acción recomendada: ${node.nextAction}")
                                    }
                                    clipboard.setText(AnnotatedString(summary))
                                    onShowToast("Diagnóstico aislado copiado")
                                },
                                onRestart = {
                                    history.clear()
                                    localChecks.clear()
                                }
                            )
                        }
                    }
                }
            }

            // 4. Ruta de Descarte Recorrida
            if (history.isNotEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SlateBorder),
                        colors = CardDefaults.cardColors(containerColor = SlateCard)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "RUTA DE DESCARTE RECORRIDA",
                                fontFamily = FontFamily.Monospace,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            history.forEachIndexed { idx, step ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularStepBadge(
                                        number = idx + 1,
                                        accentColor = if (step.answeredYes) EmeraldAccent else AmberAccent
                                    )
                                    Text(
                                        text = step.question,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TechMonospaceBadge(
                                        text = if (step.answeredYes) "SÍ" else "NO",
                                        accentColor = if (step.answeredYes) EmeraldAccent else CoralError,
                                        showCopyIcon = false
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    popupTerm?.let { def ->
        SchematicTermPopupDialog(
            term = def,
            skillLevel = skillLevel,
            onDismiss = { popupTerm = null }
        )
    }
}

@Composable
private fun GuidedQuestionVisualCard(
    stepNumber: Int,
    node: DiagnosticQuestionNode,
    skillLevel: TechSkillLevel,
    equipmentMode: TechEquipmentMode,
    checkedState: Map<String, Boolean>,
    onToggleCheck: (String, Boolean) -> Unit,
    onAcronymClick: (String) -> Unit,
    onAnswerYes: () -> Unit,
    onAnswerNo: () -> Unit
) {
    val tutorContent = remember(node.id) { DiagnosticTreeTutorData.forQuestion(node) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Encabezado claro de la pregunta actual
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.2.dp, CyanAccent.copy(alpha = 0.65f)),
            colors = CardDefaults.cardColors(containerColor = SlateCard)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularStepBadge(number = stepNumber, accentColor = CyanAccent)
                    TechMonospaceBadge(
                        text = node.stageBadge,
                        accentColor = CyanAccent,
                        showCopyIcon = false
                    )
                }
                Text(
                    text = formatTechnicalAnnotatedString(node.question),
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Estructura visual unificada de 4 Bloques para esta medición
        TutorFourBlockSection(
            content = tutorContent,
            skillLevel = skillLevel,
            checkedState = checkedState,
            onToggleCheck = onToggleCheck,
            onAcronymClick = onAcronymClick,
            showSmdVisualCard = true,
            equipmentMode = equipmentMode
        )

        // Botones de decisión SÍ / NO tras completar el checklist
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.45f)),
            colors = CardDefaults.cardColors(containerColor = SlateCard)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "¿Qué resultado obtuviste en tu medición?",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onAnswerYes,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .testTag("tree_yes_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldAccent,
                            contentColor = SlateBg
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("SÍ", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onAnswerNo,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .testTag("tree_no_button"),
                        border = BorderStroke(1.3.dp, CoralError),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralError),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("NO", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun GuidedOutcomeVisualCard(
    node: DiagnosticOutcomeNode,
    skillLevel: TechSkillLevel,
    equipmentMode: TechEquipmentMode,
    checkedState: Map<String, Boolean>,
    onToggleCheck: (String, Boolean) -> Unit,
    onAcronymClick: (String) -> Unit,
    onCopySummary: () -> Unit,
    onRestart: () -> Unit
) {
    val tutorContent = remember(node.id) { DiagnosticTreeTutorData.forOutcome(node) }
    val borderAccent = if (node.isCriticalShort) CoralError else EmeraldAccent

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.4.dp, borderAccent.copy(alpha = 0.75f)),
            colors = CardDefaults.cardColors(containerColor = SlateCard)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (node.isCriticalShort) {
                            Icon(Icons.Default.WarningAmber, contentDescription = null, tint = CoralError)
                        }
                        TechMonospaceBadge(
                            text = node.stageBadge,
                            accentColor = borderAccent,
                            showCopyIcon = false
                        )
                    }
                    IconButton(
                        onClick = onCopySummary,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            Icons.Default.ContentCopy,
                            contentDescription = "Copiar diagnóstico aislado",
                            tint = CyanAccent
                        )
                    }
                }

                Text(
                    text = node.isolatedStage,
                    style = MaterialTheme.typography.headlineSmall,
                    color = borderAccent,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Estructura completa de 4 Bloques Visuales para la falla aislada
        TutorFourBlockSection(
            content = tutorContent,
            skillLevel = skillLevel,
            checkedState = checkedState,
            onToggleCheck = onToggleCheck,
            onAcronymClick = onAcronymClick,
            showSmdVisualCard = true,
            equipmentMode = equipmentMode
        )

        // Si el diagnóstico final es un corto, ofrecer mini-simulador interactivo de caza de corto
        if (node.isCriticalShort) {
            InteractiveShortCircuitHuntCard()
        }

        Button(
            onClick = onRestart,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .testTag("tree_restart_button"),
            colors = ButtonDefaults.buttonColors(
                containerColor = CyanAccent,
                contentColor = SlateBg
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Evaluar Otro Equipo", fontWeight = FontWeight.Bold)
        }
    }
}
