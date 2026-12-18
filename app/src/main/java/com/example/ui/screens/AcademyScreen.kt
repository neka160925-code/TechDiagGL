package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.OfflineAcademyData
import com.example.model.AcademyModule
import com.example.model.SavedPracticeCase
import com.example.model.TechSkillLevel
import com.example.ui.components.CourseCalloutBox
import com.example.ui.components.MultimeterBoardSimulatorCard
import com.example.ui.components.PowerSequenceInteractiveDiagramCard
import com.example.ui.components.SmdComponentProbeGuideCard
import com.example.ui.components.TechMonospaceBadge
import com.example.ui.components.TechnicalRichContent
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
import com.example.viewmodel.AcademyPracticeUiState
import com.example.viewmodel.CustomLessonUiState

@Composable
fun AcademyScreen(
    completedModules: Set<String>,
    skillLevel: TechSkillLevel,
    practiceState: AcademyPracticeUiState,
    customLessonState: CustomLessonUiState,
    onToggleModuleCompleted: (String, Boolean) -> Unit,
    onStartPractice: (AcademyModule, Boolean) -> Unit,
    onSubmitAnswer: (AcademyModule, SavedPracticeCase, String) -> Unit,
    onDismissPractice: () -> Unit,
    onGenerateCustomLesson: (String) -> Unit,
    onClearCustomLesson: () -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val modules = OfflineAcademyData.modules
    val expandedMap = remember { mutableStateMapOf("m0" to true) }
    var selectedCanvasLab by rememberSaveable { mutableIntStateOf(0) }
    val completedCount = modules.count { completedModules.contains(it.id) }
    val progressRatio = completedCount.toFloat() / modules.size.coerceAtLeast(1).toFloat()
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
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.School, contentDescription = null, tint = CyanAccent)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "🎓 Curso Electrónica de Taller (${modules.size} Módulos)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Desde M0 seguridad ESD y Ley de Ohm hasta simuladores Canvas, rework SMD, BIOS CH341A y UEFI.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            TechMonospaceBadge(
                                text = skillLevel.shortLabel,
                                accentColor = if (skillLevel == TechSkillLevel.APPRENTICE) EmeraldAccent else AmberAccent,
                                showCopyIcon = false
                            )
                        }

                        LinearProgressIndicator(
                            progress = { progressRatio },
                            modifier = Modifier.fillMaxWidth(),
                            color = EmeraldAccent,
                            trackColor = SlateBg
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Progreso del curso: $completedCount de ${modules.size} módulos",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldAccent
                            )
                            TechMonospaceBadge(
                                text = "${(progressRatio * 100).toInt()}%",
                                accentColor = EmeraldAccent,
                                showCopyIcon = false
                            )
                        }
                    }
                }
            }

            // Interactive Canvas Labs Section (100% offline)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            0 to "Multímetro en Placa",
                            1 to "Flujo de Encendido",
                            2 to "Guía SMD (Canvas)"
                        ).forEach { (idx, title) ->
                            FilterChip(
                                selected = selectedCanvasLab == idx,
                                onClick = { selectedCanvasLab = idx },
                                label = { Text(title, fontWeight = FontWeight.SemiBold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyanAccent,
                                    selectedLabelColor = SlateBg,
                                    containerColor = SlateCard,
                                    labelColor = TextSecondary
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("academy_canvas_tab_$idx")
                            )
                        }
                    }

                    when (selectedCanvasLab) {
                        0 -> MultimeterBoardSimulatorCard()
                        1 -> PowerSequenceInteractiveDiagramCard(skillLevel = skillLevel)
                        else -> SmdComponentProbeGuideCard(skillLevel = skillLevel)
                    }
                }
            }

            item {
                CustomLessonGeneratorCard(
                    state = customLessonState,
                    onGenerate = onGenerateCustomLesson,
                    onClear = onClearCustomLesson,
                    onCopy = { text ->
                        clipboard.setText(AnnotatedString(text))
                        onShowToast("Clase personalizada copiada")
                    },
                    onCopyToken = { value, toast ->
                        clipboard.setText(AnnotatedString(value))
                        onShowToast(toast)
                    },
                    onPracticeTopic = { topic ->
                        onStartPractice(
                            AcademyModule(
                                id = "custom_${topic.hashCode()}",
                                code = "IA",
                                title = topic,
                                subtitle = "Práctica personalizada a demanda",
                                durationLabel = "A medida",
                                sections = emptyList(),
                                keyRules = emptyList(),
                                practiceTopicPrompt = "Tema personalizado elegido por el técnico: $topic. Plantea un caso práctico realista en mesa con lecturas de multímetro o fuente de laboratorio sobre este tema."
                            ),
                            false
                        )
                    }
                )
            }

            items(modules, key = { it.id }) { module ->
                val isCompleted = completedModules.contains(module.id)
                val isExpanded = expandedMap[module.id] ?: false
                AcademyModuleCard(
                    module = module,
                    skillLevel = skillLevel,
                    isCompleted = isCompleted,
                    isExpanded = isExpanded,
                    onToggleExpand = { expandedMap[module.id] = !isExpanded },
                    onToggleComplete = { onToggleModuleCompleted(module.id, !isCompleted) },
                    onCopyValue = { value, toast ->
                        clipboard.setText(AnnotatedString(value))
                        onShowToast(toast)
                    },
                    onStartPractice = { onStartPractice(module, false) }
                )
            }
        }
    }

    if (practiceState !is AcademyPracticeUiState.Hidden) {
        AcademyPracticeDialog(
            state = practiceState,
            onSubmitAnswer = onSubmitAnswer,
            onRequestNewAiCase = { mod -> onStartPractice(mod, true) },
            onMarkCompleted = { id ->
                if (!id.startsWith("custom_")) {
                    onToggleModuleCompleted(id, true)
                }
            },
            onDismiss = onDismissPractice
        )
    }
}

@Composable
private fun CustomLessonGeneratorCard(
    state: CustomLessonUiState,
    onGenerate: (String) -> Unit,
    onClear: () -> Unit,
    onCopy: (String) -> Unit,
    onCopyToken: (String, String) -> Unit,
    onPracticeTopic: (String) -> Unit
) {
    var topicDraft by rememberSaveable { mutableStateOf("") }
    val quickTopics = listOf(
        "IC de carga BQ24780S",
        "Controlador USB-C CD3217",
        "DrMOS de VCore",
        "Limpia región Intel ME"
    )
    val isBusy = state is CustomLessonUiState.Generating

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.55f)),
        colors = CardDefaults.cardColors(containerColor = SlateCard)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "🎯 Aprender un tema específico",
                style = MaterialTheme.typography.titleSmall,
                color = AmberAccent,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Escribe cualquier integrado, circuito o falla y la IA generará una clase estructurada con mediciones clave y un caso de prueba.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            OutlinedTextField(
                value = topicDraft,
                onValueChange = { topicDraft = it },
                placeholder = { Text("Ej: MOSFET canal P entrada 19V, falla VRM, eDP backlight...") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AmberAccent,
                    unfocusedBorderColor = SlateBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("custom_lesson_topic_input")
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickTopics.forEach { preset ->
                    AssistChip(
                        onClick = {
                            topicDraft = preset
                            if (!isBusy) onGenerate(preset)
                        },
                        label = { Text(preset, style = MaterialTheme.typography.bodySmall) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = SlateBg,
                            labelColor = TextPrimary
                        )
                    )
                }
            }

            Button(
                onClick = { onGenerate(topicDraft) },
                enabled = !isBusy && topicDraft.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("generate_custom_lesson_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmberAccent,
                    contentColor = SlateBg
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = SlateBg, strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Generando clase técnica...", fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Generar Clase Personalizada IA", fontWeight = FontWeight.Bold)
                }
            }

            when (state) {
                is CustomLessonUiState.Idle -> Unit
                is CustomLessonUiState.Generating -> {
                    if (state.partialText.isNotBlank()) {
                        Surface(
                            color = SlateBg,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = state.partialText,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                is CustomLessonUiState.Ready -> {
                    Surface(
                        color = LabCodeBg,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Clase: ${state.topic}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = CyanAccent,
                                    modifier = Modifier.weight(1f)
                                )
                                Row {
                                    IconButton(
                                        onClick = { onCopy(state.lessonText) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = "Copiar clase", tint = TextSecondary, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(
                                        onClick = onClear,
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Cerrar clase", tint = TextSecondary, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            HorizontalDivider(color = LabCodeBorder)
                            TechnicalRichContent(
                                text = state.lessonText,
                                accentColor = CyanAccent,
                                showProbabilityBars = false,
                                showQuickCopyTokens = true,
                                onCopyText = onCopyToken
                            )
                            OutlinedButton(
                                onClick = { onPracticeTopic(state.topic) },
                                modifier = Modifier.fillMaxWidth(),
                                border = BorderStroke(1.dp, EmeraldAccent),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldAccent)
                            ) {
                                Icon(Icons.Default.Science, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("🧪 Practicar este tema con Caso IA")
                            }
                        }
                    }
                }

                is CustomLessonUiState.Error -> {
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = CoralError
                    )
                }
            }
        }
    }
}

@Composable
private fun AcademyModuleCard(
    module: AcademyModule,
    skillLevel: TechSkillLevel,
    isCompleted: Boolean,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onToggleComplete: () -> Unit,
    onCopyValue: (String, String) -> Unit,
    onStartPractice: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            1.dp,
            when {
                isCompleted -> EmeraldAccent.copy(alpha = 0.6f)
                isExpanded -> CyanAccent.copy(alpha = 0.6f)
                else -> SlateBorder
            }
        ),
        colors = CardDefaults.cardColors(containerColor = SlateCard)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onToggleComplete,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                        contentDescription = if (isCompleted) "Marcar módulo como pendiente" else "Marcar módulo como completado",
                        tint = if (isCompleted) EmeraldAccent else CyanAccent
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 6.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TechMonospaceBadge(
                            text = module.code,
                            accentColor = if (isCompleted) EmeraldAccent else CyanAccent,
                            showCopyIcon = false
                        )
                        Text(
                            text = module.durationLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            color = TextSecondary
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = module.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = module.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (isExpanded) "Contraer lección" else "Expandir lección",
                    tint = CyanAccent
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = SlateBorder)

                    // Adaptive highlight order: Apprentice emphasizes Safety Warning first; Expert highlights Measurement Point first
                    if (skillLevel == TechSkillLevel.APPRENTICE && module.technicalWarning.isNotBlank()) {
                        CourseCalloutBox(
                            title = "⚠️ Precaución Técnica (Prioridad Aprendiz)",
                            body = module.technicalWarning,
                            isWarning = true
                        )
                    } else if (skillLevel == TechSkillLevel.EXPERT && module.measurementPoint.isNotBlank()) {
                        CourseCalloutBox(
                            title = "🔌 Punto Crítico de Medición (Modo Experto)",
                            body = module.measurementPoint,
                            isWarning = false,
                            onCopy = {
                                onCopyValue(module.measurementPoint, "Punto de medición copiado")
                            }
                        )
                    }

                    module.sections.forEach { (heading, body) ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = heading,
                                style = MaterialTheme.typography.labelLarge,
                                color = CyanAccent
                            )
                            TechnicalRichContent(
                                text = body,
                                accentColor = CyanAccent,
                                showProbabilityBars = false,
                                showQuickCopyTokens = false,
                                onCopyText = onCopyValue
                            )
                        }
                    }

                    // Embedded interactive Canvas diagram directly inside matching lessons
                    when (module.id) {
                        "m2" -> MultimeterBoardSimulatorCard()
                        "m3" -> SmdComponentProbeGuideCard(skillLevel = skillLevel)
                        "m4", "m5" -> PowerSequenceInteractiveDiagramCard(skillLevel = skillLevel)
                    }

                    if (skillLevel == TechSkillLevel.APPRENTICE && module.measurementPoint.isNotBlank()) {
                        CourseCalloutBox(
                            title = "🔌 Punto de Medición",
                            body = module.measurementPoint,
                            isWarning = false,
                            onCopy = {
                                onCopyValue(module.measurementPoint, "Punto de medición copiado")
                            }
                        )
                    } else if (skillLevel == TechSkillLevel.EXPERT && module.technicalWarning.isNotBlank()) {
                        CourseCalloutBox(
                            title = "⚠️ Precaución Técnica",
                            body = module.technicalWarning,
                            isWarning = true
                        )
                    }

                    Surface(
                        color = LabCodeBg,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, LabCodeBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Reglas de oro en mesa:",
                                fontFamily = FontFamily.Monospace,
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldAccent
                            )
                            module.keyRules.forEach { rule ->
                                Text(
                                    text = formatTechnicalAnnotatedString("• $rule"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary
                                )
                            }
                        }
                    }

                    Button(
                        onClick = onStartPractice,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("practice_${module.id}_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldAccent,
                            contentColor = SlateBg
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Science, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("🧪 Practicar Caso de Taller", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun AcademyPracticeDialog(
    state: AcademyPracticeUiState,
    onSubmitAnswer: (AcademyModule, SavedPracticeCase, String) -> Unit,
    onRequestNewAiCase: (AcademyModule) -> Unit,
    onMarkCompleted: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var answerText by rememberSaveable { mutableStateOf("") }

    val activeModule = when (state) {
        is AcademyPracticeUiState.GeneratingCase -> state.module
        is AcademyPracticeUiState.ReadyForAnswer -> state.module
        is AcademyPracticeUiState.Evaluating -> state.module
        is AcademyPracticeUiState.Evaluated -> state.module
        is AcademyPracticeUiState.Error -> state.module
        AcademyPracticeUiState.Hidden -> return
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateCard,
        titleContentColor = CyanAccent,
        textContentColor = TextPrimary,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("🧪 Práctica ${activeModule.code}: ${activeModule.title}")
                val isLocalFast = when (state) {
                    is AcademyPracticeUiState.ReadyForAnswer -> state.practiceCase.isLocalFastMode
                    is AcademyPracticeUiState.Evaluated -> state.practiceCase.isLocalFastMode || state.evaluation.isLocalFastMode
                    else -> false
                }
                val isFromCache = state is AcademyPracticeUiState.ReadyForAnswer && state.loadedFromCache
                if (isLocalFast || isFromCache) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isLocalFast) {
                            Surface(
                                color = AmberAccent.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.45f)),
                                modifier = Modifier.testTag("local_fast_mode_badge")
                            ) {
                                Text(
                                    text = "Modo rápido local",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = FontFamily.Monospace,
                                    color = AmberAccent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        } else if (isFromCache) {
                            Surface(
                                color = EmeraldAccent.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = "Caché instantánea",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = FontFamily.Monospace,
                                    color = EmeraldAccent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (state) {
                    is AcademyPracticeUiState.GeneratingCase -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = CyanAccent, strokeWidth = 2.dp)
                            Text(
                                text = "Simulando falla rápida con Flash-Lite (máx. 8s)...",
                                style = MaterialTheme.typography.labelMedium,
                                color = CyanAccent
                            )
                        }
                    }

                    is AcademyPracticeUiState.ReadyForAnswer -> {
                        val practiceCase = state.practiceCase
                        Surface(
                            color = SlateBg,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, SlateBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = formatTechnicalAnnotatedString(practiceCase.equipmentAndSymptom),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (practiceCase.measurements.isNotEmpty()) {
                                    Surface(
                                        color = LabCodeBg,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, LabCodeBorder)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "📏 Mediciones en mesa:",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontFamily = FontFamily.Monospace,
                                                color = CyanAccent
                                            )
                                            practiceCase.measurements.forEach { measurement ->
                                                Text(
                                                    text = formatTechnicalAnnotatedString("• $measurement"),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TextPrimary
                                                )
                                            }
                                        }
                                    }
                                }
                                Text(
                                    text = formatTechnicalAnnotatedString("❓ ${practiceCase.question}"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldAccent,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            OutlinedButton(
                                onClick = {
                                    answerText = ""
                                    onRequestNewAiCase(activeModule)
                                },
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.55f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = CyanAccent),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("new_ai_practice_case_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "Generar nuevo caso con IA",
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "Nuevo caso con IA",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        OutlinedTextField(
                            value = answerText,
                            onValueChange = { answerText = it },
                            label = { Text("Tu diagnóstico y siguiente medición") },
                            placeholder = { Text("Explica qué componente falla y qué probarías...") },
                            minLines = 3,
                            maxLines = 5,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = EmeraldAccent,
                                unfocusedBorderColor = SlateBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("practice_answer_input")
                        )
                    }

                    is AcademyPracticeUiState.Evaluating -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = EmeraldAccent, strokeWidth = 2.dp)
                            Text("Evaluando tu diagnóstico técnico...", style = MaterialTheme.typography.labelMedium, color = EmeraldAccent)
                        }
                    }

                    is AcademyPracticeUiState.Evaluated -> {
                        val eval = state.evaluation
                        val verdictColor = when {
                            eval.verdict.equals("CORRECTO", ignoreCase = true) -> EmeraldAccent
                            eval.verdict.equals("PARCIAL", ignoreCase = true) -> AmberAccent
                            else -> CoralError
                        }
                        Surface(
                            color = SlateBg,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, verdictColor.copy(alpha = 0.55f))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TechMonospaceBadge(
                                    text = "VEREDICTO: ${eval.verdict}",
                                    accentColor = verdictColor,
                                    showCopyIcon = false
                                )
                                if (eval.summary.isNotBlank()) {
                                    Text(
                                        text = formatTechnicalAnnotatedString(eval.summary),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextPrimary
                                    )
                                }
                                HorizontalDivider(color = SlateBorder)
                                Text(
                                    text = "🔧 Resolución técnica:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyanAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = formatTechnicalAnnotatedString(eval.resolution),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary
                                )
                            }
                        }
                        if (!activeModule.id.startsWith("custom_")) {
                            OutlinedButton(
                                onClick = { onMarkCompleted(activeModule.id) },
                                modifier = Modifier.fillMaxWidth(),
                                border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.6f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldAccent)
                            ) {
                                Text("Marcar ${activeModule.code} como completado")
                            }
                        }
                    }

                    is AcademyPracticeUiState.Error -> {
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = CoralError
                        )
                        OutlinedButton(
                            onClick = { onRequestNewAiCase(activeModule) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Reintentar caso", color = CyanAccent)
                        }
                    }

                    AcademyPracticeUiState.Hidden -> Unit
                }
            }
        },
        confirmButton = {
            if (state is AcademyPracticeUiState.ReadyForAnswer) {
                Button(
                    onClick = {
                        onSubmitAnswer(activeModule, state.practiceCase, answerText)
                        answerText = ""
                    },
                    enabled = answerText.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent, contentColor = SlateBg),
                    modifier = Modifier.testTag("submit_practice_answer_button")
                ) {
                    Text("Evaluar respuesta")
                }
            } else if (state is AcademyPracticeUiState.Evaluated) {
                Button(
                    onClick = { onRequestNewAiCase(activeModule) },
                    colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = SlateBg),
                    modifier = Modifier.testTag("new_ai_practice_case_confirm_button")
                ) {
                    Text("Nuevo caso con IA")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = TextSecondary)
            }
        }
    )
}
