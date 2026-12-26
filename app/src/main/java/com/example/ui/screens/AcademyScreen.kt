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
import com.example.data.AcademyTutorContentData
import com.example.data.OfflineAcademyData
import com.example.data.SchematicGlossaryData
import com.example.data.SmdIdentifierData
import com.example.data.SmdPartId
import com.example.model.AcademyModule
import com.example.model.SavedPracticeCase
import com.example.model.SchematicTermDef
import com.example.model.SmdVisualType
import com.example.model.TechEquipmentMode
import com.example.model.TechSkillLevel
import com.example.ui.components.BasicToolsThreePhaseProtocolCard
import com.example.ui.components.EquipmentModeSelectorBar
import com.example.ui.components.InteractiveShortCircuitHuntCard
import com.example.ui.components.SchematicTermPopupDialog
import com.example.ui.components.SmdComponentInteractiveCard
import com.example.ui.components.SmdIdentifierHeaderControls
import com.example.ui.components.SmdPhysicalVsSymbolCard
import com.example.ui.components.TappableGlossaryChipsRow
import com.example.ui.components.TechMonospaceBadge
import com.example.ui.components.TechnicalRichContent
import com.example.ui.components.TutorFourBlockSection
import com.example.ui.components.TutorModeToggleBar
import com.example.ui.components.rememberSafeContinuityBeeper
import com.example.ui.components.rememberSmdDamagedStateMap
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

/**
 * Tutor Práctico Visual de Electrónica y Reparación de Laptops (Enseñanza).
 * Reemplaza bloques largos de texto y herramientas sueltas por una estructura unificada de 4 Bloques Visuales
 * con Multímetro Vectorial Canvas, Flujo Esquemático Interactivo con TPs tocables, Guía SMD Física vs Símbolo,
 * Mini-Simulador de Corto y Tutor IA Gemini integrado.
 */
@Composable
fun AcademyScreen(
    completedModules: Set<String>,
    checklistProgress: Map<String, Boolean>,
    skillLevel: TechSkillLevel,
    onSkillLevelChange: (TechSkillLevel) -> Unit,
    equipmentMode: TechEquipmentMode,
    onEquipmentModeChange: (TechEquipmentMode) -> Unit,
    practiceState: AcademyPracticeUiState,
    customLessonState: CustomLessonUiState,
    onToggleModuleCompleted: (String, Boolean) -> Unit,
    onToggleChecklistStep: (String, Boolean) -> Unit,
    onStartPractice: (AcademyModule, Boolean) -> Unit,
    onSubmitAnswer: (AcademyModule, SavedPracticeCase, String) -> Unit,
    onDismissPractice: () -> Unit,
    onGenerateCustomLesson: (String) -> Unit,
    onClearCustomLesson: () -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val modules = OfflineAcademyData.modules
    val expandedMap = remember { mutableStateMapOf("m4" to true) }
    var activeViewTab by rememberSaveable { mutableIntStateOf(0) } // 0=Lecciones, 4=Piezas SMD, 1=Simulador Corto, 2=Tutor IA, 3=Explicar al Cliente
    var popupTerm by remember { mutableStateOf<SchematicTermDef?>(null) }
    var smdSelectedFilter by remember { mutableStateOf<SmdPartId?>(null) }
    var smdUseBlueBoard by rememberSaveable { mutableStateOf(false) }
    var smdSoundEnabled by rememberSaveable { mutableStateOf(true) }
    val smdDamagedMap = rememberSmdDamagedStateMap()
    val playContinuityBeep = rememberSafeContinuityBeeper()
    val academyTabs = remember {
        listOf(
            0 to "📚 Lecciones (4 Bloques)",
            4 to "🔬 Identificar Piezas SMD",
            1 to "🔍 Simulador Corto",
            2 to "🤖 Clase IA a Demanda",
            3 to "🎓 Explicar al Cliente"
        )
    }

    val completedCount = modules.count { completedModules.contains(it.id) }
    val progressRatio = completedCount.toFloat() / modules.size.coerceAtLeast(1).toFloat()
    val clipboard = LocalClipboardManager.current

    val openAcronymPopup: (String) -> Unit = { token ->
        val found = SchematicGlossaryData.findByToken(token)
        if (found != null) {
            popupTerm = found
        }
    }

    if (activeViewTab == 3) {
        Column(
            modifier = modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                academyTabs.forEach { (tabIdx, label) ->
                    FilterChip(
                        selected = activeViewTab == tabIdx,
                        onClick = { activeViewTab = tabIdx },
                        label = { Text(label, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldAccent,
                            selectedLabelColor = SlateBg,
                            containerColor = SlateCard,
                            labelColor = TextSecondary
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("academy_section_tab_$tabIdx")
                    )
                }
            }
            ClientExplainerScreen(
                onShowToast = onShowToast,
                modifier = Modifier.weight(1f)
            )
        }
    } else {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Header de Tutor Práctico + Progreso
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.5f)),
                        colors = CardDefaults.cardColors(containerColor = SlateCard)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Default.School, contentDescription = null, tint = CyanAccent)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "🎓 Tutor Práctico de Electrónica (${modules.size} Lecciones)",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "4 Bloques visuales paso a paso con multímetro gráfico, esquema tocable y guía SMD.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                TechMonospaceBadge(
                                    text = "${(progressRatio * 100).toInt()}%",
                                    accentColor = EmeraldAccent,
                                    showCopyIcon = false
                                )
                            }

                            LinearProgressIndicator(
                                progress = { progressRatio },
                                modifier = Modifier.fillMaxWidth(),
                                color = EmeraldAccent,
                                trackColor = SlateBg
                            )

                            TappableGlossaryChipsRow(
                                acronyms = SchematicGlossaryData.coreQuickAcronyms,
                                onAcronymClick = openAcronymPopup,
                                headerLabel = "Siglas de esquemáticos (toca para definición):"
                            )
                        }
                    }
                }

                // 2. Interruptor "🌱 Modo Aprendiz / ⚡ Modo Técnico" + Selector Global de Equipo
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

                // 3. Selector limpio de vista para eliminar desorden de herramientas sueltas
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        academyTabs.forEach { (tabIdx, label) ->
                            FilterChip(
                                selected = activeViewTab == tabIdx,
                                onClick = { activeViewTab = tabIdx },
                                label = { Text(label, fontWeight = FontWeight.SemiBold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = if (tabIdx == 4) EmeraldAccent else CyanAccent,
                                    selectedLabelColor = SlateBg,
                                    containerColor = SlateCard,
                                    labelColor = TextSecondary
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("academy_section_tab_$tabIdx")
                            )
                        }
                    }
                }

                when (activeViewTab) {
                    0 -> {
                        if (equipmentMode == TechEquipmentMode.MULTIMETER_AND_CHARGER) {
                            item(key = "academy_basic_tools_protocol") {
                                BasicToolsThreePhaseProtocolCard(
                                    skillLevel = skillLevel,
                                    initiallyExpanded = false
                                )
                            }
                        }
                        items(modules, key = { it.id }) { module ->
                            val isCompleted = completedModules.contains(module.id)
                            val isExpanded = expandedMap[module.id] ?: false
                            VisualTutorModuleCard(
                                module = module,
                                skillLevel = skillLevel,
                                equipmentMode = equipmentMode,
                                isCompleted = isCompleted,
                                isExpanded = isExpanded,
                                checklistProgress = checklistProgress,
                                onToggleExpand = { expandedMap[module.id] = !isExpanded },
                                onToggleComplete = { onToggleModuleCompleted(module.id, !isCompleted) },
                                onToggleChecklistStep = onToggleChecklistStep,
                                onAcronymClick = openAcronymPopup,
                                onStartPractice = { onStartPractice(module, false) }
                            )
                        }
                    }

                    4 -> {
                        item(key = "smd_identifier_controls") {
                            SmdIdentifierHeaderControls(
                                selectedFilter = smdSelectedFilter,
                                onSelectFilter = { smdSelectedFilter = it },
                                useBlueBoard = smdUseBlueBoard,
                                onBoardColorChange = { smdUseBlueBoard = it },
                                soundEnabled = smdSoundEnabled,
                                onToggleSound = { smdSoundEnabled = !smdSoundEnabled }
                            )
                        }
                        val filteredParts = if (smdSelectedFilter == null) {
                            SmdIdentifierData.allParts
                        } else {
                            SmdIdentifierData.allParts.filter { it.id == smdSelectedFilter }
                        }
                        items(filteredParts, key = { "smd_part_${it.id.name}" }) { spec ->
                            val isDamaged = smdDamagedMap[spec.id] ?: false
                            SmdComponentInteractiveCard(
                                spec = spec,
                                useBlueBoard = smdUseBlueBoard,
                                isDamaged = isDamaged,
                                onStateChange = { damaged ->
                                    smdDamagedMap[spec.id] = damaged
                                    val shouldBeep = if (damaged) spec.damagedBeep else spec.healthyBeep
                                    if (smdSoundEnabled && shouldBeep) {
                                        playContinuityBeep()
                                    }
                                }
                            )
                        }
                    }

                    1 -> {
                        item {
                            InteractiveShortCircuitHuntCard()
                        }
                        item {
                            SmdPhysicalVsSymbolCard(initialComponent = SmdVisualType.MOSFET_SO8)
                        }
                    }

                    else -> {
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
                                    val toolFocus = if (equipmentMode == TechEquipmentMode.MULTIMETER_AND_CHARGER) {
                                        "con lecturas de multímetro estándar (20V DC, diodo, continuidad, 200 Ω) y cargador original (SIN pedir fuente de banco ni osciloscopio)"
                                    } else {
                                        "con lecturas de multímetro o fuente de laboratorio"
                                    }
                                    onStartPractice(
                                        AcademyModule(
                                            id = "custom_${topic.hashCode()}",
                                            code = "IA",
                                            title = topic,
                                            subtitle = "Práctica personalizada a demanda",
                                            durationLabel = "A medida",
                                            sections = emptyList(),
                                            keyRules = emptyList(),
                                            practiceTopicPrompt = "Tema personalizado elegido por el técnico: $topic. Plantea un caso práctico realista en mesa $toolFocus sobre este tema."
                                        ),
                                        false
                                    )
                                }
                            )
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
private fun VisualTutorModuleCard(
    module: AcademyModule,
    skillLevel: TechSkillLevel,
    equipmentMode: TechEquipmentMode,
    isCompleted: Boolean,
    isExpanded: Boolean,
    checklistProgress: Map<String, Boolean>,
    onToggleExpand: () -> Unit,
    onToggleComplete: () -> Unit,
    onToggleChecklistStep: (String, Boolean) -> Unit,
    onAcronymClick: (String) -> Unit,
    onStartPractice: () -> Unit
) {
    val tutorContent = remember(module.id) { AcademyTutorContentData.forModule(module.id) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            1.dp,
            when {
                isCompleted -> EmeraldAccent.copy(alpha = 0.65f)
                isExpanded -> CyanAccent.copy(alpha = 0.65f)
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
                    modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalDivider(color = SlateBorder)

                    // Los 4 Bloques Visuales Claros (Bloque 1 + Bloque 2 Canvas + Bloque 3 Multímetro Canvas & SMD + Bloque 4 Checklist)
                    TutorFourBlockSection(
                        content = tutorContent,
                        skillLevel = skillLevel,
                        checkedState = checklistProgress,
                        onToggleCheck = onToggleChecklistStep,
                        onAcronymClick = onAcronymClick,
                        showSmdVisualCard = true,
                        equipmentMode = equipmentMode
                    )

                    // Botón de Caso Práctico en Taller (Caché instantánea + Gemini Flash-Lite)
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
                        Text("🧪 Practicar Caso de Taller (${module.code})", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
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
        "Limpiar región Intel ME"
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
                text = "🤖 Tutor IA a Demanda (Gemini)",
                style = MaterialTheme.typography.titleSmall,
                color = AmberAccent,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Escribe cualquier integrado, circuito o falla puntual y la IA generará una clase guiada con mediciones clave.",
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
