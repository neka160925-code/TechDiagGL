package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.OfflineWorkshopManualData
import com.example.model.BiosKeyEntry
import com.example.model.MultimeterGuideItem
import com.example.model.VoltageRail
import com.example.model.WindowsCommandItem
import com.example.ui.components.CircularStepBadge
import com.example.ui.components.TechCommandBox
import com.example.ui.components.TechMonospaceBadge
import com.example.ui.components.formatTechnicalAnnotatedString
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.LabCodeBg
import com.example.ui.theme.LabCodeBorder
import com.example.ui.theme.SlateBg
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun WorkshopManualScreen(
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSubTab by rememberSaveable { mutableIntStateOf(0) }
    val clipboard = LocalClipboardManager.current

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 840.dp)) {
            Text(
                text = "Manual Técnico de Taller",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)
            )

            ScrollableTabRow(
                selectedTabIndex = selectedSubTab,
                containerColor = SlateBg,
                contentColor = CyanAccent,
                edgePadding = 12.dp,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedSubTab]),
                        color = CyanAccent
                    )
                }
            ) {
                Tab(
                    selected = selectedSubTab == 0,
                    onClick = { selectedSubTab = 0 },
                    text = { Text("Voltajes") },
                    icon = { Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = selectedSubTab == 1,
                    onClick = { selectedSubTab = 1 },
                    text = { Text("Multímetro y SMD") },
                    icon = { Icon(Icons.Default.Speed, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = selectedSubTab == 2,
                    onClick = { selectedSubTab = 2 },
                    text = { Text("Thermal Pads y Temp.") },
                    icon = { Icon(Icons.Default.Thermostat, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = selectedSubTab == 3,
                    onClick = { selectedSubTab = 3 },
                    text = { Text("Diagramas y Calc.") },
                    icon = { Icon(Icons.Default.AccountTree, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = selectedSubTab == 4,
                    onClick = { selectedSubTab = 4 },
                    text = { Text("Teclas BIOS") },
                    icon = { Icon(Icons.Default.Keyboard, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = selectedSubTab == 5,
                    onClick = { selectedSubTab = 5 },
                    text = { Text("Comandos") },
                    icon = { Icon(Icons.Default.Terminal, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
            }
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            when (selectedSubTab) {
                0 -> VoltagesAndMultimeterList(
                    modifier = Modifier.widthIn(max = 840.dp),
                    onCopyValue = { value ->
                        clipboard.setText(AnnotatedString(value))
                        onShowToast("Valor copiado: $value")
                    }
                )
                1 -> MultimeterAndSmdScreen(
                    modifier = Modifier.widthIn(max = 840.dp),
                    onCopyValue = { value ->
                        clipboard.setText(AnnotatedString(value))
                        onShowToast("Copiado: $value")
                    }
                )
                2 -> ThermalPadsAndTempsScreen(
                    modifier = Modifier.widthIn(max = 840.dp),
                    onCopyValue = { value ->
                        clipboard.setText(AnnotatedString(value))
                        onShowToast("Copiado: $value")
                    }
                )
                3 -> DiagramsAndCalculatorsSection(modifier = Modifier.widthIn(max = 840.dp))
                4 -> BiosKeysList(
                    modifier = Modifier.widthIn(max = 840.dp),
                    onCopyKey = { value ->
                        clipboard.setText(AnnotatedString(value))
                        onShowToast("Tecla copiada: $value")
                    }
                )
                5 -> WindowsCommandsList(
                    modifier = Modifier.widthIn(max = 840.dp),
                    onCopyCommand = { cmd ->
                        clipboard.setText(AnnotatedString(cmd))
                        onShowToast("Comando copiado: $cmd")
                    }
                )
            }
        }
    }
}

@Composable
private fun VoltagesAndMultimeterList(
    onCopyValue: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Tabla de Voltajes ATX y Placa Laptop",
                style = MaterialTheme.typography.titleMedium,
                color = CyanAccent
            )
        }
        items(OfflineWorkshopManualData.voltageRails) { rail ->
            VoltageRailCard(rail = rail, onCopyValue = onCopyValue)
        }
        item {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Guía de Medición con Multímetro",
                style = MaterialTheme.typography.titleMedium,
                color = EmeraldAccent
            )
        }
        items(OfflineWorkshopManualData.multimeterGuides) { guide ->
            MultimeterGuideCard(guide)
        }
    }
}

@Composable
private fun VoltageRailCard(rail: VoltageRail, onCopyValue: (String) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, SlateBorder),
        colors = CardDefaults.cardColors(containerColor = SlateCard)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = rail.railName,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                TechMonospaceBadge(
                    text = rail.nominalVoltage,
                    accentColor = CyanAccent,
                    onCopy = { onCopyValue(rail.nominalVoltage) }
                )
            }
            Text(
                text = "${rail.group} · Tolerancia: ${rail.toleranceRange}",
                fontFamily = FontFamily.Monospace,
                style = MaterialTheme.typography.labelSmall,
                color = AmberAccent
            )
            Text(
                text = formatTechnicalAnnotatedString("Ubicación / Pines: ${rail.originStage}"),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            TechMonospaceBadge(
                text = "Diodo / Impedancia: ${rail.diodeOrResistance}",
                accentColor = EmeraldAccent,
                onCopy = { onCopyValue(rail.diodeOrResistance) }
            )
            Text(
                text = formatTechnicalAnnotatedString("Si falta: ${rail.symptomsIfMissing}"),
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary
            )
        }
    }
}

@Composable
private fun MultimeterGuideCard(guide: MultimeterGuideItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.4f)),
        colors = CardDefaults.cardColors(containerColor = SlateCard)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TechMonospaceBadge(
                    text = guide.symbol,
                    accentColor = EmeraldAccent,
                    showCopyIcon = false
                )
                Text(
                    text = guide.modeName,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(text = formatTechnicalAnnotatedString("Cuándo usar: ${guide.whenToUse}"), style = MaterialTheme.typography.bodySmall, color = TextPrimary)
            Text(text = "Regla de seguridad: ${guide.safetyRule}", style = MaterialTheme.typography.bodySmall, color = AmberAccent)
            Text(text = formatTechnicalAnnotatedString("Valores normales: ${guide.expectedValues}"), style = MaterialTheme.typography.bodySmall, color = CyanAccent)
            HorizontalDivider(color = SlateBorder)
            guide.steps.forEachIndexed { idx, step ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    CircularStepBadge(number = idx + 1, accentColor = EmeraldAccent)
                    Text(
                        text = formatTechnicalAnnotatedString(step),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun BiosKeysList(
    onCopyKey: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(OfflineWorkshopManualData.biosKeys) { entry ->
            BiosKeyCard(entry = entry, onCopyKey = onCopyKey)
        }
    }
}

@Composable
private fun BiosKeyCard(entry: BiosKeyEntry, onCopyKey: (String) -> Unit) {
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
                text = entry.brand,
                style = MaterialTheme.typography.titleMedium,
                color = CyanAccent
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KeyBadge(label = "BIOS", value = entry.biosKey, onCopy = { onCopyKey(entry.biosKey) }, modifier = Modifier.weight(1f))
                KeyBadge(label = "Boot Menu", value = entry.bootMenuKey, onCopy = { onCopyKey(entry.bootMenuKey) }, modifier = Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KeyBadge(label = "Recovery", value = entry.recoveryKey, onCopy = { onCopyKey(entry.recoveryKey) }, modifier = Modifier.weight(1f))
                KeyBadge(label = "Diagnóstico", value = entry.diagnosticsKey, onCopy = { onCopyKey(entry.diagnosticsKey) }, modifier = Modifier.weight(1f))
            }
            Text(
                text = entry.notes,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun KeyBadge(
    label: String,
    value: String,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onCopy,
        modifier = modifier,
        color = LabCodeBg,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, LabCodeBorder)
    ) {
        Column(modifier = Modifier.padding(9.dp)) {
            Text(
                text = label,
                fontFamily = FontFamily.Monospace,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                fontFamily = FontFamily.Monospace,
                style = MaterialTheme.typography.labelMedium,
                color = EmeraldAccent,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun WindowsCommandsList(
    onCopyCommand: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(OfflineWorkshopManualData.windowsCommands, key = { it.id }) { item ->
            CommandCard(item = item, onCopy = { onCopyCommand(item.command) })
        }
    }
}

@Composable
private fun CommandCard(item: WindowsCommandItem, onCopy: () -> Unit) {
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
                text = item.category,
                fontFamily = FontFamily.Monospace,
                style = MaterialTheme.typography.labelSmall,
                color = AmberAccent
            )

            TechCommandBox(
                command = item.command,
                onCopy = onCopy,
                headerLabel = "CMD / WINRE",
                accentColor = CyanAccent
            )

            Text(text = item.summary, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
            HorizontalDivider(color = SlateBorder)
            item.parameters.forEach { (param, desc) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    TechMonospaceBadge(
                        text = param,
                        accentColor = EmeraldAccent,
                        showCopyIcon = false,
                        modifier = Modifier.width(120.dp)
                    )
                    Text(
                        text = desc,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Text(
                text = "Cuándo usar: ${item.scenario}",
                style = MaterialTheme.typography.bodySmall,
                color = AmberAccent
            )
        }
    }
}
