package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.filled.ElectricBolt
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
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
import com.example.data.OfflineDiagnosticTreeData
import com.example.ui.components.CircularStepBadge
import com.example.ui.components.CourseCalloutBox
import com.example.ui.components.TechMonospaceBadge
import com.example.ui.components.formatTechnicalAnnotatedString
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CoralError
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.LabCodeBg
import com.example.ui.theme.LabCodeBorder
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OfflineDiagnosticTreeScreen(
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val history = remember { mutableStateListOf<TreeHistoryStep>() }
    val currentNodeId = history.lastOrNull()?.let { last ->
        val prevQuestion = OfflineDiagnosticTreeData.nodes[last.nodeId] as? DiagnosticQuestionNode
        if (last.answeredYes) prevQuestion?.yesNextId else prevQuestion?.noNextId
    } ?: OfflineDiagnosticTreeData.ROOT_ID

    val currentNode = OfflineDiagnosticTreeData.nodes[currentNodeId]
        ?: OfflineDiagnosticTreeData.nodes[OfflineDiagnosticTreeData.ROOT_ID]!!

    val clipboard = LocalClipboardManager.current

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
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
                                        text = "Asistente Guiado Sin Internet",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Árbol de descarte eléctrico Sí/No paso a paso en mesa",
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
                                    }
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
                                TextButton(onClick = { history.clear() }) {
                                    Icon(
                                        Icons.Default.Refresh,
                                        contentDescription = "Reiniciar árbol",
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

            item {
                AnimatedContent(targetState = currentNode, label = "tree_node") { node ->
                    when (node) {
                        is DiagnosticQuestionNode -> {
                            QuestionTreeCard(
                                stepNumber = history.size + 1,
                                node = node,
                                onAnswerYes = {
                                    history.add(TreeHistoryStep(node.id, node.question, true))
                                },
                                onAnswerNo = {
                                    history.add(TreeHistoryStep(node.id, node.question, false))
                                }
                            )
                        }

                        is DiagnosticOutcomeNode -> {
                            OutcomeTreeCard(
                                node = node,
                                onCopySummary = {
                                    val summary = buildString {
                                        appendLine("${node.isolatedStage}")
                                        appendLine(node.summary)
                                        appendLine("Componentes sospechosos: ${node.probableComponents.joinToString("; ")}")
                                        appendLine("Verificación: ${node.multimeterVerification}")
                                        appendLine("Acción recomendada: ${node.nextAction}")
                                    }
                                    clipboard.setText(AnnotatedString(summary))
                                    onShowToast("Resultado de descarte copiado")
                                },
                                onRestart = { history.clear() }
                            )
                        }
                    }
                }
            }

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
}

@Composable
private fun QuestionTreeCard(
    stepNumber: Int,
    node: DiagnosticQuestionNode,
    onAnswerYes: () -> Unit,
    onAnswerNo: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.55f)),
        colors = CardDefaults.cardColors(containerColor = SlateCard)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )

            Surface(
                color = LabCodeBg,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, LabCodeBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Default.ElectricBolt,
                            contentDescription = null,
                            tint = CyanAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "CÓMO COMPROBAR EN MESA",
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanAccent
                        )
                    }
                    Text(
                        text = formatTechnicalAnnotatedString(node.howToCheck),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                    HorizontalDivider(color = LabCodeBorder)
                    Text(
                        text = formatTechnicalAnnotatedString("Referencia normal: ${node.expectedReading}"),
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldAccent
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onAnswerYes,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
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
                        .heightIn(min = 50.dp)
                        .testTag("tree_no_button"),
                    border = BorderStroke(1.2.dp, CoralError),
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

@Composable
private fun OutcomeTreeCard(
    node: DiagnosticOutcomeNode,
    onCopySummary: () -> Unit,
    onRestart: () -> Unit
) {
    val borderAccent = if (node.isCriticalShort) CoralError else EmeraldAccent

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.2.dp, borderAccent.copy(alpha = 0.7f)),
        colors = CardDefaults.cardColors(containerColor = SlateCard)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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

            Text(
                text = formatTechnicalAnnotatedString(node.summary),
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )

            Surface(
                color = LabCodeBg,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, LabCodeBorder)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "COMPONENTES SOSPECHOSOS",
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberAccent
                    )
                    node.probableComponents.forEachIndexed { idx, comp ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            CircularStepBadge(number = idx + 1, accentColor = AmberAccent)
                            Text(
                                text = formatTechnicalAnnotatedString(comp),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            CourseCalloutBox(
                title = "🔌 Punto de Medición y Confirmación",
                body = node.multimeterVerification,
                isWarning = false
            )

            CourseCalloutBox(
                title = if (node.isCriticalShort) "⚠️ Protocolo Seguro de Intervención" else "🛠️ Siguiente Acción Recomendada",
                body = node.nextAction,
                isWarning = node.isCriticalShort
            )

            Button(
                onClick = onRestart,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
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
}
