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
import androidx.compose.material.icons.filled.Terminal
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.OfflineWorkshopManualData
import com.example.model.BiosKeyEntry
import com.example.model.MultimeterGuideItem
import com.example.model.VoltageRail
import com.example.model.WindowsCommandItem
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldAccent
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
                    text = { Text("Diagramas y Calc.") },
                    icon = { Icon(Icons.Default.AccountTree, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = selectedSubTab == 2,
                    onClick = { selectedSubTab = 2 },
                    text = { Text("Teclas BIOS") },
                    icon = { Icon(Icons.Default.Keyboard, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = selectedSubTab == 3,
                    onClick = { selectedSubTab = 3 },
                    text = { Text("Comandos") },
                    icon = { Icon(Icons.Default.Terminal, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
            }
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            when (selectedSubTab) {
                0 -> VoltagesAndMultimeterList(modifier = Modifier.widthIn(max = 840.dp))
                1 -> DiagramsAndCalculatorsSection(modifier = Modifier.widthIn(max = 840.dp))
                2 -> BiosKeysList(modifier = Modifier.widthIn(max = 840.dp))
                3 -> WindowsCommandsList(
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
private fun VoltagesAndMultimeterList(modifier: Modifier = Modifier) {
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
            VoltageRailCard(rail)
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
private fun VoltageRailCard(rail: VoltageRail) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, SlateBorder),
        colors = CardDefaults.cardColors(containerColor = SlateCard)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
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
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    color = CyanAccent.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = rail.nominalVoltage,
                        style = MaterialTheme.typography.labelMedium,
                        color = CyanAccent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Text(
                text = "${rail.group} · Tolerancia: ${rail.toleranceRange}",
                style = MaterialTheme.typography.bodySmall,
                color = AmberAccent
            )
            Text(
                text = "Ubicación / Pines: ${rail.originStage}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Text(
                text = "Diodo / Impedancia: ${rail.diodeOrResistance}",
                style = MaterialTheme.typography.labelMedium,
                color = EmeraldAccent
            )
            Text(
                text = "Si falta: ${rail.symptomsIfMissing}",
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
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = EmeraldAccent.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = guide.symbol,
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldAccent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = guide.modeName,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(text = "Cuándo usar: ${guide.whenToUse}", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
            Text(text = "Regla de seguridad: ${guide.safetyRule}", style = MaterialTheme.typography.bodySmall, color = AmberAccent)
            Text(text = "Valores normales: ${guide.expectedValues}", style = MaterialTheme.typography.bodySmall, color = CyanAccent)
            HorizontalDivider(color = SlateBorder)
            guide.steps.forEachIndexed { idx, step ->
                Text(text = "${idx + 1}. $step", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
    }
}

@Composable
private fun BiosKeysList(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(OfflineWorkshopManualData.biosKeys) { entry ->
            BiosKeyCard(entry)
        }
    }
}

@Composable
private fun BiosKeyCard(entry: BiosKeyEntry) {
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
                KeyBadge(label = "BIOS", value = entry.biosKey, modifier = Modifier.weight(1f))
                KeyBadge(label = "Boot Menu", value = entry.bootMenuKey, modifier = Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KeyBadge(label = "Recovery", value = entry.recoveryKey, modifier = Modifier.weight(1f))
                KeyBadge(label = "Diagnóstico", value = entry.diagnosticsKey, modifier = Modifier.weight(1f))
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
private fun KeyBadge(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = SlateBg,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, SlateBorder)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Spacer(Modifier.height(2.dp))
            Text(text = value, style = MaterialTheme.typography.labelMedium, color = EmeraldAccent)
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.category,
                    style = MaterialTheme.typography.labelSmall,
                    color = AmberAccent
                )
                IconButton(
                    onClick = onCopy,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        Icons.Default.ContentCopy,
                        contentDescription = "Copiar comando ${item.command}",
                        tint = CyanAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Surface(
                color = SlateBg,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = item.command,
                    style = MaterialTheme.typography.labelMedium,
                    color = CyanAccent,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Text(text = item.summary, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
            HorizontalDivider(color = SlateBorder)
            item.parameters.forEach { (param, desc) ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = param,
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldAccent,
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
