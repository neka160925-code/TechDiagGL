package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AcademyModule
import com.example.model.SavedPracticeCase
import com.example.ui.components.TechMonospaceBadge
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

@Composable
internal fun AcademyPracticeDialog(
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
