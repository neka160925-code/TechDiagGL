package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.webkit.WebView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.R
import com.example.data.TechnicalGlossaryData
import com.example.model.DiagnosticInput
import com.example.model.DiagnosticReport
import com.example.model.DiagnosticSection
import com.example.model.GroundingSource
import com.example.model.InterrogationMessage
import com.example.model.LabelScanSource
import com.example.model.ScannedDeviceInfo
import com.example.model.TechEquipmentMode
import com.example.model.TechSkillLevel
import com.example.ui.components.BasicToolsThreePhaseProtocolCard
import com.example.ui.components.CircularStepBadge
import com.example.ui.components.EquipmentModeSelectorBar
import com.example.ui.components.TechMonospaceBadge
import com.example.ui.components.TechnicalGlossaryAccordion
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
import com.example.ui.theme.SlateCardElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.DiagnosticUiState
import java.io.File

@Composable
fun DiagnosticLabScreen(
    input: DiagnosticInput,
    skillLevel: TechSkillLevel,
    equipmentMode: TechEquipmentMode,
    attachedImageUri: Uri?,
    uiState: DiagnosticUiState,
    workshopCasesCount: Int,
    interrogationMessages: List<InterrogationMessage>,
    interrogationStreamingText: String?,
    isInterrogating: Boolean,
    interrogationError: String?,
    workshopFeedback: String?,
    isScanningLabel: Boolean,
    lastScannedLabel: ScannedDeviceInfo? = null,
    isExportingPdf: Boolean,
    onSkillLevelChange: (TechSkillLevel) -> Unit,
    onEquipmentModeChange: (TechEquipmentMode) -> Unit,
    onOpenPowerAnalyzer: () -> Unit,
    onOpenIcFinder: () -> Unit,
    onOpenSchematicViewer: () -> Unit,
    onBrandChange: (String) -> Unit,
    onModelChange: (String) -> Unit,
    onMotherboardChange: (String) -> Unit,
    onSymptomsChange: (String) -> Unit,
    onFanChange: (String) -> Unit,
    onLedChange: (String) -> Unit,
    onPowerDrawChange: (String) -> Unit,
    onWebSearchToggle: (Boolean) -> Unit,
    onImageSelected: (Uri?) -> Unit,
    onClearImage: () -> Unit,
    onScanModelLabel: (Uri) -> Unit,
    onDismissScannedLabel: () -> Unit = {},
    onExportPdf: (DiagnosticReport) -> Unit,
    onRunDiagnosis: () -> Unit,
    onSendInterrogation: (String) -> Unit,
    onSaveWorkshopCase: (String, String, String, String, String, String) -> Unit,
    onShowToast: (String) -> Unit,
    onClearFeedback: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var showLabelScannerDialog by remember { mutableStateOf(false) }
    var showSaveCaseDialog by remember { mutableStateOf(false) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && pendingCameraUri != null) {
            onImageSelected(pendingCameraUri)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val uri = createTempPhotoUri(context)
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            onShowToast("Permiso de cámara denegado. Puedes usar Galería sin permisos.")
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onImageSelected(uri)
    }

    LaunchedEffect(workshopFeedback) {
        if (!workshopFeedback.isNullOrBlank()) {
            onShowToast(workshopFeedback)
            onClearFeedback()
        }
    }

    val expandedSections = remember { mutableStateMapOf(1 to true, 2 to true, 3 to true) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                LabHeroHeader(workshopCasesCount = workshopCasesCount)
            }

            item {
                GlobalSkillLevelSelectorCard(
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
                item(key = "diag_basic_tools_protocol") {
                    BasicToolsThreePhaseProtocolCard(
                        skillLevel = skillLevel,
                        initiallyExpanded = false
                    )
                }
            }

            item {
                DiagnosticInputCard(
                    input = input,
                    equipmentMode = equipmentMode,
                    attachedImageUri = attachedImageUri,
                    isLoading = uiState is DiagnosticUiState.Loading || uiState is DiagnosticUiState.Streaming,
                    isScanningLabel = isScanningLabel,
                    lastScannedLabel = lastScannedLabel,
                    onDismissScannedLabel = onDismissScannedLabel,
                    onOpenPowerAnalyzer = onOpenPowerAnalyzer,
                    onOpenIcFinder = onOpenIcFinder,
                    onOpenSchematicViewer = onOpenSchematicViewer,
                    onSearchSchematicPdf = {
                        val boardQuery = input.motherboardRev.trim()
                            .ifBlank { "${input.brand.trim()} ${input.model.trim()}".trim() }
                        if (boardQuery.isBlank()) {
                            onShowToast("Ingresa o escanea primero el código de placa madre (ej. LA-K051P).")
                        } else {
                            val searchUrl = "https://www.google.com/search?q=" +
                                Uri.encode("$boardQuery schematic boardview pdf")
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(searchUrl)))
                            }.onFailure {
                                onShowToast("No se pudo abrir el navegador para buscar el esquema PDF.")
                            }
                        }
                    },
                    onBrandChange = onBrandChange,
                    onModelChange = onModelChange,
                    onMotherboardChange = onMotherboardChange,
                    onSymptomsChange = onSymptomsChange,
                    onFanChange = onFanChange,
                    onLedChange = onLedChange,
                    onPowerDrawChange = onPowerDrawChange,
                    onWebSearchToggle = onWebSearchToggle,
                    onScanLabelClick = {
                        showLabelScannerDialog = true
                    },
                    onOpenCamera = {
                        val hasPermission = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasPermission) {
                            val uri = createTempPhotoUri(context)
                            pendingCameraUri = uri
                            takePictureLauncher.launch(uri)
                        } else {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    onOpenGallery = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onClearImage = onClearImage,
                    onRunDiagnosis = onRunDiagnosis
                )
            }

            when (uiState) {
                is DiagnosticUiState.Idle -> {
                    item {
                        EmptyDiagnosticTipCard()
                    }
                }

                is DiagnosticUiState.Loading -> {
                    item {
                        LoadingDiagnosticCard(useWebSearch = input.useWebSearch)
                    }
                }

                is DiagnosticUiState.Error -> {
                    item {
                        ErrorDiagnosticCard(message = uiState.message)
                    }
                }

                is DiagnosticUiState.Streaming -> {
                    val mainSections = uiState.update.sections.filter { it.index in 1..6 }
                    val aiGlossarySection = uiState.update.sections.firstOrNull { it.index == 7 }?.content
                    item {
                        StreamingBanner(
                            modelUsed = uiState.update.modelUsed,
                            usedWebSearch = uiState.update.usedWebSearch
                        )
                    }
                    items(mainSections, key = { it.index }) { section ->
                        DiagnosticSectionCard(
                            section = section,
                            expanded = expandedSections[section.index] ?: true,
                            onToggleExpand = {
                                expandedSections[section.index] = !(expandedSections[section.index] ?: true)
                            },
                            onCopy = {
                                clipboard.setText(AnnotatedString("${section.title}\n\n${section.content}"))
                                onShowToast("Sección ${section.index} copiada al portapapeles")
                            },
                            onCopyValue = { value, toast ->
                                clipboard.setText(AnnotatedString(value))
                                onShowToast(toast)
                            }
                        )
                    }
                    val streamGlossary = TechnicalGlossaryData.parseAndMergeGlossary(
                        aiSectionText = aiGlossarySection,
                        fullDiagnosisText = uiState.update.rawText
                    )
                    if (streamGlossary.isNotEmpty()) {
                        item {
                            TechnicalGlossaryAccordion(entries = streamGlossary)
                        }
                    }
                }

                is DiagnosticUiState.Success -> {
                    val report = uiState.report
                    val mainSections = report.sections.filter { it.index in 1..6 }
                    val aiGlossarySection = report.sections.firstOrNull { it.index == 7 }?.content
                    item {
                        ReportSummaryHeader(
                            report = report,
                            onExpandAll = {
                                mainSections.forEach { expandedSections[it.index] = true }
                            },
                            onCollapseAll = {
                                mainSections.forEach { expandedSections[it.index] = it.index == 1 }
                            },
                            onCopyAll = {
                                clipboard.setText(AnnotatedString(report.rawText))
                                onShowToast("Diagnóstico completo copiado")
                            }
                        )
                    }

                    items(mainSections, key = { it.index }) { section ->
                        DiagnosticSectionCard(
                            section = section,
                            expanded = expandedSections[section.index] ?: (section.index == 1),
                            onToggleExpand = {
                                expandedSections[section.index] =
                                    !(expandedSections[section.index] ?: (section.index == 1))
                            },
                            onCopy = {
                                clipboard.setText(AnnotatedString("${section.title}\n\n${section.content}"))
                                onShowToast("Sección ${section.index} copiada al portapapeles")
                            },
                            onCopyValue = { value, toast ->
                                clipboard.setText(AnnotatedString(value))
                                onShowToast(toast)
                            }
                        )
                    }

                    item(key = "diagnostic_glossary") {
                        val glossaryEntries = remember(report.id, report.rawText) {
                            TechnicalGlossaryData.parseAndMergeGlossary(
                                aiSectionText = aiGlossarySection,
                                fullDiagnosisText = report.rawText
                            )
                        }
                        if (glossaryEntries.isNotEmpty()) {
                            TechnicalGlossaryAccordion(
                                entries = glossaryEntries,
                                initiallyExpanded = skillLevel == TechSkillLevel.APPRENTICE
                            )
                        }
                    }

                    if (report.sources.isNotEmpty() || !report.searchSuggestionsHtml.isNullOrBlank()) {
                        item {
                            GroundingSourcesCard(
                                sources = report.sources,
                                renderedHtml = report.searchSuggestionsHtml,
                                onOpenUrl = { url ->
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                    }.onFailure {
                                        onShowToast("No se pudo abrir el enlace")
                                    }
                                }
                            )
                        }
                    }

                    item {
                        OutlinedButton(
                            onClick = { onExportPdf(report) },
                            enabled = !isExportingPdf,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("export_pdf_button"),
                            border = BorderStroke(1.dp, CyanAccent),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CyanAccent),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            if (isExportingPdf) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = CyanAccent,
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("Generando PDF...")
                            } else {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "📄 Generar Informe PDF",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    item {
                        Button(
                            onClick = { showSaveCaseDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("save_workshop_solution_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldAccent,
                                contentColor = SlateBg
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "✅ Guardar Solución Real del Taller",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    item {
                        InterrogationChatCard(
                            messages = interrogationMessages,
                            streamingText = interrogationStreamingText,
                            isBusy = isInterrogating,
                            errorMessage = interrogationError,
                            onSendMessage = onSendInterrogation,
                            onCopyValue = { value, toast ->
                                clipboard.setText(AnnotatedString(value))
                                onShowToast(toast)
                            }
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    if (showLabelScannerDialog) {
        ModelLabelScannerDialog(
            onImageReady = { uri ->
                showLabelScannerDialog = false
                onScanModelLabel(uri)
            },
            onDismiss = { showLabelScannerDialog = false },
            onShowToast = onShowToast
        )
    }

    if (showSaveCaseDialog && uiState is DiagnosticUiState.Success) {
        SaveWorkshopCaseDialog(
            report = uiState.report,
            onDismiss = { showSaveCaseDialog = false },
            onConfirm = { brand, model, rev, fault, component, notes ->
                onSaveWorkshopCase(brand, model, rev, fault, component, notes)
                showSaveCaseDialog = false
            }
        )
    }
}

@Composable
private fun LabHeroHeader(workshopCasesCount: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, SlateBorder),
        colors = CardDefaults.cardColors(containerColor = SlateCard)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_lab_workbench_1796762482119),
                contentDescription = "Mesa de laboratorio electrónico TechDiagGL",
                contentScale = ContentScale.Crop,
                alpha = 0.28f,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                SlateBg.copy(alpha = 0.94f),
                                SlateCard.copy(alpha = 0.72f)
                            )
                        )
                    )
            )
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TechMonospaceBadge(
                        text = "LABORATORIO IA",
                        accentColor = CyanAccent,
                        showCopyIcon = false
                    )
                    TechMonospaceBadge(
                        text = "MEMORIA TALLER: $workshopCasesCount CASOS",
                        accentColor = EmeraldAccent,
                        showCopyIcon = false
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "TechDiagGL · Diagnóstico de Precisión",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Análisis multimodal de placa, BSOD y etapas de energía con protocolo de mesa en 6 bloques e interrogatorio guiado.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun GlobalSkillLevelSelectorCard(
    skillLevel: TechSkillLevel,
    onSkillLevelChange: (TechSkillLevel) -> Unit
) {
    val activeAccent = if (skillLevel == TechSkillLevel.APPRENTICE) EmeraldAccent else AmberAccent
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, activeAccent.copy(alpha = 0.5f)),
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
                Text(
                    text = "Nivel Técnico Adaptativo",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                TechMonospaceBadge(
                    text = skillLevel.badgeText,
                    accentColor = activeAccent,
                    showCopyIcon = false
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    TechSkillLevel.APPRENTICE to "skill_level_apprentice",
                    TechSkillLevel.EXPERT to "skill_level_expert"
                ).forEach { (level, tag) ->
                    val selected = skillLevel == level
                    val btnAccent = if (level == TechSkillLevel.APPRENTICE) EmeraldAccent else AmberAccent
                    OutlinedButton(
                        onClick = { onSkillLevelChange(level) },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) btnAccent else SlateBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (selected) btnAccent.copy(alpha = 0.2f) else LabCodeBg,
                            contentColor = if (selected) btnAccent else TextSecondary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag(tag)
                    ) {
                        Text(
                            text = level.shortLabel,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }

            Text(
                text = skillLevel.summaryHint,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DiagnosticInputCard(
    input: DiagnosticInput,
    equipmentMode: TechEquipmentMode,
    attachedImageUri: Uri?,
    isLoading: Boolean,
    isScanningLabel: Boolean,
    lastScannedLabel: ScannedDeviceInfo?,
    onDismissScannedLabel: () -> Unit,
    onOpenPowerAnalyzer: () -> Unit,
    onOpenIcFinder: () -> Unit,
    onOpenSchematicViewer: () -> Unit,
    onSearchSchematicPdf: () -> Unit,
    onBrandChange: (String) -> Unit,
    onModelChange: (String) -> Unit,
    onMotherboardChange: (String) -> Unit,
    onSymptomsChange: (String) -> Unit,
    onFanChange: (String) -> Unit,
    onLedChange: (String) -> Unit,
    onPowerDrawChange: (String) -> Unit,
    onWebSearchToggle: (Boolean) -> Unit,
    onScanLabelClick: () -> Unit,
    onOpenCamera: () -> Unit,
    onOpenGallery: () -> Unit,
    onClearImage: () -> Unit,
    onRunDiagnosis: () -> Unit
) {
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CyanAccent,
        unfocusedBorderColor = SlateBorder,
        focusedLabelColor = CyanAccent,
        unfocusedLabelColor = TextSecondary,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        cursorColor = CyanAccent
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, SlateBorder),
        colors = CardDefaults.cardColors(containerColor = SlateCard)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Datos del Equipo en Mesa",
                    style = MaterialTheme.typography.titleMedium,
                    color = CyanAccent
                )
                OutlinedButton(
                    onClick = onScanLabelClick,
                    enabled = !isScanningLabel,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = LabCodeBg,
                        contentColor = CyanAccent
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("scan_model_camera_button")
                ) {
                    if (isScanningLabel) {
                        CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = CyanAccent)
                        Spacer(Modifier.width(6.dp))
                        Text("Analizando...", style = MaterialTheme.typography.labelSmall)
                    } else {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = "Escanear etiqueta de modelo con cámara", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Escanear Modelo", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }

            AnimatedVisibility(visible = isScanningLabel) {
                Surface(
                    color = LabCodeBg,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "🔎 Leyendo etiqueta / serigrafía con Gemini Vision (respaldo ML Kit)...",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanAccent,
                            fontWeight = FontWeight.SemiBold
                        )
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = CyanAccent,
                            trackColor = SlateBorder
                        )
                    }
                }
            }

            AnimatedVisibility(visible = !isScanningLabel && lastScannedLabel != null && lastScannedLabel.hasAnyField()) {
                lastScannedLabel?.let { info ->
                    val isVision = info.source == LabelScanSource.GEMINI_VISION
                    val accent = if (isVision) EmeraldAccent else AmberAccent
                    Surface(
                        color = LabCodeBg,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("scanned_label_result_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isVision) {
                                        "✨ Detectado con Gemini Vision"
                                    } else {
                                        "📡 Modo Offline · ML Kit OCR"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(
                                    onClick = onDismissScannedLabel,
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Ocultar resumen de etiqueta escaneada",
                                        tint = TextSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (info.brand.isNotBlank()) {
                                    TechMonospaceBadge(
                                        text = "Marca: ${info.brand}",
                                        accentColor = CyanAccent,
                                        showCopyIcon = false
                                    )
                                }
                                if (info.model.isNotBlank()) {
                                    TechMonospaceBadge(
                                        text = "Modelo: ${info.model}",
                                        accentColor = EmeraldAccent,
                                        showCopyIcon = false
                                    )
                                }
                                if (info.motherboardRev.isNotBlank()) {
                                    TechMonospaceBadge(
                                        text = "Placa: ${info.motherboardRev}",
                                        accentColor = AmberAccent,
                                        showCopyIcon = false
                                    )
                                }
                                if (info.chargerVoltage.isNotBlank()) {
                                    TechMonospaceBadge(
                                        text = "⚡ Cargador: ${info.chargerVoltage}",
                                        accentColor = EmeraldAccent,
                                        showCopyIcon = false
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = input.brand,
                    onValueChange = onBrandChange,
                    label = { Text("Marca") },
                    placeholder = { Text("Lenovo / HP / Dell") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("brand_input")
                )
                OutlinedTextField(
                    value = input.model,
                    onValueChange = onModelChange,
                    label = { Text("Modelo exacto") },
                    placeholder = { Text("IdeaPad 3 15ALC6") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("model_input")
                )
            }

            val isBasicToolsMode = equipmentMode == TechEquipmentMode.MULTIMETER_AND_CHARGER

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = input.motherboardRev,
                    onValueChange = onMotherboardChange,
                    label = { Text("Placa / Rev (opcional)") },
                    placeholder = { Text("NM-D471 Rev 1.0") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("motherboard_rev_input")
                )
                OutlinedButton(
                    onClick = onSearchSchematicPdf,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.75f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = LabCodeBg,
                        contentColor = AmberAccent
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .testTag("search_schematic_pdf_button")
                ) {
                    Text(
                        text = "🔎 Buscar\nEsquema PDF",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (!isBasicToolsMode) {
                OutlinedTextField(
                    value = input.labPowerDrawMa,
                    onValueChange = onPowerDrawChange,
                    label = { Text("Consumo en Fuente Lab (mA / A)") },
                    placeholder = { Text("18 mA -> 320 mA") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Quick shortcuts adapted to selected equipment mode
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isBasicToolsMode) {
                    TechMonospaceBadge(
                        text = "🧰 MODO MULTÍMETRO + CARGADOR",
                        accentColor = CyanAccent,
                        showCopyIcon = false
                    )
                } else {
                    AssistChip(
                        onClick = onOpenPowerAnalyzer,
                        label = { Text("⚡ Analizar consumo mA", style = MaterialTheme.typography.labelSmall) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = LabCodeBg,
                            labelColor = CyanAccent
                        ),
                        modifier = Modifier.testTag("shortcut_power_analyzer_chip")
                    )
                }
                AssistChip(
                    onClick = onOpenSchematicViewer,
                    label = { Text("📐 Visor Esquemas PDF", style = MaterialTheme.typography.labelSmall) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = LabCodeBg,
                        labelColor = EmeraldAccent
                    ),
                    modifier = Modifier.testTag("shortcut_schematic_viewer_chip")
                )
                AssistChip(
                    onClick = onOpenIcFinder,
                    label = { Text("🔍 Buscador de ICs y Reemplazos", style = MaterialTheme.typography.labelSmall) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = LabCodeBg,
                        labelColor = AmberAccent
                    ),
                    modifier = Modifier.testTag("shortcut_ic_finder_chip")
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = input.fanBehavior,
                    onValueChange = onFanChange,
                    label = { Text("Ventiladores") },
                    placeholder = { Text("Gira 3s y apaga") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = input.ledBehavior,
                    onValueChange = onLedChange,
                    label = { Text("LEDs / Pitidos") },
                    placeholder = { Text("2 ámbar + 3 blanco") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = input.symptoms,
                onValueChange = onSymptomsChange,
                label = { Text("Síntomas detallados y pruebas previas") },
                placeholder = {
                    Text(
                        if (isBasicToolsMode) {
                            "Ej: No enciende, llegan 19V al jack pero 0V en bobinas 3.3V/5V, sin pitido de corto en 200 Ω..."
                        } else {
                            "Ej: No da video al encender, consumo fijo en 0.38A, RAM probada, enciende Caps Lock..."
                        }
                    )
                },
                minLines = 3,
                maxLines = 6,
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("symptoms_input")
            )

            // Captura multimodal: Cámara o Galería
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenCamera,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("camera_button"),
                    border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CyanAccent)
                ) {
                    Icon(Icons.Default.AddAPhoto, contentDescription = "Tomar foto con cámara", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Cámara", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onOpenGallery,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("gallery_button"),
                    border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldAccent)
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = "Adjuntar foto de galería", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Galería", maxLines = 1)
                }
            }

            if (attachedImageUri != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, CyanAccent.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                ) {
                    AsyncImage(
                        model = attachedImageUri,
                        contentDescription = "Imagen adjunta para diagnóstico",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    IconButton(
                        onClick = onClearImage,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(36.dp)
                            .background(SlateBg.copy(alpha = 0.85f), CircleShape)
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Quitar fotografía",
                            tint = CoralError,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Interruptor compacto opcional de Búsqueda Web (Ahorro de cuota gratuita)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onWebSearchToggle(!input.useWebSearch) },
                color = SlateBg.copy(alpha = 0.65f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    1.dp,
                    if (input.useWebSearch) AmberAccent.copy(alpha = 0.7f) else SlateBorder
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Public,
                            contentDescription = null,
                            tint = if (input.useWebSearch) AmberAccent else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "🌐 Investigar en Web (casos raros)",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (input.useWebSearch) AmberAccent else TextPrimary
                            )
                            Text(
                                text = if (input.useWebSearch) {
                                    "Activo: consulta fallas reportadas por modelo/placa en Google Search."
                                } else {
                                    "Desactivado (ahorro de cuota gratuita con IA estándar)."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                    Switch(
                        checked = input.useWebSearch,
                        onCheckedChange = onWebSearchToggle,
                        modifier = Modifier.testTag("web_search_switch"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = SlateBg,
                            checkedTrackColor = AmberAccent,
                            uncheckedThumbColor = TextSecondary,
                            uncheckedTrackColor = SlateCardElevated
                        )
                    )
                }
            }

            Button(
                onClick = onRunDiagnosis,
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("run_diagnosis_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyanAccent,
                    contentColor = SlateBg
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = SlateBg,
                        strokeWidth = 2.5.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("Analizando en laboratorio...", fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Ejecutar Diagnóstico IA", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun EmptyDiagnosticTipCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, SlateBorder),
        colors = CardDefaults.cardColors(containerColor = SlateCard.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(Icons.Default.Psychology, contentDescription = null, tint = CyanAccent)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Protocolo listo en mesa",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Text(
                    text = "Ingresa marca, modelo, comportamiento de LEDs o consumo en mA. También puedes fotografiar una placa madre, pantalla azul o error de BIOS. Si ya guardaste reparaciones exitosas en el taller, la IA las usará automáticamente.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun LoadingDiagnosticCard(useWebSearch: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.5f)),
        colors = CardDefaults.cardColors(containerColor = SlateCard)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = CyanAccent,
                trackColor = SlateBg
            )
            Text(
                text = if (useWebSearch) {
                    "Investigando modelo/placa en la web y generando protocolo en 6 etapas..."
                } else {
                    "Analizando síntomas, casos previos del taller y generando protocolo en 6 etapas..."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )
        }
    }
}

@Composable
private fun ErrorDiagnosticCard(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CoralError.copy(alpha = 0.7f)),
        colors = CardDefaults.cardColors(containerColor = CoralError.copy(alpha = 0.12f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(Icons.Default.Warning, contentDescription = "Error", tint = CoralError)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "No se pudo completar el diagnóstico",
                        style = MaterialTheme.typography.titleSmall,
                        color = CoralError
                    )
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                }
            }
            com.example.ui.components.ApiKeyActionIfNeeded(errorMessage = message)
        }
    }
}

@Composable
private fun StreamingBanner(modelUsed: String, usedWebSearch: Boolean) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = CyanAccent.copy(alpha = 0.12f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = CyanAccent)
            Text(
                text = "Recibiendo diagnóstico ($modelUsed${if (usedWebSearch) " · Web" else ""})...",
                style = MaterialTheme.typography.labelMedium,
                color = CyanAccent
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReportSummaryHeader(
    report: DiagnosticReport,
    onExpandAll: () -> Unit,
    onCollapseAll: () -> Unit,
    onCopyAll: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.5f)),
        colors = CardDefaults.cardColors(containerColor = SlateCardElevated)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = listOf(report.brand, report.model).filter { it.isNotBlank() }
                            .joinToString(" ").ifBlank { "Informe Técnico de Laboratorio" },
                        style = MaterialTheme.typography.titleMedium,
                        color = EmeraldAccent
                    )
                    Text(
                        text = "Modelo IA: ${report.modelUsed.ifBlank { "Estándar" }}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
                IconButton(
                    onClick = onCopyAll,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        Icons.Default.ContentCopy,
                        contentDescription = "Copiar diagnóstico completo",
                        tint = CyanAccent
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (report.usedWebSearch) {
                    AssistChip(
                        onClick = {},
                        label = { Text("Investigación Web Activa") },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = AmberAccent.copy(alpha = 0.16f),
                            labelColor = AmberAccent
                        )
                    )
                }
                if (report.usedWorkshopCasesCount > 0) {
                    AssistChip(
                        onClick = {},
                        label = { Text("Basado en ${report.usedWorkshopCasesCount} caso(s) del taller") },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = EmeraldAccent.copy(alpha = 0.16f),
                            labelColor = EmeraldAccent
                        )
                    )
                }
                TextButton(onClick = onExpandAll) {
                    Text("Expandir todo", color = CyanAccent)
                }
                TextButton(onClick = onCollapseAll) {
                    Text("Colapsar", color = TextSecondary)
                }
            }
        }
    }
}

@Composable
private fun DiagnosticSectionCard(
    section: DiagnosticSection,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onCopy: () -> Unit,
    onCopyValue: (String, String) -> Unit
) {
    val accentColor = when (section.index) {
        1 -> CyanAccent
        2 -> EmeraldAccent
        3 -> AmberAccent
        4 -> CyanAccent
        5 -> EmeraldAccent
        else -> Color(0xFFA78BFA)
    }

    val icon = when (section.index) {
        1 -> Icons.Default.Memory
        2 -> Icons.Default.Build
        3 -> Icons.Default.Bolt
        4 -> Icons.Default.AutoAwesome
        5 -> Icons.Default.Terminal
        else -> Icons.Default.Forum
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (expanded) accentColor.copy(alpha = 0.55f) else SlateBorder),
        colors = CardDefaults.cardColors(containerColor = SlateCard)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularStepBadge(
                        number = section.index,
                        accentColor = accentColor
                    )
                    Surface(
                        color = LabCodeBg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, LabCodeBorder)
                    ) {
                        Icon(
                            icon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier
                                .padding(7.dp)
                                .size(18.dp)
                        )
                    }
                    Text(
                        text = section.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            Icons.Default.ContentCopy,
                            contentDescription = "Copiar ${section.title}",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (expanded) "Contraer sección" else "Expandir sección",
                        tint = accentColor
                    )
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp)) {
                    HorizontalDivider(color = SlateBorder)
                    Spacer(Modifier.height(10.dp))
                    if (section.content.isBlank()) {
                        Text(
                            text = "Generando detalles técnicos...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    } else {
                        TechnicalRichContent(
                            text = section.content,
                            accentColor = accentColor,
                            showProbabilityBars = (section.index == 1),
                            showQuickCopyTokens = true,
                            onCopyText = onCopyValue
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GroundingSourcesCard(
    sources: List<GroundingSource>,
    renderedHtml: String?,
    onOpenUrl: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.5f)),
        colors = CardDefaults.cardColors(containerColor = SlateCard)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Public, contentDescription = null, tint = AmberAccent)
                Text(
                    text = "Fuentes Técnicas Web Consultadas",
                    style = MaterialTheme.typography.titleSmall,
                    color = AmberAccent
                )
            }

            if (sources.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    sources.forEach { src ->
                        AssistChip(
                            onClick = { onOpenUrl(src.uri) },
                            label = {
                                Text(
                                    text = src.title,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            trailingIcon = {
                                Icon(
                                    Icons.Default.OpenInNew,
                                    contentDescription = "Abrir fuente",
                                    modifier = Modifier.size(14.dp)
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = SlateBg,
                                labelColor = CyanAccent,
                                trailingIconContentColor = CyanAccent
                            )
                        )
                    }
                }
            }

            if (!renderedHtml.isNullOrBlank()) {
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            setBackgroundColor(android.graphics.Color.TRANSPARENT)
                            settings.javaScriptEnabled = false
                            loadDataWithBaseURL(null, renderedHtml, "text/html", "UTF-8", null)
                        }
                    },
                    update = { webView ->
                        webView.loadDataWithBaseURL(null, renderedHtml, "text/html", "UTF-8", null)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp, max = 140.dp)
                )
            }
        }
    }
}

@Composable
private fun InterrogationChatCard(
    messages: List<InterrogationMessage>,
    streamingText: String?,
    isBusy: Boolean,
    errorMessage: String?,
    onSendMessage: (String) -> Unit,
    onCopyValue: (String, String) -> Unit
) {
    var draft by rememberSaveable { mutableStateOf("") }
    val quickPrompts = listOf(
        "Tengo 19V en entrada pero 0V en 3.3V/5V ALW",
        "Consumo fijo en 0.35A sin video al encender",
        "La fuente marca corto inmediato al conectar 19V",
        "Bobina VCore sin voltaje aunque giran ventiladores"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.55f)),
        colors = CardDefaults.cardColors(containerColor = SlateCard)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Forum, contentDescription = null, tint = CyanAccent)
                Column {
                    Text(
                        text = "Modo Interrogatorio Técnico Interactivo",
                        style = MaterialTheme.typography.titleMedium,
                        color = CyanAccent
                    )
                    Text(
                        text = "Reporta mediciones de bobinas, consumo en mA o temperatura para descartar etapas hasta el componente exacto.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickPrompts.forEach { preset ->
                    AssistChip(
                        onClick = { if (!isBusy) onSendMessage(preset) },
                        label = { Text(preset, style = MaterialTheme.typography.bodySmall) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = LabCodeBg,
                            labelColor = TextPrimary
                        )
                    )
                }
            }

            messages.forEach { msg ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = if (msg.isUser) CyanAccent.copy(alpha = 0.12f) else LabCodeBg,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        1.dp,
                        if (msg.isUser) CyanAccent.copy(alpha = 0.4f) else LabCodeBorder
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = if (msg.isUser) "TÚ (Medición en mesa)" else "TECHDIAG MENTOR IA",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (msg.isUser) CyanAccent else EmeraldAccent
                        )
                        Spacer(Modifier.height(4.dp))
                        if (msg.isUser) {
                            Text(
                                text = formatTechnicalAnnotatedString(msg.text),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                        } else {
                            TechnicalRichContent(
                                text = msg.text,
                                accentColor = EmeraldAccent,
                                showProbabilityBars = false,
                                showQuickCopyTokens = true,
                                onCopyText = onCopyValue
                            )
                        }
                    }
                }
            }

            if (streamingText != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = LabCodeBg,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "TECHDIAG MENTOR IA (analizando medición...)",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldAccent
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = formatTechnicalAnnotatedString(streamingText.ifBlank { "Evaluando etapa..." }),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                    }
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                com.example.ui.components.ApiKeyErrorBanner(message = errorMessage)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Ej: PL301 marca 3.3V, PL401 0V y 0.020A...") },
                    singleLine = false,
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanAccent,
                        unfocusedBorderColor = SlateBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("interrogation_input")
                )
                IconButton(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onSendMessage(draft)
                            draft = ""
                        }
                    },
                    enabled = !isBusy && draft.isNotBlank(),
                    modifier = Modifier
                        .size(50.dp)
                        .background(
                            color = if (!isBusy && draft.isNotBlank()) CyanAccent else SlateBorder,
                            shape = CircleShape
                        )
                        .testTag("interrogation_send_button")
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Enviar medición al interrogatorio",
                        tint = SlateBg
                    )
                }
            }
        }
    }
}

@Composable
private fun SaveWorkshopCaseDialog(
    report: DiagnosticReport,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, String, String) -> Unit
) {
    var brand by remember { mutableStateOf(report.brand) }
    var model by remember { mutableStateOf(report.model) }
    var rev by remember { mutableStateOf(report.motherboardRev) }
    var fault by remember { mutableStateOf(report.symptoms) }
    var component by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateCard,
        titleContentColor = EmeraldAccent,
        textContentColor = TextPrimary,
        title = { Text("Guardar Solución Real del Taller") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Este caso alimentará la memoria local para futuros diagnósticos de la IA.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                OutlinedTextField(
                    value = brand,
                    onValueChange = { brand = it },
                    label = { Text("Marca") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = model,
                    onValueChange = { model = it },
                    label = { Text("Modelo") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = rev,
                    onValueChange = { rev = it },
                    label = { Text("Placa / Revisión") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = fault,
                    onValueChange = { fault = it },
                    label = { Text("Falla presentada") },
                    maxLines = 2
                )
                OutlinedTextField(
                    value = component,
                    onValueChange = { component = it },
                    label = { Text("Componente reemplazado / Solución *") },
                    placeholder = { Text("Ej: PC4402 en corto en VIN + flash BIOS") },
                    maxLines = 2
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Mediciones clave (opcional)") },
                    placeholder = { Text("Ej: 19V en CLR caía a 0.8V por capacitor") },
                    maxLines = 2
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(brand, model, rev, fault, component, notes) },
                enabled = component.isNotBlank() && fault.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent, contentColor = SlateBg)
            ) {
                Text("Guardar Caso")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = TextSecondary)
            }
        }
    )
}

private fun createTempPhotoUri(context: android.content.Context): Uri {
    val dir = File(context.cacheDir, "photos").apply { mkdirs() }
    val photoFile = File(dir, "diag_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        photoFile
    )
}
