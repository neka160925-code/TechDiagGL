package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.DiagnosticReport
import com.example.model.WorkshopCase
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CoralError
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.SlateBg
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryAndWorkshopScreen(
    historyReports: List<DiagnosticReport>,
    workshopCases: List<WorkshopCase>,
    onOpenReport: (DiagnosticReport) -> Unit,
    onDeleteReport: (String) -> Unit,
    onClearHistory: () -> Unit,
    onSaveWorkshopCase: (String, String, String, String, String, String) -> Unit,
    onDeleteWorkshopCase: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showAddCaseDialog by remember { mutableStateOf(false) }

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

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Historial y Memoria Taller",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Consulta diagnósticos sin internet y gestiona reparaciones reales guardadas para entrenar tus próximas consultas IA.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        label = { Text("Historial (${historyReports.size})") },
                        leadingIcon = { Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanAccent,
                            selectedLabelColor = SlateBg,
                            containerColor = SlateCard,
                            labelColor = TextSecondary
                        )
                    )
                    FilterChip(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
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
                    placeholder = { Text("Buscar por modelo, placa, falla o componente...") },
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
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (selectedTab == 0) {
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
            } else {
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

    if (showAddCaseDialog) {
        ManualWorkshopCaseDialog(
            onDismiss = { showAddCaseDialog = false },
            onSave = { brand, model, rev, fault, component, notes ->
                onSaveWorkshopCase(brand, model, rev, fault, component, notes)
                showAddCaseDialog = false
            }
        )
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
                        Surface(
                            color = SlateBg,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = report.motherboardRev,
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberAccent,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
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
                    color = EmeraldAccent.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(8.dp)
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
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
