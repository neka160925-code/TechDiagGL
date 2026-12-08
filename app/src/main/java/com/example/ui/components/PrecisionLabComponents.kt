package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GlossaryEntry
import com.example.model.GuidedSolutionStep
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.LabCodeBg
import com.example.ui.theme.LabCodeBorder
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Contenedor oscuro #0F172A con fuente Monospace, borde sutil y botón opcional de copiar.
 */
@Composable
fun TechMonospaceBadge(
    text: String,
    modifier: Modifier = Modifier,
    accentColor: Color = CyanAccent,
    showCopyIcon: Boolean = true,
    onCopy: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .then(
                if (onCopy != null) Modifier.clickable(onClick = onCopy) else Modifier
            ),
        color = LabCodeBg,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = text,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (onCopy != null && showCopyIcon) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = "Copiar $text",
                    tint = accentColor.copy(alpha = 0.85f),
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}

/**
 * Bloque oscuro #0F172A especializado para comandos CMD/PowerShell o pines/señales largas con botón copiar.
 */
@Composable
fun TechCommandBox(
    command: String,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier,
    headerLabel: String = "COMANDO EXACTO (CMD / SHELL)",
    accentColor: Color = CyanAccent
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = LabCodeBg,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.42f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SlateCard.copy(alpha = 0.65f))
                    .padding(start = 10.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Terminal,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = headerLabel,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onCopy),
                    color = accentColor.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copiar comando $command",
                            tint = accentColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "📋 Copiar",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Text(
                    text = command,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp,
                    color = accentColor
                )
            }
        }
    }
}

/**
 * Insignia circular para números de paso en protocolos y guías.
 */
@Composable
fun CircularStepBadge(
    number: Int,
    modifier: Modifier = Modifier,
    accentColor: Color = CyanAccent
) {
    Surface(
        modifier = modifier.size(26.dp),
        color = LabCodeBg,
        shape = CircleShape,
        border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.75f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = number.toString(),
                fontFamily = FontFamily.Monospace,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
        }
    }
}

/**
 * Tarjeta didáctica para un paso guiado con título en lenguaje cotidiano,
 * sub-pasos detallados y comando exacto copiable separado.
 */
@Composable
fun GuidedStepCard(
    stepNumber: Int,
    step: GuidedSolutionStep,
    accentColor: Color,
    onCopyCommand: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = LabCodeBg.copy(alpha = 0.72f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularStepBadge(number = stepNumber, accentColor = accentColor)
                Text(
                    text = step.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
            }

            if (step.instructions.isNotEmpty()) {
                Column(
                    modifier = Modifier.padding(start = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    step.instructions.forEach { detail ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "•",
                                color = accentColor,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = formatTechnicalAnnotatedString(detail),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                lineHeight = 19.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            if (!step.command.isNullOrBlank()) {
                TechCommandBox(
                    command = step.command,
                    headerLabel = step.commandHint ?: "COMANDO EXACTO (CMD / TERMINAL)",
                    accentColor = CyanAccent,
                    onCopy = { onCopyCommand(step.command) }
                )
            }
        }
    }
}

/**
 * Bloque desplegable '💡 ¿Qué significan estos términos?' con glosario en lenguaje sencillo.
 */
@Composable
fun TechnicalGlossaryAccordion(
    entries: List<GlossaryEntry>,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = false
) {
    if (entries.isEmpty()) return
    var expanded by remember(entries, initiallyExpanded) { mutableStateOf(initiallyExpanded) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { expanded = !expanded },
        color = LabCodeBg,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            1.dp,
            if (expanded) AmberAccent.copy(alpha = 0.65f) else LabCodeBorder
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = null,
                        tint = AmberAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "💡 ¿Qué significan estos términos?",
                        style = MaterialTheme.typography.labelLarge,
                        color = AmberAccent,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        color = AmberAccent.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "${entries.size}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = AmberAccent,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Ocultar glosario" else "Ver glosario",
                    tint = AmberAccent
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(
                    modifier = Modifier.padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = SlateBorder)
                    entries.forEach { entry ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = SlateCard,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, SlateBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = entry.term,
                                    fontFamily = FontFamily.Monospace,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CyanAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = entry.plainExplanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

data class ProbableCauseBar(
    val title: String,
    val percentage: Int,
    val detail: String
)

@Composable
fun ProbableCauseBarCard(
    cause: ProbableCauseBar,
    onCopyToken: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val barColor = when {
        cause.percentage >= 55 -> CyanAccent
        cause.percentage >= 28 -> AmberAccent
        else -> EmeraldAccent
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = LabCodeBg,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, LabCodeBorder)
    ) {
        Column(
            modifier = Modifier.padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatTechnicalAnnotatedString(cause.title),
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.size(8.dp))
                TechMonospaceBadge(
                    text = "${cause.percentage}%",
                    accentColor = barColor,
                    showCopyIcon = false,
                    onCopy = { onCopyToken("${cause.title} (${cause.percentage}%)") }
                )
            }
            LinearProgressIndicator(
                progress = { (cause.percentage.coerceIn(0, 100)) / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = barColor,
                trackColor = SlateCard
            )
            if (cause.detail.isNotBlank()) {
                Text(
                    text = formatTechnicalAnnotatedString(cause.detail),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

/**
 * Recuadro destacado de laboratorio para lecciones del curso ('Precaución Técnica' y 'Punto de Medición').
 */
@Composable
fun CourseCalloutBox(
    title: String,
    body: String,
    isWarning: Boolean,
    onCopy: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val accent = if (isWarning) AmberAccent else CyanAccent
    val icon = if (isWarning) Icons.Default.WarningAmber else Icons.Default.ElectricBolt

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = LabCodeBg,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.52f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = accent.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier
                                .padding(4.dp)
                                .size(15.dp)
                        )
                    }
                    Text(
                        text = title,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                }
                if (onCopy != null) {
                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copiar $title",
                            tint = accent,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
            Text(
                text = formatTechnicalAnnotatedString(body),
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary
            )
        }
    }
}

private sealed interface ParsedBlock {
    data class ProbableCauses(val items: List<ProbableCauseBar>) : ParsedBlock
    data class GuidedStep(
        val number: Int,
        val title: String,
        val subSteps: List<String>,
        val commands: List<String>
    ) : ParsedBlock
    data class CommandBlock(val command: String) : ParsedBlock
    data class Paragraph(val text: String) : ParsedBlock
}

/**
 * Renderiza texto técnico enriquecido:
 * - Barras de porcentaje para causas probables (cuando showProbabilityBars = true)
 * - Tarjetas de pasos guiados con título cotidiano, sub-pasos detallados y comandos copiables separados
 * - Contenedores oscuros #0F172A monoespaciados con botón copiar para comandos CMD y tokens clave
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TechnicalRichContent(
    text: String,
    accentColor: Color,
    showProbabilityBars: Boolean = false,
    showQuickCopyTokens: Boolean = true,
    onCopyText: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val parsed = remember(text, showProbabilityBars) {
        parseTechnicalContent(text, showProbabilityBars)
    }
    val quickTokens = remember(text, showQuickCopyTokens) {
        if (showQuickCopyTokens) extractQuickTechnicalTokens(text) else emptyList()
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        parsed.forEach { block ->
            when (block) {
                is ParsedBlock.ProbableCauses -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "PROBABILIDAD ESTIMADA DE CAUSA",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor,
                            letterSpacing = 0.8.sp
                        )
                        block.items.forEach { cause ->
                            ProbableCauseBarCard(
                                cause = cause,
                                onCopyToken = { value ->
                                    onCopyText(value, "Causa copiada")
                                }
                            )
                        }
                    }
                }

                is ParsedBlock.GuidedStep -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = LabCodeBg.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.28f))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularStepBadge(
                                    number = block.number,
                                    accentColor = accentColor
                                )
                                Text(
                                    text = formatTechnicalAnnotatedString(block.title),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            if (block.subSteps.isNotEmpty()) {
                                Column(
                                    modifier = Modifier.padding(start = 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    block.subSteps.forEach { sub ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Text(
                                                text = "•",
                                                color = accentColor,
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                            Text(
                                                text = formatTechnicalAnnotatedString(sub),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary,
                                                lineHeight = 19.sp,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }

                            block.commands.forEach { cmd ->
                                TechCommandBox(
                                    command = cmd,
                                    accentColor = CyanAccent,
                                    onCopy = {
                                        onCopyText(cmd, "Comando copiado")
                                    }
                                )
                            }
                        }
                    }
                }

                is ParsedBlock.CommandBlock -> {
                    TechCommandBox(
                        command = block.command,
                        accentColor = CyanAccent,
                        onCopy = {
                            onCopyText(block.command, "Comando copiado")
                        }
                    )
                }

                is ParsedBlock.Paragraph -> {
                    Text(
                        text = formatTechnicalAnnotatedString(block.text),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                }
            }
        }

        if (quickTokens.isNotEmpty()) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = "REFERENCIAS DETECTADAS (TOCA PARA COPIAR)",
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                color = TextSecondary,
                letterSpacing = 0.7.sp
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quickTokens.forEach { token ->
                    val tokenColor = when {
                        token.startsWith("0x", ignoreCase = true) || token.contains("_") -> AmberAccent
                        token.contains("V", ignoreCase = true) || token.contains("mA") || token.contains("Ω") -> EmeraldAccent
                        else -> CyanAccent
                    }
                    TechMonospaceBadge(
                        text = token,
                        accentColor = tokenColor,
                        onCopy = { onCopyText(token, "Valor copiado: $token") }
                    )
                }
            }
        }
    }
}

private val TECHNICAL_TOKEN_REGEX = Regex(
    """(`[^`]+`|0x[0-9A-Fa-f]{4,8}|[A-Z]{2,}(?:_[A-Z0-9]+){2,}|[+-]?\d+(?:[.,]\d+)?\s?(?:V(?:DC|AC)?|mV|mA|A|Ω|kΩ|MΩ|W|Hz|MHz|GHz|°C)|(?:VIN|ALW|VCore|B\+|PS_ON#?|PWR_OK|PWRBTN#?|PBTN_OUT#?|RSMRST#?|PM_SLP_S[345]#?|VR_ON|ALL_SYS_PWRGD|PGOOD|ACDET|REGN|BL_PWR|LCD_VDD|BL_ON|BKLT_EN|BKLT_PWM|VBUS|GND|VCC|VDDQ|VDD|EC|KBC|eDP|NVMe|UEFI|GPT|EFI|TPM|SMBus|I2C|SPI|BIOS|WinRE|SMART|DISM|DDU|MOSFET|VRM)|(?:Pin(?:es)?\s+\d+(?:[-–]\d+)?)|(?:P[CLQRUD]\d{2,5}))"""
)

private val CMD_LINE_REGEX = Regex(
    """^(?:sfc|dism|chkdsk|bcdboot|bootrec|diskpart|manage-bde|powercfg|ipconfig|netsh|pnputil|wmic|reagentc|bcdedit|winsat|systeminfo|fsutil|cipher|powershell|verifier|mdsched|msconfig|dxdiag|cleanmgr)\b.*""",
    RegexOption.IGNORE_CASE
)

private val PROBABILITY_LINE_REGEX = Regex(
    """^(?:[-•*]|\d+[.)])?\s*(.+?)\s*[\[(—–-]?\s*(\d{1,3})\s*%\s*[\])]?(?:\s*[:—–-]\s*(.*))?$"""
)

private val NUMBERED_STEP_REGEX = Regex(
    """^(?:Paso\s+)?(\d{1,2})\s*[.):\-]\s+(.+)$""",
    RegexOption.IGNORE_CASE
)

private val SUB_STEP_REGEX = Regex(
    """^(?:[-•*]|[a-zA-Z]\))\s+(.+)$"""
)

fun formatTechnicalAnnotatedString(raw: String): AnnotatedString {
    val clean = raw.replace("**", "")
    return buildAnnotatedString {
        var lastIndex = 0
        TECHNICAL_TOKEN_REGEX.findAll(clean).forEach { match ->
            if (match.range.first > lastIndex) {
                append(clean.substring(lastIndex, match.range.first))
            }
            val tokenRaw = match.value
            val displayToken = tokenRaw.removeSurrounding("`")
            val tokenColor = when {
                displayToken.startsWith("0x", ignoreCase = true) || displayToken.contains("_NOT_") || displayToken.contains("_FAULT") -> AmberAccent
                displayToken.endsWith("V", ignoreCase = false) || displayToken.contains("mA") || displayToken.contains("Ω") || displayToken.startsWith("+") -> EmeraldAccent
                else -> CyanAccent
            }
            pushStyle(
                SpanStyle(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Medium,
                    color = tokenColor,
                    background = LabCodeBg
                )
            )
            append(displayToken)
            pop()
            lastIndex = match.range.last + 1
        }
        if (lastIndex < clean.length) {
            append(clean.substring(lastIndex))
        }
    }
}

private fun extractQuickTechnicalTokens(text: String): List<String> {
    val result = linkedSetOf<String>()
    TECHNICAL_TOKEN_REGEX.findAll(text).forEach { match ->
        val clean = match.value.removeSurrounding("`").trim()
        if (clean.length in 2..28 && !clean.equals("W", ignoreCase = true)) {
            result.add(clean)
        }
        if (result.size >= 8) return result.toList()
    }
    return result.toList()
}

private fun extractSingleLineCommand(line: String): Pair<String, String>? {
    val backtickMatch = Regex("""`([^`]{4,110})`""").find(line)
    if (backtickMatch != null) {
        val candidate = backtickMatch.groupValues[1].trim()
        if (CMD_LINE_REGEX.matches(candidate) || candidate.contains("/") || candidate.contains("\\")) {
            val prefix = line.removeRange(backtickMatch.range).trim().trimEnd(':', '-')
            return prefix to candidate
        }
    }
    val trimmed = line.trim()
    if (CMD_LINE_REGEX.matches(trimmed)) {
        return "" to trimmed
    }
    return null
}

private fun parseTechnicalContent(text: String, showProbabilityBars: Boolean): List<ParsedBlock> {
    val lines = text.lines()
    val blocks = mutableListOf<ParsedBlock>()
    val probableCauses = mutableListOf<ProbableCauseBar>()
    val paragraphBuf = StringBuilder()

    var currentStepNum: Int? = null
    var currentStepTitle = ""
    val currentSubSteps = mutableListOf<String>()
    val currentStepCommands = mutableListOf<String>()

    var inCodeFence = false
    val codeFenceBuf = StringBuilder()

    fun flushParagraph() {
        val p = paragraphBuf.toString().trim()
        if (p.isNotEmpty()) {
            blocks.add(ParsedBlock.Paragraph(p))
            paragraphBuf.clear()
        }
    }

    fun flushStepIfAny() {
        val stepNum = currentStepNum ?: return
        blocks.add(
            ParsedBlock.GuidedStep(
                number = stepNum,
                title = currentStepTitle,
                subSteps = currentSubSteps.toList(),
                commands = currentStepCommands.toList()
            )
        )
        currentStepNum = null
        currentStepTitle = ""
        currentSubSteps.clear()
        currentStepCommands.clear()
    }

    fun flushCausesIfAny() {
        if (probableCauses.isNotEmpty()) {
            blocks.add(ParsedBlock.ProbableCauses(probableCauses.toList()))
            probableCauses.clear()
        }
    }

    for (rawLine in lines) {
        val line = rawLine.trimEnd()
        val trimmed = line.trim()

        if (trimmed.startsWith("```")) {
            if (inCodeFence) {
                val cmd = codeFenceBuf.toString().trim()
                if (cmd.isNotEmpty()) {
                    if (currentStepNum != null) {
                        currentStepCommands.add(cmd)
                    } else {
                        blocks.add(ParsedBlock.CommandBlock(cmd))
                    }
                }
                codeFenceBuf.clear()
                inCodeFence = false
            } else {
                flushParagraph()
                flushCausesIfAny()
                inCodeFence = true
            }
            continue
        }

        if (inCodeFence) {
            if (codeFenceBuf.isNotEmpty()) codeFenceBuf.append('\n')
            codeFenceBuf.append(line)
            continue
        }

        if (trimmed.isEmpty()) {
            flushParagraph()
            continue
        }

        val cleanForMatch = trimmed.replace("**", "")

        // Detectar causas probables con porcentaje (%)
        if (showProbabilityBars && cleanForMatch.contains("%")) {
            val probMatch = PROBABILITY_LINE_REGEX.find(cleanForMatch)
            if (probMatch != null) {
                val pct = probMatch.groupValues[2].toIntOrNull()
                val title = probMatch.groupValues[1].trim().trimEnd(':', '-', '(', '[')
                val detail = probMatch.groupValues[3].trim()
                if (pct != null && pct in 1..100 && title.length >= 3) {
                    flushStepIfAny()
                    flushParagraph()
                    probableCauses.add(ProbableCauseBar(title = title, percentage = pct, detail = detail))
                    continue
                }
            }
        }

        flushCausesIfAny()

        // Detectar paso numerado (1. / 2) / Paso 1:)
        val stepMatch = NUMBERED_STEP_REGEX.find(cleanForMatch)
        if (stepMatch != null) {
            val stepNum = stepMatch.groupValues[1].toIntOrNull()
            val stepBody = stepMatch.groupValues[2].trim()
            if (stepNum != null && stepNum in 1..30) {
                flushParagraph()
                flushStepIfAny()
                currentStepNum = stepNum
                val embeddedCmd = extractSingleLineCommand(stepBody)
                if (embeddedCmd != null && embeddedCmd.second.isNotBlank()) {
                    currentStepTitle = embeddedCmd.first.ifBlank { "Ejecutar comando técnico" }
                    currentStepCommands.add(embeddedCmd.second)
                } else {
                    currentStepTitle = stepBody
                }
                continue
            }
        }

        // Detectar línea de comando pura
        val pureCmd = trimmed
            .removePrefix("$ ")
            .removePrefix("> ")
            .removePrefix("Comando:")
            .removePrefix("Comando exacto:")
            .trim()
            .removeSurrounding("`")
            .trim()
        if (CMD_LINE_REGEX.matches(pureCmd) && pureCmd.length <= 140) {
            if (currentStepNum != null) {
                currentStepCommands.add(pureCmd)
            } else {
                flushParagraph()
                blocks.add(ParsedBlock.CommandBlock(pureCmd))
            }
            continue
        }

        // Si estamos dentro de un paso guiado, agrupar sub-pasos (- / • / líneas aclaratorias)
        if (currentStepNum != null) {
            val subMatch = SUB_STEP_REGEX.find(cleanForMatch)
            val subText = subMatch?.groupValues?.get(1)?.trim() ?: cleanForMatch
            val embeddedCmd = extractSingleLineCommand(subText)
            if (embeddedCmd != null && embeddedCmd.second.isNotBlank()) {
                if (embeddedCmd.first.isNotBlank()) {
                    currentSubSteps.add(embeddedCmd.first)
                }
                currentStepCommands.add(embeddedCmd.second)
            } else {
                currentSubSteps.add(subText)
            }
            continue
        }

        if (paragraphBuf.isNotEmpty()) paragraphBuf.append('\n')
        paragraphBuf.append(trimmed)
    }

    if (inCodeFence && codeFenceBuf.isNotEmpty()) {
        val cmd = codeFenceBuf.toString().trim()
        if (currentStepNum != null) {
            currentStepCommands.add(cmd)
        } else {
            blocks.add(ParsedBlock.CommandBlock(cmd))
        }
    }
    flushStepIfAny()
    flushCausesIfAny()
    flushParagraph()

    return blocks
}
