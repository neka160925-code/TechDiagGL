package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.ai.ApiKeySource
import com.example.ai.GEMINI_API_VERSION
import com.example.ai.GEMINI_FREE_MODEL
import com.example.ai.GeminiRestClient
import com.example.data.WorkshopDataStore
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

val LocalOpenApiKeySettings = compositionLocalOf<() -> Unit> { {} }

@Composable
fun ApiKeyActionIfNeeded(
    errorMessage: String?,
    modifier: Modifier = Modifier
) {
    if (!GeminiRestClient.requiresApiKeySettingsAction(errorMessage)) return
    val openSettings = LocalOpenApiKeySettings.current
    Button(
        onClick = openSettings,
        modifier = modifier
            .fillMaxWidth()
            .testTag("open_settings_from_error_button"),
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = AmberAccent,
            contentColor = SlateBg
        )
    ) {
        Icon(
            imageVector = Icons.Default.Settings,
            contentDescription = "Abrir Ajustes para configurar API Key",
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = "Abrir Ajustes y pegar API Key",
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ApiKeyErrorBanner(
    message: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = CoralError
        )
        ApiKeyActionIfNeeded(errorMessage = message)
    }
}

@Composable
fun ApiKeySettingsDialog(
    savedUserKey: String,
    onSaveApiKey: (String) -> Unit,
    onDismiss: () -> Unit,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    val resolvedCurrent = remember(savedUserKey) {
        GeminiRestClient.resolveEffectiveApiKey(savedUserKey)
    }
    var draftKey by remember(savedUserKey) { mutableStateOf(savedUserKey) }
    var showRawKey by remember { mutableStateOf(false) }

    val hasHiddenWhitespace = remember(draftKey) {
        draftKey != WorkshopDataStore.sanitizeApiKey(draftKey) && draftKey.isNotBlank()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateCard,
        titleContentColor = TextPrimary,
        textContentColor = TextPrimary,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Key,
                    contentDescription = null,
                    tint = CyanAccent
                )
                Text(
                    text = "Ajustes · API Key de Gemini",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Estado actual de la llave y prioridad
                val (statusColor, statusTitle, statusSubtitle) = when (resolvedCurrent.source) {
                    ApiKeySource.USER_SETTINGS -> Triple(
                        EmeraldAccent,
                        "Clave activa (Ajustes del dispositivo)",
                        "Prioridad 1 activa · Token limpiado automáticamente."
                    )
                    ApiKeySource.BUILD_CONFIG -> Triple(
                        CyanAccent,
                        "Clave activa (BuildConfig)",
                        "Usando clave preconfigurada. Puedes pegar una propia abajo para darle prioridad."
                    )
                    ApiKeySource.NONE -> Triple(
                        AmberAccent,
                        "Falta configurar tu API Key gratuita de Gemini",
                        "Pega tu clave de Google AI Studio para activar el diagnóstico, Vision y análisis de esquemáticos."
                    )
                }

                Surface(
                    color = statusColor.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = if (resolvedCurrent.isConfigured) {
                                Icons.Default.CheckCircle
                            } else {
                                Icons.Default.Warning
                            },
                            contentDescription = null,
                            tint = statusColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = statusTitle,
                                style = MaterialTheme.typography.labelLarge,
                                color = statusColor,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = statusSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }

                // Modelo vigente gratuito
                Surface(
                    color = LabCodeBg,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, LabCodeBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Modelo activo",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Text(
                            text = "$GEMINI_FREE_MODEL ($GEMINI_API_VERSION)",
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                OutlinedTextField(
                    value = draftKey,
                    onValueChange = { draftKey = it },
                    label = { Text("API Key de Gemini (AIza...)") },
                    placeholder = { Text("Pega aquí tu clave gratuita de AI Studio") },
                    singleLine = true,
                    visualTransformation = if (showRawKey) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(
                        autoCorrectEnabled = false,
                        keyboardType = KeyboardType.Ascii
                    ),
                    trailingIcon = {
                        IconButton(
                            onClick = { showRawKey = !showRawKey },
                            modifier = Modifier.testTag("toggle_api_key_visibility_button")
                        ) {
                            Icon(
                                imageVector = if (showRawKey) {
                                    Icons.Default.VisibilityOff
                                } else {
                                    Icons.Default.Visibility
                                },
                                contentDescription = if (showRawKey) "Ocultar clave" else "Mostrar clave",
                                tint = TextSecondary
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanAccent,
                        unfocusedBorderColor = SlateBorder,
                        focusedLabelColor = CyanAccent,
                        unfocusedLabelColor = TextSecondary,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("gemini_api_key_input")
                )

                if (hasHiddenWhitespace) {
                    Text(
                        text = "✨ Limpieza automática activa: al guardar se eliminarán espacios y saltos de línea ocultos.",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldAccent
                    )
                }

                // Acciones rápidas: Pegar y Borrar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val pasted = clipboard.getText()?.text.orEmpty()
                            val cleaned = WorkshopDataStore.sanitizeApiKey(pasted)
                            if (cleaned.isNotEmpty()) {
                                draftKey = cleaned
                                onShowToast("Clave pegada y limpiada (${cleaned.length} caracteres).")
                            } else {
                                onShowToast("El portapapeles está vacío.")
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("paste_api_key_button"),
                        border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CyanAccent)
                    ) {
                        Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Pegar")
                    }

                    if (draftKey.isNotEmpty() || savedUserKey.isNotEmpty()) {
                        OutlinedButton(
                            onClick = {
                                draftKey = ""
                                onSaveApiKey("")
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("clear_api_key_button"),
                            border = BorderStroke(1.dp, CoralError.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralError)
                        ) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Borrar")
                        }
                    }
                }

                OutlinedButton(
                    onClick = {
                        val intent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("https://aistudio.google.com/apikey")
                        )
                        runCatching { context.startActivity(intent) }
                            .onFailure { onShowToast("No se pudo abrir el navegador.") }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("get_free_gemini_key_button"),
                    border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldAccent)
                ) {
                    Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Obtener API Key gratis en AI Studio")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleaned = WorkshopDataStore.sanitizeApiKey(draftKey)
                    onSaveApiKey(cleaned)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyanAccent,
                    contentColor = SlateBg
                ),
                modifier = Modifier.testTag("save_api_key_button")
            ) {
                Text("Guardar clave", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = TextSecondary)
            }
        }
    )
}
