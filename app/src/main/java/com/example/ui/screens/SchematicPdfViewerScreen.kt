package com.example.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.TechEquipmentMode
import com.example.model.TechSkillLevel
import com.example.ui.components.TechMonospaceBadge
import com.example.ui.components.TechnicalRichContent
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
import com.example.util.SchematicPdfDocumentSession
import com.example.viewmodel.SchematicAiUiState
import kotlinx.coroutines.launch

/**
 * Módulo "📐 Visor y Analizador de Esquemáticos PDF":
 * - Selección sin permisos vía OpenDocument (SAF) + renderizado nativo con PdfRenderer
 * - Zoom y desplazamiento táctil fluido (detectTransformGestures) + salto rápido por número de página
 * - Botón flotante "✨ Explicar Circuito Actual con IA" (Gemini Vision 3.5-flash-lite) que captura
 *   la página o el recorte visible con zoom y explica etapa, VIN/EN/VOUT/GND y dónde medir.
 */
@Composable
fun SchematicPdfViewerScreen(
    suggestedBoardCode: String,
    skillLevel: TechSkillLevel,
    equipmentMode: TechEquipmentMode,
    aiState: SchematicAiUiState,
    onAnalyzeBitmap: (bitmap: Bitmap, pageNumber: Int, totalPages: Int, documentName: String, isCropped: Boolean) -> Unit,
    onClearAiAnalysis: () -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()

    var pdfSession by remember { mutableStateOf<SchematicPdfDocumentSession?>(null) }
    var currentPageIndex by remember { mutableIntStateOf(0) }
    var currentPageBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isOpeningPdf by remember { mutableStateOf(false) }
    var isRenderingPage by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf<String?>(null) }

    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var viewportSize by remember { mutableStateOf(IntSize.Zero) }

    var showJumpDialog by remember { mutableStateOf(false) }
    var quickBoardSearchText by remember(suggestedBoardCode) { mutableStateOf(suggestedBoardCode) }

    DisposableEffect(Unit) {
        onDispose {
            pdfSession?.close()
            pdfSession = null
        }
    }

    val openPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        coroutineScope.launch {
            isOpeningPdf = true
            loadError = null
            onClearAiAnalysis()
            runCatching {
                SchematicPdfDocumentSession.openFromUri(context, uri)
            }.onSuccess { newSession ->
                pdfSession?.close()
                pdfSession = newSession
                currentPageIndex = 0
                scale = 1f
                offset = Offset.Zero
                onShowToast("Esquemático cargado: ${newSession.displayName} (${newSession.pageCount} págs.)")
            }.onFailure { err ->
                loadError = err.localizedMessage ?: "No se pudo abrir el archivo PDF."
            }
            isOpeningPdf = false
        }
    }

    LaunchedEffect(pdfSession, currentPageIndex) {
        val session = pdfSession ?: return@LaunchedEffect
        isRenderingPage = true
        scale = 1f
        offset = Offset.Zero
        currentPageBitmap = session.renderPage(currentPageIndex)
        isRenderingPage = false
    }

    fun clampOffset(raw: Offset, targetScale: Float, size: IntSize): Offset {
        if (targetScale <= 1f || size.width == 0 || size.height == 0) return Offset.Zero
        val maxX = (size.width * (targetScale - 1f)) / 2f
        val maxY = (size.height * (targetScale - 1f)) / 2f
        return Offset(
            x = raw.x.coerceIn(-maxX, maxX),
            y = raw.y.coerceIn(-maxY, maxY)
        )
    }

    fun launchBrowserSchematicSearch(code: String) {
        val query = code.trim()
        if (query.isBlank()) {
            onShowToast("Escribe un código de placa (ej. LA-K051P) para buscar su esquema PDF.")
            return
        }
        val searchUrl = "https://www.google.com/search?q=" + Uri.encode("$query schematic boardview pdf")
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(searchUrl)))
        }.onFailure {
            onShowToast("No se pudo abrir el navegador para buscar el esquema.")
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 900.dp)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Control Header
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.5f)),
                colors = CardDefaults.cardColors(containerColor = SlateCard)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = CyanAccent)
                            Column {
                                Text(
                                    text = "📐 Visor y Analizador de Esquemáticos",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = pdfSession?.let { "${it.displayName} · ${it.pageCount} páginas" }
                                        ?: "Abre un esquemático .pdf local para hacer zoom y analizarlo con Gemini",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Button(
                            onClick = { openPdfLauncher.launch(arrayOf("application/pdf")) },
                            enabled = !isOpeningPdf,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyanAccent,
                                contentColor = SlateBg
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("open_schematic_pdf_button")
                        ) {
                            Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (pdfSession == null) "Abrir PDF" else "Cambiar",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }

                    // Page navigation & Zoom toolbar when a PDF is loaded
                    val session = pdfSession
                    if (session != null) {
                        HorizontalDivider(color = SlateBorder)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                IconButton(
                                    onClick = { if (currentPageIndex > 0) currentPageIndex -= 1 },
                                    enabled = currentPageIndex > 0,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("pdf_prev_page_btn")
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                        contentDescription = "Página anterior",
                                        tint = if (currentPageIndex > 0) CyanAccent else TextSecondary
                                    )
                                }

                                OutlinedButton(
                                    onClick = { showJumpDialog = true },
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.6f)),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = LabCodeBg,
                                        contentColor = CyanAccent
                                    ),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("pdf_jump_page_btn")
                                ) {
                                    Text(
                                        text = "Pág. ${currentPageIndex + 1} / ${session.pageCount}",
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp
                                    )
                                }

                                IconButton(
                                    onClick = { if (currentPageIndex < session.pageCount - 1) currentPageIndex += 1 },
                                    enabled = currentPageIndex < session.pageCount - 1,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("pdf_next_page_btn")
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = "Página siguiente",
                                        tint = if (currentPageIndex < session.pageCount - 1) CyanAccent else TextSecondary
                                    )
                                }
                            }

                            // Zoom Controls (- / 1x / +)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        val next = (scale - 0.6f).coerceIn(1f, 6f)
                                        scale = next
                                        offset = clampOffset(offset, next, viewportSize)
                                    },
                                    enabled = scale > 1f,
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        Icons.Default.ZoomOut,
                                        contentDescription = "Alejar esquemático",
                                        tint = if (scale > 1f) TextPrimary else TextSecondary
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        scale = 1f
                                        offset = Offset.Zero
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        Icons.Default.CenterFocusStrong,
                                        contentDescription = "Restablecer zoom",
                                        tint = if (scale > 1.05f) AmberAccent else TextSecondary
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val next = (scale + 0.7f).coerceIn(1f, 6f)
                                        scale = next
                                        offset = clampOffset(offset, next, viewportSize)
                                    },
                                    enabled = scale < 6f,
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        Icons.Default.ZoomIn,
                                        contentDescription = "Acercar esquemático",
                                        tint = if (scale < 6f) CyanAccent else TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Main Interactive PDF Canvas Viewport OR Empty Onboarding State
            val session = pdfSession
            if (session == null) {
                EmptySchematicViewerCard(
                    boardCode = quickBoardSearchText,
                    onBoardCodeChange = { quickBoardSearchText = it },
                    isOpeningPdf = isOpeningPdf,
                    loadError = loadError,
                    onOpenPdfClick = { openPdfLauncher.launch(arrayOf("application/pdf")) },
                    onSearchWebClick = { launchBrowserSchematicSearch(quickBoardSearchText) },
                    modifier = Modifier.weight(1f)
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF0A0F1A))
                        .clipToBounds()
                        .onSizeChanged { viewportSize = it }
                        .pointerInput(currentPageIndex) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val newScale = (scale * zoom).coerceIn(1f, 6f)
                                val newOffset = clampOffset(offset + pan, newScale, viewportSize)
                                scale = newScale
                                offset = newOffset
                            }
                        }
                        .pointerInput(currentPageIndex) {
                            detectTapGestures(
                                onDoubleTap = {
                                    if (scale > 1.2f) {
                                        scale = 1f
                                        offset = Offset.Zero
                                    } else {
                                        scale = 2.6f
                                        offset = Offset.Zero
                                    }
                                }
                            )
                        }
                        .testTag("schematic_pdf_viewport")
                ) {
                    val bmp = currentPageBitmap
                    if (bmp != null) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Esquemático PDF página ${currentPageIndex + 1} de ${session.pageCount}",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                    translationX = offset.x
                                    translationY = offset.y
                                }
                        )
                    }

                    if (isRenderingPage) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(SlateBg.copy(alpha = 0.55f)),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = CyanAccent)
                        }
                    }

                    // Top-left live Zoom / Crop Mode indicator badge
                    Surface(
                        color = SlateBg.copy(alpha = 0.86f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, if (scale > 1.15f) EmeraldAccent else LabCodeBorder),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = if (scale > 1.15f) {
                                "🔍 ${String.format("%.1fx", scale)} · IA analizará este recorte"
                            } else {
                                "📄 1.0x · Pellizca o doble toque para zoom"
                            },
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (scale > 1.15f) EmeraldAccent else TextPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    // Floating Action Button: "✨ Explicar Circuito Actual con IA"
                    val isBusy = aiState is SchematicAiUiState.Analyzing
                    ExtendedFloatingActionButton(
                        onClick = {
                            val pageBmp = currentPageBitmap
                            if (pageBmp == null || isBusy) return@ExtendedFloatingActionButton
                            val (targetBmp, isCropped) = SchematicPdfDocumentSession.captureVisibleRegionBitmap(
                                pageBitmap = pageBmp,
                                containerSize = viewportSize,
                                scale = scale,
                                offset = offset
                            )
                            onAnalyzeBitmap(
                                targetBmp,
                                currentPageIndex + 1,
                                session.pageCount,
                                session.displayName,
                                isCropped
                            )
                        },
                        containerColor = EmeraldAccent,
                        contentColor = SlateBg,
                        icon = {
                            if (isBusy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = SlateBg,
                                    strokeWidth = 2.2.dp
                                )
                            } else {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null)
                            }
                        },
                        text = {
                            Text(
                                text = when {
                                    isBusy -> "Analizando circuito..."
                                    scale > 1.15f -> "✨ Explicar Recorte con IA"
                                    else -> "✨ Explicar Circuito Actual con IA"
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                            .testTag("explain_schematic_ai_fab")
                    )
                }
            }

            // Streaming / Ready Gemini Vision Explanation Panel
            AnimatedVisibility(visible = aiState !is SchematicAiUiState.Idle) {
                SchematicAiExplanationCard(
                    state = aiState,
                    skillLevel = skillLevel,
                    equipmentMode = equipmentMode,
                    onCopyText = { text ->
                        clipboard.setText(AnnotatedString(text))
                        onShowToast("Explicación del circuito copiada")
                    },
                    onCopyToken = { value, toast ->
                        clipboard.setText(AnnotatedString(value))
                        onShowToast(toast)
                    },
                    onDismiss = onClearAiAnalysis
                )
            }
        }
    }

    // Fast Page Jump Dialog
    if (showJumpDialog && pdfSession != null) {
        val total = pdfSession!!.pageCount
        var pageDraft by remember { mutableStateOf("${currentPageIndex + 1}") }
        AlertDialog(
            onDismissRequest = { showJumpDialog = false },
            containerColor = SlateCard,
            titleContentColor = CyanAccent,
            textContentColor = TextPrimary,
            title = { Text("Saltar a Página del Esquemático") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Ingresa un número de página entre 1 y $total:",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = pageDraft,
                        onValueChange = { pageDraft = it.filter(Char::isDigit).take(4) },
                        label = { Text("Número de página") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanAccent,
                            unfocusedBorderColor = SlateBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pdf_jump_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(1, (total / 2).coerceAtLeast(1), total).distinct().forEach { preset ->
                            OutlinedButton(
                                onClick = {
                                    currentPageIndex = (preset - 1).coerceIn(0, total - 1)
                                    showJumpDialog = false
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp),
                                border = BorderStroke(1.dp, LabCodeBorder),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = CyanAccent)
                            ) {
                                Text("Pág. $preset", fontSize = 11.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val target = pageDraft.toIntOrNull()
                        if (target != null && target in 1..total) {
                            currentPageIndex = target - 1
                            showJumpDialog = false
                        } else {
                            onShowToast("Ingresa una página válida entre 1 y $total.")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = SlateBg)
                ) {
                    Text("Ir", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showJumpDialog = false }) {
                    Text("Cancelar", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun EmptySchematicViewerCard(
    boardCode: String,
    onBoardCodeChange: (String) -> Unit,
    isOpeningPdf: Boolean,
    loadError: String?,
    onOpenPdfClick: () -> Unit,
    onSearchWebClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, SlateBorder),
        colors = CardDefaults.cardColors(containerColor = SlateCard)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.PictureAsPdf,
                contentDescription = null,
                tint = CyanAccent,
                modifier = Modifier.size(44.dp)
            )
            Text(
                text = "Analiza tus Esquemáticos PDF en Mesa",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Abre cualquier archivo .pdf desde tu teléfono, haz zoom sobre un circuito (entrada 19V, Buck 3.3V/5V, BIOS, VCore) y pulsa '✨ Explicar Circuito Actual con IA' para conocer los puntos VIN, EN, VOUT, GND y dónde poner tus puntas.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            if (!loadError.isNullOrBlank()) {
                Surface(
                    color = CoralError.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CoralError.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = loadError,
                        style = MaterialTheme.typography.bodySmall,
                        color = CoralError,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Button(
                onClick = onOpenPdfClick,
                enabled = !isOpeningPdf,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("empty_open_schematic_pdf_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = SlateBg),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isOpeningPdf) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = SlateBg, strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Cargando PDF...", fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Default.FolderOpen, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("📂 Seleccionar Esquemático PDF del Teléfono", fontWeight = FontWeight.Bold)
                }
            }

            HorizontalDivider(color = SlateBorder)

            // Built-in quick browser search right here too
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "¿Aún no tienes el esquemático descargado?",
                    style = MaterialTheme.typography.labelLarge,
                    color = AmberAccent,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = boardCode,
                    onValueChange = onBoardCodeChange,
                    label = { Text("Código de placa madre") },
                    placeholder = { Text("Ej: LA-K051P, NM-D471, DA0X8AMB6D0") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AmberAccent,
                        unfocusedBorderColor = SlateBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = onSearchWebClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("viewer_search_schematic_web_btn"),
                    border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AmberAccent),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("🔎 Buscar Esquema PDF en Navegador", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SchematicAiExplanationCard(
    state: SchematicAiUiState,
    skillLevel: TechSkillLevel,
    equipmentMode: TechEquipmentMode,
    onCopyText: (String) -> Unit,
    onCopyToken: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 310.dp)
            .testTag("schematic_ai_explanation_card"),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.2.dp, EmeraldAccent.copy(alpha = 0.65f)),
        colors = CardDefaults.cardColors(containerColor = SlateCardElevated)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(18.dp))
                    val headerText = when (state) {
                        is SchematicAiUiState.Analyzing -> "Analizando Pág. ${state.pageNumber}${if (state.isCroppedRegion) " (Recorte)" else ""}..."
                        is SchematicAiUiState.Ready -> "✨ Circuito Pág. ${state.pageNumber}${if (state.isCroppedRegion) " (Recorte)" else ""}"
                        is SchematicAiUiState.Error -> "Error al analizar circuito"
                        SchematicAiUiState.Idle -> ""
                    }
                    Text(
                        text = headerText,
                        style = MaterialTheme.typography.titleSmall,
                        color = EmeraldAccent,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (state is SchematicAiUiState.Ready) {
                        IconButton(
                            onClick = { onCopyText(state.explanationText) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copiar explicación", tint = CyanAccent, modifier = Modifier.size(18.dp))
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar panel IA", tint = TextSecondary, modifier = Modifier.size(18.dp))
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TechMonospaceBadge(
                    text = skillLevel.badgeText,
                    accentColor = if (skillLevel == TechSkillLevel.APPRENTICE) EmeraldAccent else AmberAccent,
                    showCopyIcon = false
                )
                TechMonospaceBadge(
                    text = if (equipmentMode == TechEquipmentMode.MULTIMETER_AND_CHARGER) "🧰 Solo Multímetro" else "🔬 Taller Completo",
                    accentColor = CyanAccent,
                    showCopyIcon = false
                )
            }

            HorizontalDivider(color = LabCodeBorder)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                when (state) {
                    is SchematicAiUiState.Idle -> Unit
                    is SchematicAiUiState.Analyzing -> {
                        if (state.partialText.isBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(vertical = 8.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = EmeraldAccent, strokeWidth = 2.dp)
                                Text(
                                    text = "Leyendo integrados, pines VIN/EN/VOUT/GND y puntos de medición con Gemini Vision...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        } else {
                            TechnicalRichContent(
                                text = state.partialText,
                                accentColor = EmeraldAccent,
                                showProbabilityBars = false,
                                showQuickCopyTokens = true,
                                onCopyText = onCopyToken
                            )
                        }
                    }

                    is SchematicAiUiState.Ready -> {
                        TechnicalRichContent(
                            text = state.explanationText,
                            accentColor = EmeraldAccent,
                            showProbabilityBars = false,
                            showQuickCopyTokens = true,
                            onCopyText = onCopyToken
                        )
                    }

                    is SchematicAiUiState.Error -> {
                        com.example.ui.components.ApiKeyErrorBanner(message = state.message)
                    }
                }
            }
        }
    }
}
