package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ClientComponentCardData
import com.example.data.ClientExplainerData
import com.example.data.ClientLaptopStage
import com.example.data.PreventionInfographicData
import com.example.ui.components.ClientComponentHealthyVsDamagedCanvas
import com.example.ui.components.LiveCounterFaultSimulatorCanvas
import com.example.ui.components.PreventionTopicVisualCanvas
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
import com.example.util.ClientDiagramImageExporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Apartado exclusivamente educativo y demostrativo "🎓 Explicar al Cliente":
 * - Simulador Interactivo de Fallas en Vivo para mostrador (Canvas animado)
 * - Diccionario Gráfico "Componentes en Palabras Simples" (Sano vs. Dañado)
 * - Infografías de "Causas Comunes y Prevención"
 * - Botón "📤 Compartir Esquema Explicativo" (exporta imagen PNG limpia para WhatsApp vía Intent.ACTION_SEND)
 * Sin módulos de cobros ni presupuestos.
 */
@Composable
fun ClientExplainerScreen(
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeSection by rememberSaveable { mutableIntStateOf(0) } // 0=Simulador, 1=Componentes, 2=Prevención
    var selectedFaultIndex by rememberSaveable { mutableStateOf<Int?>(1) } // Inicia mostrando Protección de Entrada o editable en vivo
    var isSharingImage by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val stages = ClientExplainerData.laptopStages
    val activeFaultStage: ClientLaptopStage? = selectedFaultIndex?.let { stages.getOrNull(it) }

    fun shareSchematicToWhatsApp() {
        if (isSharingImage) return
        isSharingImage = true
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                ClientDiagramImageExporter.exportFaultSchematicPng(context, activeFaultStage)
            }
            isSharingImage = false
            result.onSuccess { uri ->
                val caption = if (activeFaultStage != null) {
                    "Esquema explicativo de tu equipo: ${activeFaultStage.title}. Síntoma: ${activeFaultStage.clientSymptom}"
                } else {
                    "Esquema explicativo de cómo funciona tu equipo por dentro."
                }
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_TEXT, caption)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                runCatching {
                    context.startActivity(
                        Intent.createChooser(shareIntent, "Compartir esquema explicativo por WhatsApp")
                    )
                }.onFailure {
                    onShowToast("Imagen generada, pero no se encontró una app disponible para compartir.")
                }
            }.onFailure { err ->
                onShowToast("No se pudo generar la imagen: ${err.localizedMessage ?: "error de exportación"}")
            }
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
            // Cabecera Demostrativa
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.55f)),
                    colors = CardDefaults.cardColors(containerColor = SlateCard)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.RecordVoiceOver, contentDescription = null, tint = EmeraldAccent)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "🎓 Explicar al Cliente",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Modo mostrador visual para explicar qué falló y cómo funciona el equipo en palabras simples.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            TechMonospaceBadge(
                                text = "EDUCATIVO",
                                accentColor = EmeraldAccent,
                                showCopyIcon = false
                            )
                        }
                    }
                }
            }

            // Sub-navegación de los 3 módulos demostrativos
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        0 to "⚡ Simulador en Vivo",
                        1 to "🧩 Componentes Simples",
                        2 to "🛡️ Causas y Prevención"
                    ).forEach { (idx, label) ->
                        FilterChip(
                            selected = activeSection == idx,
                            onClick = { activeSection = idx },
                            label = { Text(label, fontWeight = FontWeight.SemiBold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldAccent,
                                selectedLabelColor = SlateBg,
                                containerColor = SlateCard,
                                labelColor = TextSecondary
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("client_explainer_tab_$idx")
                        )
                    }
                }
            }

            when (activeSection) {
                0 -> {
                    // 1. SIMULADOR INTERACTIVO EN VIVO PARA MOSTRADOR
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(
                                1.dp,
                                if (activeFaultStage != null) CoralError.copy(alpha = 0.5f) else EmeraldAccent.copy(alpha = 0.5f)
                            ),
                            colors = CardDefaults.cardColors(containerColor = SlateCard)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Simulador Interactivo de Fallas en Vivo",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Toca cualquier pieza del diagrama para mostrar al cliente dónde se bloquea la energía.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { selectedFaultIndex = null },
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.6f)),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldAccent),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("client_sim_healthy_button")
                                    ) {
                                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Sano", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                // Canvas animado de 5 etapas
                                LiveCounterFaultSimulatorCanvas(
                                    selectedFaultIndex = selectedFaultIndex,
                                    onSelectStage = { tappedIdx ->
                                        selectedFaultIndex = if (selectedFaultIndex == tappedIdx) null else tappedIdx
                                    }
                                )

                                // Chips rápidos para alternar etapas en mostrador
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    FilterChip(
                                        selected = selectedFaultIndex == null,
                                        onClick = { selectedFaultIndex = null },
                                        label = { Text("✅ Equipo Sano", fontSize = 11.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = EmeraldAccent,
                                            selectedLabelColor = SlateBg,
                                            containerColor = SlateBg,
                                            labelColor = TextSecondary
                                        ),
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    )
                                    stages.forEachIndexed { idx, st ->
                                        FilterChip(
                                            selected = selectedFaultIndex == idx,
                                            onClick = { selectedFaultIndex = idx },
                                            label = { Text("${st.number}. ${st.shortLabel}", fontSize = 11.sp) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = CoralError,
                                                selectedLabelColor = SlateBg,
                                                containerColor = SlateBg,
                                                labelColor = TextSecondary
                                            ),
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        )
                                    }
                                }

                                // Tarjeta clara para el cliente (síntoma + por qué ocurre + analogía)
                                AnimatedContent(targetState = activeFaultStage, label = "clientFaultCard") { stage ->
                                    if (stage == null) {
                                        Surface(
                                            color = EmeraldAccent.copy(alpha = 0.11f),
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.5f))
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
                                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(18.dp))
                                                    Text(
                                                        text = "Flujo Normal: Así trabaja una laptop sana",
                                                        style = MaterialTheme.typography.titleSmall,
                                                        color = EmeraldAccent,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                                Text(
                                                    text = "La energía entra limpia por el cargador, cruza las protecciones de seguridad, se regula a voltajes suaves para el chip de arranque (BIOS) y despierta el procesador y la pantalla.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TextPrimary
                                                )
                                                Text(
                                                    text = "Tip de mostrador: toca cualquiera de los 5 bloques arriba para mostrarle a tu cliente qué ocurre cuando esa pieza falla.",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = CyanAccent
                                                )
                                            }
                                        }
                                    } else {
                                        Surface(
                                            color = LabCodeBg,
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, CoralError.copy(alpha = 0.55f))
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(9.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Icon(Icons.Default.WarningAmber, contentDescription = null, tint = CoralError)
                                                    Column {
                                                        Text(
                                                            text = "FALLA SIMULADA EN: ${stage.title}",
                                                            fontFamily = FontFamily.Monospace,
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = CoralError
                                                        )
                                                        Text(
                                                            text = stage.clientSymptom,
                                                            style = MaterialTheme.typography.titleSmall,
                                                            color = TextPrimary,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }

                                                HorizontalDivider(color = LabCodeBorder)

                                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                    Text(
                                                        text = "¿Por qué ocurre esto?",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = AmberAccent,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = stage.whyItHappens,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = TextPrimary
                                                    )
                                                }

                                                Surface(
                                                    color = EmeraldAccent.copy(alpha = 0.10f),
                                                    shape = RoundedCornerShape(9.dp),
                                                    border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.4f))
                                                ) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(9.dp),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                        verticalAlignment = Alignment.Top
                                                    ) {
                                                        Icon(Icons.Default.Lightbulb, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(16.dp))
                                                        Text(
                                                            text = stage.everydayAnalogy,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = TextPrimary
                                                        )
                                                    }
                                                }

                                                Text(
                                                    text = "Proceso técnico educativo: ${stage.repairConcept}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = CyanAccent
                                                )
                                            }
                                        }
                                    }
                                }

                                // Botón Compartir Esquema Explicativo (PNG limpio para WhatsApp)
                                Button(
                                    onClick = { shareSchematicToWhatsApp() },
                                    enabled = !isSharingImage,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 50.dp)
                                        .testTag("share_client_schematic_button"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = CyanAccent,
                                        contentColor = SlateBg
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    if (isSharingImage) {
                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = SlateBg, strokeWidth = 2.dp)
                                        Spacer(Modifier.width(8.dp))
                                        Text("Generando imagen explicativa...", fontWeight = FontWeight.Bold)
                                    } else {
                                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("📤 Compartir Esquema Explicativo", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // 2. DICCIONARIO GRÁFICO "COMPONENTES EN PALABRAS SIMPLES"
                    items(ClientExplainerData.components, key = { it.id.name }) { comp ->
                        ClientComponentDictionaryCard(comp = comp)
                    }
                }

                else -> {
                    // 3. TARJETAS ILUSTRADAS DE "CAUSAS COMUNES Y PREVENCIÓN"
                    items(ClientExplainerData.preventionInfographics, key = { it.id.name }) { topic ->
                        PreventionInfographicCard(topic = topic)
                    }
                    item {
                        OutlinedButton(
                            onClick = { shareSchematicToWhatsApp() },
                            enabled = !isSharingImage,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("share_client_schematic_from_prevention_button"),
                            border = BorderStroke(1.dp, CyanAccent),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CyanAccent),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("📤 Compartir Esquema Explicativo por WhatsApp", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ClientComponentDictionaryCard(comp: ClientComponentCardData) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.42f)),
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
                Icon(Icons.Default.Memory, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(20.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = comp.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = comp.simpleSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            // Analogía cotidiana
            Surface(
                color = LabCodeBg,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Default.Lightbulb, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(17.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = comp.analogyTitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = AmberAccent,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = comp.analogyDescription,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                    }
                }
            }

            // Comparativa gráfica Sano vs Dañado (Canvas)
            ClientComponentHealthyVsDamagedCanvas(
                componentId = comp.id,
                healthyLabel = comp.healthyDescription,
                damagedLabel = comp.damagedDescription
            )
        }
    }
}

@Composable
private fun PreventionInfographicCard(topic: PreventionInfographicData) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.45f)),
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
                Icon(Icons.Default.Shield, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(20.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = topic.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = topic.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            // Infografía visual dibujada en Canvas
            PreventionTopicVisualCanvas(topicId = topic.id)

            Text(
                text = topic.whatHappensInside,
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary
            )

            // Señales de alerta
            Surface(
                color = CoralError.copy(alpha = 0.09f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, CoralError.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "⚠️ SEÑALES DE ALERTA QUE NOTARÁS",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = CoralError
                    )
                    topic.visibleWarningSigns.forEach { sign ->
                        Text(
                            text = "• $sign",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                    }
                }
            }

            // Consejos de prevención
            Surface(
                color = EmeraldAccent.copy(alpha = 0.09f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.42f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "✅ CÓMO PREVENIRLO Y CUIDAR TU EQUIPO",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldAccent
                    )
                    topic.preventionTips.forEach { tip ->
                        Text(
                            text = "• $tip",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                    }
                }
            }
        }
    }
}
