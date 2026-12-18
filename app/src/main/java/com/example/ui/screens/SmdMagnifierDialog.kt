package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.view.MotionEvent
import android.view.View
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.Preview
import androidx.camera.core.ZoomState
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.compose.LocalLifecycleOwner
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
import java.util.Locale

private enum class MagnifierFilterMode(val label: String) {
    NORMAL("Normal"),
    HIGH_CONTRAST("Alto Contraste B&N"),
    INVERTED_ETCH("Grabado Inverso")
}

@Composable
fun SmdMagnifierDialog(
    onDismiss: () -> Unit,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) {
            onShowToast("Se requiere permiso de cámara para usar la Lupa SMD.")
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = SlateBg
        ) {
            if (!hasCameraPermission) {
                PermissionNeededScreen(
                    onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    onDismiss = onDismiss
                )
            } else {
                SmdMagnifierCameraView(
                    onDismiss = onDismiss,
                    onShowToast = onShowToast
                )
            }
        }
    }
}

@Composable
private fun PermissionNeededScreen(
    onRequestPermission: () -> Unit,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = SlateCard,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = null,
                    tint = CyanAccent,
                    modifier = Modifier.size(44.dp)
                )
                Text(
                    text = "Lupa SMD Macro",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Necesitamos acceso a la cámara trasera para ampliar matrículas diminutas de chips, activar la linterna y aplicar filtros de contraste.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SlateBorder,
                            contentColor = TextPrimary
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cerrar")
                    }
                    Button(
                        onClick = onRequestPermission,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyanAccent,
                            contentColor = SlateBg
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("magnifier_grant_camera_button")
                    ) {
                        Text("Permitir Cámara", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SmdMagnifierCameraView(
    onDismiss: () -> Unit,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }
    var camera by remember { mutableStateOf<Camera?>(null) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var hasFlash by remember { mutableStateOf(false) }
    var torchEnabled by remember { mutableStateOf(false) }
    var linearZoom by remember { mutableFloatStateOf(0.25f) }
    var currentZoomRatio by remember { mutableFloatStateOf(1f) }
    var minZoomRatio by remember { mutableFloatStateOf(1f) }
    var maxZoomRatio by remember { mutableFloatStateOf(4f) }
    var filterMode by remember { mutableStateOf(MagnifierFilterMode.NORMAL) }
    var frozenBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var frozenDigitalZoom by remember { mutableFloatStateOf(0f) }
    var frozenPanOffset by remember { mutableStateOf(Offset.Zero) }
    val isFrozen = frozenBitmap != null

    val filterPaint = remember(filterMode) {
        buildFilterPaint(filterMode)
    }
    val composeColorFilter = remember(filterMode) {
        buildComposeColorFilter(filterMode)
    }

    DisposableEffect(lifecycleOwner, previewViewRef) {
        val previewView = previewViewRef
        if (previewView == null) {
            return@DisposableEffect onDispose {}
        }

        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        var boundProvider: ProcessCameraProvider? = null
        var zoomLiveData: androidx.lifecycle.LiveData<ZoomState>? = null
        val zoomObserver = Observer<ZoomState> { state ->
            currentZoomRatio = state.zoomRatio
            minZoomRatio = state.minZoomRatio
            maxZoomRatio = state.maxZoomRatio
        }

        cameraProviderFuture.addListener({
            runCatching {
                val provider = cameraProviderFuture.get()
                boundProvider = provider
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                provider.unbindAll()
                val boundCamera = provider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview
                )
                camera = boundCamera
                hasFlash = boundCamera.cameraInfo.hasFlashUnit()
                zoomLiveData = boundCamera.cameraInfo.zoomState.also { ld ->
                    ld.observe(lifecycleOwner, zoomObserver)
                }
                boundCamera.cameraControl.setLinearZoom(linearZoom)
                cameraError = null
            }.onFailure { err ->
                cameraError = err.localizedMessage ?: "No se pudo iniciar la cámara trasera."
            }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            runCatching {
                zoomLiveData?.removeObserver(zoomObserver)
                camera?.cameraControl?.enableTorch(false)
                boundProvider?.unbindAll()
            }
            camera = null
        }
    }

    LaunchedEffect(torchEnabled, camera, hasFlash) {
        val cam = camera ?: return@LaunchedEffect
        if (hasFlash) {
            cam.cameraControl.enableTorch(torchEnabled)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (cameraError != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    color = SlateCard,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CoralError.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Cámara no disponible",
                            style = MaterialTheme.typography.titleSmall,
                            color = CoralError,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = cameraError ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    PreviewView(ctx).apply {
                        implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                        scaleType = PreviewView.ScaleType.FILL_CENTER
                        setOnTouchListener { v, event ->
                            if (event.action == MotionEvent.ACTION_UP) {
                                val point = meteringPointFactory.createPoint(event.x, event.y)
                                camera?.cameraControl?.startFocusAndMetering(
                                    FocusMeteringAction.Builder(point).build()
                                )
                                v.performClick()
                            }
                            true
                        }
                        previewViewRef = this
                    }
                },
                update = { view ->
                    if (filterPaint == null) {
                        view.setLayerType(View.LAYER_TYPE_NONE, null)
                    } else {
                        view.setLayerType(View.LAYER_TYPE_HARDWARE, filterPaint)
                    }
                }
            )

            // Frozen frame overlay (supports live contrast filters, digital zoom, and drag panning)
            frozenBitmap?.let { snap ->
                val scaleFactor = 1f + (frozenDigitalZoom * 3f)
                Image(
                    bitmap = snap.asImageBitmap(),
                    contentDescription = "Imagen congelada de la placa SMD",
                    contentScale = ContentScale.Crop,
                    colorFilter = composeColorFilter,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(SlateBg)
                        .pointerInput(scaleFactor) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                if (scaleFactor > 1.02f) {
                                    val maxOffsetX = (size.width * (scaleFactor - 1f)) / 2f
                                    val maxOffsetY = (size.height * (scaleFactor - 1f)) / 2f
                                    frozenPanOffset = Offset(
                                        x = (frozenPanOffset.x + dragAmount.x).coerceIn(-maxOffsetX, maxOffsetX),
                                        y = (frozenPanOffset.y + dragAmount.y).coerceIn(-maxOffsetY, maxOffsetY)
                                    )
                                }
                            }
                        }
                        .graphicsLayer {
                            scaleX = scaleFactor
                            scaleY = scaleFactor
                            translationX = frozenPanOffset.x
                            translationY = frozenPanOffset.y
                        }
                )
            }

            // Subtle Precision Lab targeting reticle in center (hidden when frozen for clean reading)
            if (!isFrozen) {
                Canvas(
                    modifier = Modifier
                        .size(128.dp)
                        .align(Alignment.Center)
                ) {
                    val stroke = 2.dp.toPx()
                    val corner = 18.dp.toPx()
                    val reticleColor = CyanAccent.copy(alpha = 0.72f)
                    // Top-left
                    drawLine(reticleColor, Offset(0f, 0f), Offset(corner, 0f), stroke)
                    drawLine(reticleColor, Offset(0f, 0f), Offset(0f, corner), stroke)
                    // Top-right
                    drawLine(reticleColor, Offset(size.width, 0f), Offset(size.width - corner, 0f), stroke)
                    drawLine(reticleColor, Offset(size.width, 0f), Offset(size.width, corner), stroke)
                    // Bottom-left
                    drawLine(reticleColor, Offset(0f, size.height), Offset(corner, size.height), stroke)
                    drawLine(reticleColor, Offset(0f, size.height), Offset(0f, size.height - corner), stroke)
                    // Bottom-right
                    drawLine(reticleColor, Offset(size.width, size.height), Offset(size.width - corner, size.height), stroke)
                    drawLine(reticleColor, Offset(size.width, size.height), Offset(size.width, size.height - corner), stroke)
                }
            }
        }

        // Top HUD bar
        Surface(
            color = SlateCard.copy(alpha = 0.88f),
            border = BorderStroke(1.dp, SlateBorder),
            shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.ZoomIn, contentDescription = null, tint = CyanAccent)
                    Column {
                        Text(
                            text = "Lupa SMD Macro",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isFrozen) "Foto congelada · Arrastra para mover" else "Toca la placa para enfocar matrícula",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isFrozen) AmberAccent else TextSecondary
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = LabCodeBg,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, if (isFrozen) AmberAccent.copy(alpha = 0.6f) else LabCodeBorder)
                    ) {
                        val displayZoom = if (isFrozen) 1f + (frozenDigitalZoom * 3f) else currentZoomRatio
                        Text(
                            text = if (isFrozen) {
                                String.format(Locale.US, "PAUSA %.1fx", displayZoom)
                            } else {
                                String.format(Locale.US, "%.1fx", displayZoom)
                            },
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isFrozen) AmberAccent else EmeraldAccent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            if (hasFlash) {
                                torchEnabled = !torchEnabled
                            } else {
                                onShowToast("Este dispositivo no reporta flash trasero disponible.")
                            }
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("magnifier_torch_button")
                    ) {
                        Icon(
                            imageVector = if (torchEnabled) Icons.Default.FlashlightOn else Icons.Default.FlashlightOff,
                            contentDescription = if (torchEnabled) "Apagar linterna" else "Encender linterna",
                            tint = if (torchEnabled) AmberAccent else TextPrimary
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("magnifier_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cerrar Lupa SMD",
                            tint = TextPrimary
                        )
                    }
                }
            }
        }

        // Bottom HUD controls (Contrast Filters + Zoom Slider & Presets)
        Surface(
            color = SlateCard.copy(alpha = 0.92f),
            border = BorderStroke(1.dp, SlateBorder),
            shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Primary Quick Actions: Flashlight + Freeze/Resume Frame
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (hasFlash) {
                                torchEnabled = !torchEnabled
                            } else {
                                onShowToast("Este dispositivo no reporta flash trasero disponible.")
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (torchEnabled) AmberAccent else SlateBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (torchEnabled) AmberAccent.copy(alpha = 0.16f) else LabCodeBg,
                            contentColor = if (torchEnabled) AmberAccent else TextPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("magnifier_bottom_torch_button")
                    ) {
                        Icon(
                            imageVector = if (torchEnabled) Icons.Default.FlashlightOn else Icons.Default.FlashlightOff,
                            contentDescription = if (torchEnabled) "Apagar linterna" else "Encender linterna",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (torchEnabled) "Linterna ON" else "Linterna",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = {
                            if (isFrozen) {
                                frozenBitmap = null
                                frozenDigitalZoom = 0f
                                frozenPanOffset = Offset.Zero
                            } else {
                                val captured = previewViewRef?.bitmap
                                if (captured != null) {
                                    frozenBitmap = captured
                                    frozenDigitalZoom = 0f
                                    frozenPanOffset = Offset.Zero
                                } else {
                                    onShowToast("Espera a que la vista previa esté lista para congelar.")
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isFrozen) AmberAccent else EmeraldAccent,
                            contentColor = SlateBg
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("magnifier_freeze_button")
                    ) {
                        Icon(
                            imageVector = if (isFrozen) Icons.Default.PlayArrow else Icons.Default.Pause,
                            contentDescription = if (isFrozen) "Reanudar cámara" else "Congelar foto",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isFrozen) "Reanudar" else "Congelar foto",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.Contrast, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(16.dp))
                    Text(
                        text = "Filtro de Lectura de Chips",
                        style = MaterialTheme.typography.labelMedium,
                        color = CyanAccent,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MagnifierFilterMode.entries.forEach { mode ->
                        FilterChip(
                            selected = filterMode == mode,
                            onClick = { filterMode = mode },
                            label = { Text(mode.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyanAccent,
                                selectedLabelColor = SlateBg,
                                containerColor = LabCodeBg,
                                labelColor = TextPrimary
                            )
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isFrozen) "Zoom Digital (Foto Pausada)" else "Zoom Óptico / Digital",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = if (isFrozen) {
                            String.format(Locale.US, "%.1fx (Máx 4.0x)", 1f + (frozenDigitalZoom * 3f))
                        } else {
                            String.format(Locale.US, "%.1fx (Máx %.1fx)", currentZoomRatio, maxZoomRatio)
                        },
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberAccent
                    )
                }

                Slider(
                    value = if (isFrozen) frozenDigitalZoom else linearZoom,
                    onValueChange = { value ->
                        if (isFrozen) {
                            frozenDigitalZoom = value
                            if (value <= 0.02f) frozenPanOffset = Offset.Zero
                        } else {
                            linearZoom = value
                            camera?.cameraControl?.setLinearZoom(value)
                        }
                    },
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = if (isFrozen) AmberAccent else CyanAccent,
                        activeTrackColor = if (isFrozen) AmberAccent else CyanAccent,
                        inactiveTrackColor = SlateBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("magnifier_zoom_slider")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val presets = listOf(0f to "1x", 0.35f to "Media", 0.65f to "Macro+", 1f to "Máx")
                    val activeSliderVal = if (isFrozen) frozenDigitalZoom else linearZoom
                    presets.forEach { (presetLinear, title) ->
                        FilterChip(
                            selected = kotlin.math.abs(activeSliderVal - presetLinear) < 0.08f,
                            onClick = {
                                if (isFrozen) {
                                    frozenDigitalZoom = presetLinear
                                    if (presetLinear == 0f) frozenPanOffset = Offset.Zero
                                } else {
                                    linearZoom = presetLinear
                                    camera?.cameraControl?.setLinearZoom(presetLinear)
                                }
                            },
                            label = { Text(title, fontFamily = FontFamily.Monospace) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldAccent,
                                selectedLabelColor = SlateBg,
                                containerColor = LabCodeBg,
                                labelColor = TextSecondary
                            )
                        )
                    }
                }
            }
        }
    }
}

private fun buildFilterPaint(mode: MagnifierFilterMode): Paint? {
    if (mode == MagnifierFilterMode.NORMAL) return null

    val grayscale = ColorMatrix().apply { setSaturation(0f) }
    val contrastMatrix = when (mode) {
        MagnifierFilterMode.HIGH_CONTRAST -> {
            val c = 2.4f
            val t = (-0.5f * c + 0.5f) * 255f
            ColorMatrix(
                floatArrayOf(
                    c, 0f, 0f, 0f, t,
                    0f, c, 0f, 0f, t,
                    0f, 0f, c, 0f, t,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        }
        MagnifierFilterMode.INVERTED_ETCH -> {
            val c = -2.1f
            val t = (-0.5f * c + 0.5f) * 255f
            ColorMatrix(
                floatArrayOf(
                    c, 0f, 0f, 0f, t,
                    0f, c, 0f, 0f, t,
                    0f, 0f, c, 0f, t,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        }
        MagnifierFilterMode.NORMAL -> ColorMatrix()
    }
    grayscale.postConcat(contrastMatrix)
    return Paint().apply {
        colorFilter = ColorMatrixColorFilter(grayscale)
    }
}

private fun buildComposeColorFilter(mode: MagnifierFilterMode): ColorFilter? {
    if (mode == MagnifierFilterMode.NORMAL) return null
    val grayscale = ColorMatrix().apply { setSaturation(0f) }
    val contrastMatrix = when (mode) {
        MagnifierFilterMode.HIGH_CONTRAST -> {
            val c = 2.4f
            val t = (-0.5f * c + 0.5f) * 255f
            ColorMatrix(
                floatArrayOf(
                    c, 0f, 0f, 0f, t,
                    0f, c, 0f, 0f, t,
                    0f, 0f, c, 0f, t,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        }
        MagnifierFilterMode.INVERTED_ETCH -> {
            val c = -2.1f
            val t = (-0.5f * c + 0.5f) * 255f
            ColorMatrix(
                floatArrayOf(
                    c, 0f, 0f, 0f, t,
                    0f, c, 0f, 0f, t,
                    0f, 0f, c, 0f, t,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        }
        MagnifierFilterMode.NORMAL -> ColorMatrix()
    }
    grayscale.postConcat(contrastMatrix)
    return ColorFilter.colorMatrix(androidx.compose.ui.graphics.ColorMatrix(grayscale.array))
}
