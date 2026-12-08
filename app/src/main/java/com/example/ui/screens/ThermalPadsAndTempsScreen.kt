package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ThermalPadZoneSpec
import com.example.data.ThermalPadsAndTempsData
import com.example.data.ThermalTempRangeSpec
import com.example.ui.components.CourseCalloutBox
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

@Composable
fun ThermalPadsAndTempsScreen(
    onCopyValue: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var filterMode by rememberSaveable { mutableIntStateOf(0) } // 0 = Todos, 1 = Pads, 2 = Temps

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Thermal Pads y Rangos Térmicos",
                    style = MaterialTheme.typography.titleMedium,
                    color = CyanAccent,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Referencia rápida offline de grosores recomendados (0.5mm a 2.0mm) y límites normales vs. thermal throttling en Laptops y PC.",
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
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = filterMode == 0,
                    onClick = { filterMode = 0 },
                    label = { Text("Ver Todo") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyanAccent,
                        selectedLabelColor = SlateBg,
                        containerColor = SlateCard,
                        labelColor = TextSecondary
                    )
                )
                FilterChip(
                    selected = filterMode == 1,
                    onClick = { filterMode = 1 },
                    label = { Text("Grosores Thermal Pads") },
                    leadingIcon = { Icon(Icons.Default.Layers, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EmeraldAccent,
                        selectedLabelColor = SlateBg,
                        containerColor = SlateCard,
                        labelColor = TextSecondary
                    )
                )
                FilterChip(
                    selected = filterMode == 2,
                    onClick = { filterMode = 2 },
                    label = { Text("Temperaturas y Throttling") },
                    leadingIcon = { Icon(Icons.Default.Thermostat, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AmberAccent,
                        selectedLabelColor = SlateBg,
                        containerColor = SlateCard,
                        labelColor = TextSecondary
                    )
                )
            }
        }

        if (filterMode == 0 || filterMode == 1) {
            item {
                CourseCalloutBox(
                    title = "Regla de Oro de Taller (Grosor y Putty)",
                    body = "Nunca uses un pad más grueso 'por si acaso'. Incluso 0.5 mm extra puede levantar el bloque de cobre sobre el die de CPU/GPU y disparar las temperaturas. Si no conoces la medida exacta de fábrica o hay alturas mixtas, usa Thermal Putty moldeable (ej. Upsiren U6 Pro / K5-Pro) en VRAM y VRM.",
                    isWarning = true
                )
            }

            item {
                Text(
                    text = "Grosores Recomendados de Thermal Pads",
                    style = MaterialTheme.typography.titleMedium,
                    color = EmeraldAccent
                )
            }

            items(ThermalPadsAndTempsData.thermalPadZones, key = { it.id }) { spec ->
                ThermalPadSpecCard(spec = spec, onCopyValue = onCopyValue)
            }
        }

        if (filterMode == 0 || filterMode == 2) {
            item {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Temperaturas Normales vs. Thermal Throttling",
                    style = MaterialTheme.typography.titleMedium,
                    color = AmberAccent
                )
            }

            items(ThermalPadsAndTempsData.tempRanges, key = { it.id }) { tempSpec ->
                ThermalTempCard(spec = tempSpec, onCopyValue = onCopyValue)
            }
        }
    }
}

@Composable
private fun ThermalPadSpecCard(
    spec: ThermalPadZoneSpec,
    onCopyValue: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.45f)),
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = spec.componentZone,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = spec.equipmentScope,
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanAccent
                    )
                }
                TechMonospaceBadge(
                    text = spec.recommendedThickness,
                    accentColor = EmeraldAccent,
                    onCopy = { onCopyValue("${spec.componentZone}: ${spec.recommendedThickness}") }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TechMonospaceBadge(
                    text = "Opciones: ${spec.thicknessRange}",
                    accentColor = CyanAccent,
                    showCopyIcon = false
                )
                TechMonospaceBadge(
                    text = spec.conductivitySpec,
                    accentColor = AmberAccent,
                    showCopyIcon = false
                )
            }

            Surface(
                color = LabCodeBg,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, LabCodeBorder)
            ) {
                Text(
                    text = "Compresión / Tipo: ${spec.hardnessHint}",
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            Text(
                text = spec.workshopNotes,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun ThermalTempCard(
    spec: ThermalTempRangeSpec,
    onCopyValue: (String) -> Unit
) {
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = spec.componentName,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Plataforma: ${spec.platform}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanAccent
                    )
                }
                TechMonospaceBadge(
                    text = "Throttle ${spec.throttlingTemp}",
                    accentColor = CoralError,
                    onCopy = { onCopyValue("${spec.componentName}: Throttling ${spec.throttlingTemp}") }
                )
            }

            // Segmented thermal gradient bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
            ) {
                Box(
                    modifier = Modifier
                        .weight(spec.normalEndFraction)
                        .fillMaxHeight()
                        .background(EmeraldAccent)
                )
                Box(
                    modifier = Modifier
                        .weight((spec.cautionEndFraction - spec.normalEndFraction).coerceAtLeast(0.1f))
                        .fillMaxHeight()
                        .background(AmberAccent)
                )
                Box(
                    modifier = Modifier
                        .weight((1f - spec.cautionEndFraction).coerceAtLeast(0.1f))
                        .fillMaxHeight()
                        .background(CoralError)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TempTierBox(
                    label = "REPOSO",
                    value = spec.idleRange,
                    accent = CyanAccent,
                    modifier = Modifier.weight(1f)
                )
                TempTierBox(
                    label = "CARGA OK",
                    value = spec.normalLoadRange,
                    accent = EmeraldAccent,
                    modifier = Modifier.weight(1f)
                )
                TempTierBox(
                    label = "PRECAUCIÓN",
                    value = spec.cautionRange,
                    accent = AmberAccent,
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(color = SlateBorder)

            Text(
                text = spec.notes,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun TempTierBox(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = LabCodeBg,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                fontFamily = FontFamily.Monospace,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Text(
                text = value,
                fontFamily = FontFamily.Monospace,
                style = MaterialTheme.typography.labelMedium,
                color = accent,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
