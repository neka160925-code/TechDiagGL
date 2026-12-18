package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.model.DiagnosticReport
import com.example.model.TechNote
import com.example.model.WorkshopCase
import com.example.ui.components.TechMonospaceBadge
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
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryAndWorkshopScreen(
    historyReports: List<DiagnosticReport>,
    workshopCases: List<WorkshopCase>,
    techNotes: List<TechNote>,
    onOpenReport: (DiagnosticReport) -> Unit,
    onDeleteReport: (String) -> Unit,
    onClearHistory: () -> Unit,
    onSaveWorkshopCase: (String, String, String, String, String, String) -> Unit,
    onDeleteWorkshopCase: (String) -> Unit,
    onSaveTechNote: (motherboardModel: String, faultDescription: String, measuredVoltage: String, solutionApplied: String, photoUri: Uri?) -> Unit,
    onDeleteTechNote: (String) -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Bitácora Rápida, 1 = Historial IA, 2 = Memoria Taller
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showAddCaseDialog by remember { mutableStateOf(false) }
    var showAddNoteDialog by remember { mutableStateOf(false) }
    var previewPhotoPath by remember { mutableStateOf<String?>(null) }
    val clipboard = LocalClipboardManager.current

    val filteredHistory = remember(historyReports, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) historyReports
        else historyReports.filter {
            it.brand.lowercase().contains(q) ||
                it.model.lowercase().contains(q) ||
                it.motherboardRev.lowercase().contains(q) ||
                it.symptoms.lowercase().contains(q) ||
                it.rawText.lowercase().contains(q)
        }
    }

    val filteredCases = remember(workshopCases, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) workshopCases
        else workshopCases.filter {
            it.brand.lowercase().contains(q) ||
                it.model.lowercase().contains(q) ||
                it.motherboardRev.lowercase().contains(q) ||
                it.faultSummary.lowercase().contains(q) ||
                it.replacedComponent.lowercase().contains(q)
        }
    }

    val filteredNotes = remember(techNotes, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) techNotes
        else techNotes.filter {
            it.motherboardModel.lowercase().contains(q) ||
                it.title.lowercase().contains(q) ||
                it.faultDescription.lowercase().contains(q) ||
                it.measuredVoltage.lowercase().contains(q) ||
                it.solutionApplied.lowercase().contains(q) ||
                it.noteText.lowercase().contains(q)
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Bitácora Rápida e Historial Offline",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Guarda notas de reparación (modelo, falla, voltaje medido y solución) 100% offline en tu dispositivo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        label = { Text("Bitácora Rápida (${techNotes.size})") },
                        leadingIcon = { Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.testTag("tech_notes_subtab_chip"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AmberAccent,
                            selectedLabelColor = SlateBg,
                            containerColor = SlateCard,
                            labelColor = TextSecondary
                        )
                    )
                    FilterChip(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        label = { Text("Historial IA (${historyReports.size})") },
                        leadingIcon = { Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanAccent,
                            selectedLabelColor = SlateBg,
                            containerColor = SlateCard,
                            labelColor = TextSecondary
                        )
                    )
                    FilterChip(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        label = { Text("Memoria Taller (${workshopCases.size})") },
                        leadingIcon = { Icon(Icons.Default.Build, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldAccent,
                            selectedLabelColor = SlateBg,
                            containerColor = SlateCard,
                            labelColor = TextSecondary
                        )
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            if (selectedTab == 0) "Buscar por modelo, falla, voltaje o solución..."
                            else "Buscar por modelo, placa, falla o componente..."
                        )
                    },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = CyanAccent) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Limpiar", tint = TextSecondary)
                            }
                        }
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanAccent,
                        unfocusedBorderColor = SlateBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("history_workshop_search_input")
                )
            }

            when (selectedTab) {
                0 -> {
                    item {
                        QuickRepairLogInlineCard(
                            onSaveQuickNote = { model, fault, voltage, solution ->
                                onSaveTechNote(model, fault, voltage, solution, null)
                            },
                            onOpenWithPhoto = { showAddNoteDialog = true }
                        )
                    }

                    items(filteredNotes, key = { it.id }) { note ->
                        TechNoteCard(
                            note = note,
                            onCopyModel = { model ->
                                clipboard.setText(AnnotatedString(model))
                                onShowToast("Copiado: $model")
                            },
                            onPreviewPhoto = { path -> previewPhotoPath = path },
                            onDelete = { onDeleteTechNote(note.id) }
                        )
                    }

                    if (filteredNotes.isEmpty()) {
                        item {
                            EmptyVaultCard(
                                title = if (searchQuery.isBlank()) "Tu Bitácora Rápida está vacía" else "Sin coincidencias para \"$searchQuery\"",
                                body = "Usa el formulario superior para anotar modelo, falla, voltaje medido y solución aplicada. Se guarda localmente sin necesitar internet."
                            )
                        }
                    }
                }

                1 -> {
                    if (historyReports.isNotEmpty()) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = onClearHistory) {
                                    Text("Limpiar historial", color = CoralError)
                                }
                            }
                        }
                    }

                    items(filteredHistory, key = { it.id }) { report ->
                        HistoryReportCard(
                            report = report,
                            onClick = { onOpenReport(report) },
                            onDelete = { onDeleteReport(report.id) }
                        )
                    }

                    if (filteredHistory.isEmpty()) {
                        item {
                            EmptyVaultCard(
                                title = "Sin diagnósticos guardados",
                                body = "Cada diagnóstico generado con IA se guarda automáticamente aquí para consultarlo después sin internet."
                            )
                        }
                    }
                }

                else -> {
                    item {
                        Button(
                            onClick = { showAddCaseDialog = true },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldAccent,
                                contentColor = SlateBg
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Registrar Caso Real Resuelto", fontWeight = FontWeight.Bold)
                        }
                    }

                    items(filteredCases, key = { it.id }) { item ->
                        WorkshopCaseCard(
                            item = item,
                            onDelete = { onDeleteWorkshopCase(item.id) }
                        )
                    }

                    if (filteredCases.isEmpty()) {
                        item {
                            EmptyVaultCard(
                                title = "Memoria del taller vacía",
                                body = "Guarda soluciones exitosas desde cualquier diagnóstico o manualmente con el botón superior. La IA consultará estos casos antes de cada nuevo diagnóstico."
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddCaseDialog) {
        ManualWorkshopCaseDialog(
            onDismiss = { showAddCaseDialog = false },
            onSave = { brand, model, rev, fault, component, notes ->
                onSaveWorkshopCase(brand, model, rev, fault, component, notes)
                showAddCaseDialog = false
            }
        )
    }

    if (showAddNoteDialog) {
        TechNoteEditorDialog(
            onDismiss = { showAddNoteDialog = false },
            onSave = { boardModel, fault, voltage, solution, photoUri ->
                onSaveTechNote(boardModel, fault, voltage, solution, photoUri)
                showAddNoteDialog = false
            },
            onShowToast = onShowToast
        )
    }

    previewPhotoPath?.let { path ->
        Dialog(onDismissRequest = { previewPhotoPath = null }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SlateCard,
                border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Fotografía del Apunte",
                            style = MaterialTheme.typography.titleSmall,
                            color = CyanAccent,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = { previewPhotoPath = null }) {
                            Icon(Icons.Default.Close, contentDescription = "Cerrar vista previa", tint = TextPrimary)
                        }
                    }
                    AsyncImage(
                        model = File(path),
                        contentDescription = "Foto ampliada de la zona reparada",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 460.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryReportCard(
    report: DiagnosticReport,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val dateLabel = remember(report.timestamp) {
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(report.timestamp))
    }
    val title = listOf(report.brand, report.model).filter { it.isNotBlank() }
        .joinToString(" ").ifBlank { "Equipo sin modelo especificado" }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, SlateBorder),
        colors = CardDefaults.cardColors(containerColor = SlateCard)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = CyanAccent,
                        fontWeight = FontWeight.Bold
                    )
                    if (report.motherboardRev.isNotBlank()) {
                        TechMonospaceBadge(
                            text = report.motherboardRev,
                            accentColor = AmberAccent,
                            showCopyIcon = false
                        )
                    }
                }
                Text(
                    text = report.symptoms,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$dateLabel · Toca para abrir offline",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar diagnóstico", tint = CoralError)
            }
        }
    }
}

@Composable
private fun WorkshopCaseCard(
    item: WorkshopCase,
    onDelete: () -> Unit
) {
    val dateLabel = remember(item.timestamp) {
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(item.timestamp))
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.5f)),
        colors = CardDefaults.cardColors(containerColor = SlateCard)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = listOf(item.brand, item.model, item.motherboardRev)
                        .filter { it.isNotBlank() }
                        .joinToString(" · ")
                        .ifBlank { "Equipo de Taller" },
                    style = MaterialTheme.typography.titleSmall,
                    color = EmeraldAccent,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Falla: ${item.faultSummary}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary
                )
                Surface(
                    color = LabCodeBg,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "Solución real: ${item.replacedComponent}",
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldAccent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
                if (item.measurementNotes.isNotBlank()) {
                    Text(
                        text = "Notas: ${item.measurementNotes}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Text(text = "Registrado: $dateLabel", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar caso del taller", tint = CoralError)
            }
        }
    }
}

@Composable
private fun QuickRepairLogInlineCard(
    onSaveQuickNote: (model: String, fault: String, voltage: String, solution: String) -> Unit,
    onOpenWithPhoto: () -> Unit
) {
    var model by rememberSaveable { mutableStateOf("") }
    var fault by rememberSaveable { mutableStateOf("") }
    var measuredVoltage by rememberSaveable { mutableStateOf("") }
    var solution by rememberSaveable { mutableStateOf("") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.55f)),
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
                    text = "📝 Nueva Nota de Reparación (Offline)",
                    style = MaterialTheme.typography.titleSmall,
                    color = AmberAccent,
                    fontWeight = FontWeight.Bold
                )
                TextButton(
                    onClick = onOpenWithPhoto,
                    modifier = Modifier.testTag("add_tech_note_button")
                ) {
                    Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Con foto", color = CyanAccent)
                }
            }

            OutlinedTextField(
                value = model,
                onValueChange = { model = it },
                label = { Text("Modelo / Placa madre *") },
                placeholder = { Text("Ej. Lenovo IdeaPad 3 / NM-C121") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AmberAccent,
                    unfocusedBorderColor = SlateBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quick_note_model_input")
            )

            OutlinedTextField(
                value = fault,
                onValueChange = { fault = it },
                label = { Text("Falla presentada *") },
                placeholder = { Text("Ej. No enciende, consume 0.015A") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AmberAccent,
                    unfocusedBorderColor = SlateBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quick_note_fault_input")
            )

            OutlinedTextField(
                value = measuredVoltage,
                onValueChange = { measuredVoltage = it },
                label = { Text("Voltaje medido") },
                placeholder = { Text("Ej. 19V VIN OK · 3.3V ALW = 0V (corto)") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyanAccent,
                    unfocusedBorderColor = SlateBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quick_note_voltage_input")
            )

            OutlinedTextField(
                value = solution,
                onValueChange = { solution = it },
                label = { Text("Solución aplicada") },
                placeholder = { Text("Ej. Se reemplazó PC301 en corto y volvió 3.3V") },
                minLines = 2,
                maxLines = 3,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EmeraldAccent,
                    unfocusedBorderColor = SlateBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quick_note_solution_input")
            )

            Button(
                onClick = {
                    onSaveQuickNote(model, fault, measuredVoltage, solution)
                    model = ""
                    fault = ""
                    measuredVoltage = ""
                    solution = ""
                },
                enabled = model.isNotBlank() && (fault.isNotBlank() || solution.isNotBlank()),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("quick_note_save_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmberAccent,
                    contentColor = SlateBg
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Guardar en Bitácora Offline", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun TechNoteCard(
    note: TechNote,
    onCopyModel: (String) -> Unit,
    onPreviewPhoto: (String) -> Unit,
    onDelete: () -> Unit
) {
    val dateLabel = remember(note.timestamp) {
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(note.timestamp))
    }
    val hasStructuredFields = note.faultDescription.isNotBlank() ||
        note.measuredVoltage.isNotBlank() ||
        note.solutionApplied.isNotBlank()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.5f)),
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
                TechMonospaceBadge(
                    text = note.motherboardModel,
                    accentColor = AmberAccent,
                    onCopy = { onCopyModel(note.motherboardModel) }
                )
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar nota de reparación", tint = CoralError)
                }
            }

            if (hasStructuredFields) {
                if (note.faultDescription.isNotBlank()) {
                    Text(
                        text = "Falla: ${note.faultDescription}",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (note.measuredVoltage.isNotBlank()) {
                    TechMonospaceBadge(
                        text = "Voltaje: ${note.measuredVoltage}",
                        accentColor = CyanAccent,
                        onCopy = { onCopyModel(note.measuredVoltage) }
                    )
                }
                if (note.solutionApplied.isNotBlank()) {
                    Surface(
                        color = LabCodeBg,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "Solución: ${note.solutionApplied}",
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldAccent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
            } else {
                Text(
                    text = note.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = CyanAccent,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = note.noteText,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary
                )
            }

            val photoFile = remember(note.photoPath) {
                note.photoPath?.let { File(it) }?.takeIf { it.exists() }
            }
            if (photoFile != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onPreviewPhoto(photoFile.absolutePath) }
                ) {
                    AsyncImage(
                        model = photoFile,
                        contentDescription = "Fotografía técnica de ${note.motherboardModel}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Surface(
                        color = SlateBg.copy(alpha = 0.78f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, LabCodeBorder),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.ZoomIn, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(14.dp))
                            Text("Ampliar foto", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                        }
                    }
                }
            }

            Text(
                text = "Guardado: $dateLabel",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun EmptyVaultCard(title: String, body: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, SlateBorder),
        colors = CardDefaults.cardColors(containerColor = SlateCard)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Text(text = body, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}

@Composable
private fun ManualWorkshopCaseDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String) -> Unit
) {
    var brand by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var rev by remember { mutableStateOf("") }
    var fault by remember { mutableStateOf("") }
    var component by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateCard,
        titleContentColor = EmeraldAccent,
        textContentColor = TextPrimary,
        title = { Text("Registrar Caso Resuelto") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = brand, onValueChange = { brand = it }, label = { Text("Marca") }, singleLine = true)
                OutlinedTextField(value = model, onValueChange = { model = it }, label = { Text("Modelo") }, singleLine = true)
                OutlinedTextField(value = rev, onValueChange = { rev = it }, label = { Text("Placa / Rev") }, singleLine = true)
                OutlinedTextField(value = fault, onValueChange = { fault = it }, label = { Text("Falla presentada *") }, maxLines = 2)
                OutlinedTextField(value = component, onValueChange = { component = it }, label = { Text("Componente reemplazado / Solución *") }, maxLines = 2)
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Mediciones clave (opcional)") }, maxLines = 2)
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(brand, model, rev, fault, component, notes) },
                enabled = fault.isNotBlank() && component.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent, contentColor = SlateBg)
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = TextSecondary)
            }
        }
    )
}

@Composable
private fun TechNoteEditorDialog(
    onDismiss: () -> Unit,
    onSave: (motherboardModel: String, faultDescription: String, measuredVoltage: String, solutionApplied: String, photoUri: Uri?) -> Unit,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    var motherboardModel by remember { mutableStateOf("") }
    var faultDescription by remember { mutableStateOf("") }
    var measuredVoltage by remember { mutableStateOf("") }
    var solutionApplied by remember { mutableStateOf("") }
    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && pendingCameraUri != null) {
            selectedPhotoUri = pendingCameraUri
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val uri = createNoteTempPhotoUri(context)
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            onShowToast("Permiso de cámara denegado. Puedes elegir una foto desde Galería.")
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedPhotoUri = uri
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateCard,
        titleContentColor = AmberAccent,
        textContentColor = TextPrimary,
        title = { Text("Nota de Reparación con Foto") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = motherboardModel,
                    onValueChange = { motherboardModel = it },
                    label = { Text("Modelo / Placa Madre *") },
                    placeholder = { Text("Ej. NM-C121, LA-H321P, B450M") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_motherboard_input")
                )
                OutlinedTextField(
                    value = faultDescription,
                    onValueChange = { faultDescription = it },
                    label = { Text("Falla *") },
                    placeholder = { Text("Ej. No da video, corto en entrada") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = measuredVoltage,
                    onValueChange = { measuredVoltage = it },
                    label = { Text("Voltaje medido") },
                    placeholder = { Text("Ej. 19V VIN OK · 3.3V ALW = 0V") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = solutionApplied,
                    onValueChange = { solutionApplied = it },
                    label = { Text("Solución aplicada") },
                    placeholder = { Text("Componente cambiado, puente o reprogramación...") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_body_input")
                )

                Text(
                    text = "Foto de la zona reparada (opcional)",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyanAccent
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) {
                                val uri = createNoteTempPhotoUri(context)
                                pendingCameraUri = uri
                                takePictureLauncher.launch(uri)
                            } else {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.6f))
                    ) {
                        Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Cámara", color = CyanAccent)
                    }
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.6f))
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Galería", color = EmeraldAccent)
                    }
                }

                if (selectedPhotoUri != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(10.dp))
                    ) {
                        AsyncImage(
                            model = selectedPhotoUri,
                            contentDescription = "Vista previa de foto del apunte",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        IconButton(
                            onClick = { selectedPhotoUri = null },
                            modifier = Modifier.align(Alignment.TopEnd)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = SlateBg.copy(alpha = 0.85f)
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Quitar fotografía",
                                    tint = CoralError,
                                    modifier = Modifier.padding(4.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(motherboardModel, faultDescription, measuredVoltage, solutionApplied, selectedPhotoUri)
                },
                enabled = motherboardModel.isNotBlank() && (faultDescription.isNotBlank() || solutionApplied.isNotBlank()),
                colors = ButtonDefaults.buttonColors(containerColor = AmberAccent, contentColor = SlateBg),
                modifier = Modifier.testTag("save_tech_note_button")
            ) {
                Text("Guardar Nota", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = TextSecondary)
            }
        }
    )
}

private fun createNoteTempPhotoUri(context: Context): Uri {
    val dir = File(context.cacheDir, "photos").apply { mkdirs() }
    val file = File(dir, "tech_note_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}
