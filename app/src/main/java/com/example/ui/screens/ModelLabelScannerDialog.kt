package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.view.MotionEvent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.core.ZoomState
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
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
import kotlinx.coroutines.delay
import java.io.File
import java.util.Locale
import java.util.concurrent.TimeUnit

@Composable
fun ModelLabelScannerDialog(
    onImageReady: (Uri) -> Unit,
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
            onShowToast("Sin permiso de cámara. Puedes elegir una foto de galería desde aquí.")
        }
    }

    val galleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onImageReady(uri)
        }
    }

    val launchGalleryPicker = {
        galleryPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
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
                ScannerPermissionNeededScreen(
                    onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    onPickFromGallery = launchGalleryPicker,
                    onDismiss = onDismiss
                )
            } else {
                ModelLabelCameraScannerContent(
                    onImageReady = onImageReady,
                    onPickFromGallery = launchGalleryPicker,
                    onDismiss = onDismiss,
                    onShowToast = onShowToast
                )
            }
        }
    }
}

@Composable
private fun ScannerPermissionNeededScreen(
    onRequestPermission: () -> Unit,
    onPickFromGallery: () -> Unit,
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
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.QrCodeScanner,
                    contentDescription = null,
                    tint = CyanAccent,
                    modifier = Modifier.size(44.dp)
                )
                Text(
                    text = "Escáner Óptico de Etiquetas",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Otorga permiso de cámara para encuadrar etiquetas traseras con zoom macro y linterna, o elige una fotografía tomada previamente desde tu galería.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Button(
                    onClick = onRequestPermission,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyanAccent,
                        contentColor = SlateBg
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("label_scanner_grant_camera_button")
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Permitir Cámara", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onPickFromGallery,
                    border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldAccent),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("label_scanner_permission_gallery_button")
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("🖼️ Elegir Foto de Galería", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onDismiss,
                    border = BorderStroke(1.dp, SlateBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text("Cancelar")
                }
            }
        }
    }
}

@Composable
private fun ModelLabelCameraScannerContent(
    onImageReady: (Uri) -> Unit,
    onPickFromGallery: () -> Unit,
    onDismiss: () -> Unit,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }
    var camera by remember { mutableStateOf<Camera?>(null) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var hasFlash by remember { mutableStateOf(false) }
    var torchEnabled by remember { mutableStateOf(false) }
    var isCapturing by remember { mutableStateOf(false) }

    // Zoom state constrained cleanly to 1.0x - 4.0x (within hardware capabilities)
    var sliderZoomRatio by remember { mutableFloatStateOf(1.5f) }
    var currentZoomRatio by remember { mutableFloatStateOf(1.0f) }
    var minHardwareZoom by remember { mutableFloatStateOf(1.0f) }
    var maxHardwareZoom by remember { mutableFloatStateOf(4.0f) }

    // Tap-to-focus visual reticle state
    var focusTapOffset by remember { mutableStateOf<Offset?>(null) }
    var focusTapCounter by remember { mutableStateOf(0) }

    LaunchedEffect(focusTapCounter) {
        if (focusTapOffset != null) {
            delay(1100L)
            focusTapOffset = null
        }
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
            minHardwareZoom = state.minZoomRatio.coerceAtLeast(1.0f)
            maxHardwareZoom = state.maxZoomRatio.coerceAtLeast(1.0f)
        }

        cameraProviderFuture.addListener({
            runCatching {
                val provider = cameraProviderFuture.get()
                boundProvider = provider

                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val captureUseCase = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                    .setFlashMode(ImageCapture.FLASH_MODE_OFF)
                    .build()

                provider.unbindAll()
                val boundCamera = provider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    captureUseCase
                )
                camera = boundCamera
                imageCapture = captureUseCase
                hasFlash = boundCamera.cameraInfo.hasFlashUnit()
                zoomLiveData = boundCamera.cameraInfo.zoomState.also { ld ->
                    ld.observe(lifecycleOwner, zoomObserver)
                }

                val hwMax = boundCamera.cameraInfo.zoomState.value?.maxZoomRatio ?: 4.0f
                val hwMin = boundCamera.cameraInfo.zoomState.value?.minZoomRatio ?: 1.0f
                val initialZoom = sliderZoomRatio.coerceIn(hwMin, minOf(hwMax, 4.0f).coerceAtLeast(hwMin))
                boundCamera.cameraControl.setZoomRatio(initialZoom)
                cameraError = null
            }.onFailure { err ->
                cameraError = err.localizedMessage ?: "No se pudo abrir la cámara trasera."
            }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            runCatching {
                zoomLiveData?.removeObserver(zoomObserver)
                camera?.cameraControl?.enableTorch(false)
                boundProvider?.unbindAll()
            }
            camera = null
            imageCapture = null
        }
    }

    LaunchedEffect(torchEnabled, camera, hasFlash) {
        val cam = camera ?: return@LaunchedEffect
        if (hasFlash) {
            cam.cameraControl.enableTorch(torchEnabled)
        }
    }

    val effectiveMaxZoom = minOf(maxHardwareZoom, 4.0f).coerceAtLeast(1.0f)
    val scanLineTransition = rememberInfiniteTransition(label = "label_scan_line")
    val scanProgress by scanLineTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scan_line_y"
    )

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
                        Text(
                            text = "Usa el botón inferior 'Elegir Foto de Galería' para analizar una fotografía existente.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyanAccent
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
                                val action = FocusMeteringAction.Builder(
                                    point,
                                    FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE
                                )
                                    .setAutoCancelDuration(3, TimeUnit.SECONDS)
                                    .build()
                                camera?.cameraControl?.startFocusAndMetering(action)
                                focusTapOffset = Offset(event.x, event.y)
                                focusTapCounter++
                                v.performClick()
                            }
                            true
                        }
                        previewViewRef = this
                    }
                }
            )

            // Rectangular Center Guide Frame + Scrim + Animated Scan Line + Tap-to-Focus Ring
            Canvas(modifier = Modifier.fillMaxSize()) {
                val frameWidth = size.width * 0.88f
                val frameHeight = (size.height * 0.25f).coerceIn(180.dp.toPx(), 260.dp.toPx())
                val left = (size.width - frameWidth) / 2f
                val top = (size.height - frameHeight) / 2f - 28.dp.toPx()
                val right = left + frameWidth
                val bottom = top + frameHeight

                val scrimColor = Color.Black.copy(alpha = 0.56f)
                // Top scrim
                drawRect(scrimColor, topLeft = Offset(0f, 0f), size = Size(size.width, top.coerceAtLeast(0f)))
                // Bottom scrim
                drawRect(scrimColor, topLeft = Offset(0f, bottom), size = Size(size.width, (size.height - bottom).coerceAtLeast(0f)))
                // Left scrim
                drawRect(scrimColor, topLeft = Offset(0f, top), size = Size(left.coerceAtLeast(0f), frameHeight))
                // Right scrim
                drawRect(scrimColor, topLeft = Offset(right, top), size = Size((size.width - right).coerceAtLeast(0f), frameHeight))

                // Subtle inner border
                drawRect(
                    color = CyanAccent.copy(alpha = 0.35f),
                    topLeft = Offset(left, top),
                    size = Size(frameWidth, frameHeight),
                    style = Stroke(width = 1.dp.toPx())
                )

                // Crisp Precision Lab corner brackets
                val cornerLen = 26.dp.toPx()
                val bracketStroke = 3.2.dp.toPx()
                // Top-left
                drawLine(CyanAccent, Offset(left, top), Offset(left + cornerLen, top), bracketStroke)
                drawLine(CyanAccent, Offset(left, top), Offset(left, top + cornerLen), bracketStroke)
                // Top-right
                drawLine(CyanAccent, Offset(right, top), Offset(right - cornerLen, top), bracketStroke)
                drawLine(CyanAccent, Offset(right, top), Offset(right, top + cornerLen), bracketStroke)
                // Bottom-left
                drawLine(CyanAccent, Offset(left, bottom), Offset(left + cornerLen, bottom), bracketStroke)
                drawLine(CyanAccent, Offset(left, bottom), Offset(left, bottom - cornerLen), bracketStroke)
                // Bottom-right
                drawLine(CyanAccent, Offset(right, bottom), Offset(right - cornerLen, bottom), bracketStroke)
                drawLine(CyanAccent, Offset(right, bottom), Offset(right, bottom - cornerLen), bracketStroke)

                // Animated horizontal scan guide
                val scanY = top + 10.dp.toPx() + (frameHeight - 20.dp.toPx()) * scanProgress
                drawLine(
                    color = EmeraldAccent.copy(alpha = 0.65f),
                    start = Offset(left + 12.dp.toPx(), scanY),
                    end = Offset(right - 12.dp.toPx(), scanY),
                    strokeWidth = 1.6.dp.toPx()
                )

                // Tap-to-focus visual ring
                focusTapOffset?.let { tap ->
                    val outerRadius = 28.dp.toPx()
                    val innerRadius = 6.dp.toPx()
                    drawCircle(
                        color = AmberAccent.copy(alpha = 0.92f),
                        radius = outerRadius,
                        center = tap,
                        style = Stroke(width = 2.dp.toPx())
                    )
                    drawCircle(
                        color = AmberAccent.copy(alpha = 0.85f),
                        radius = innerRadius,
                        center = tap,
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }
            }

            // Floating guide hint pill centered above the guide rectangle
            Surface(
                color = SlateBg.copy(alpha = 0.84f),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.5f)),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 290.dp)
            ) {
                Text(
                    text = "Encuadra etiqueta trasera o serigrafía · Toca para enfocar",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        // Top HUD Bar
        Surface(
            color = SlateCard.copy(alpha = 0.90f),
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = CyanAccent)
                    Column {
                        Text(
                            text = "Escanear Modelo / Placa",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Gemini Vision + respaldo ML Kit Offline",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldAccent
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        color = LabCodeBg,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, LabCodeBorder)
                    ) {
                        Text(
                            text = String.format(Locale.US, "%.1fx", currentZoomRatio),
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.labelMedium,
                            color = CyanAccent,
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
                            .testTag("label_scanner_top_torch_button")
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
                            .testTag("label_scanner_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cerrar escáner de modelo",
                            tint = TextPrimary
                        )
                    }
                }
            }
        }

        // Bottom Controls HUD: Zoom (1.0x - 4.0x) + Torch + Gallery + Capture
        Surface(
            color = SlateCard.copy(alpha = 0.94f),
            border = BorderStroke(1.dp, SlateBorder),
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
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
                // Zoom Header + Slider (1.0x - 4.0x)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Zoom Macro para Letras Pequeñas",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = String.format(Locale.US, "%.1fx / %.1fx", sliderZoomRatio, effectiveMaxZoom),
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberAccent,
                        fontWeight = FontWeight.Bold
                    )
                }

                Slider(
                    value = sliderZoomRatio.coerceIn(1.0f, effectiveMaxZoom),
                    onValueChange = { value ->
                        sliderZoomRatio = value
                        camera?.cameraControl?.setZoomRatio(value.coerceIn(minHardwareZoom, maxHardwareZoom))
                    },
                    valueRange = 1.0f..effectiveMaxZoom.coerceAtLeast(1.1f),
                    colors = SliderDefaults.colors(
                        thumbColor = CyanAccent,
                        activeTrackColor = CyanAccent,
                        inactiveTrackColor = SlateBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("label_scanner_zoom_slider")
                )

                // Quick Zoom Presets
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(1.0f, 2.0f, 3.0f, 4.0f)
                        .filter { it <= effectiveMaxZoom + 0.05f }
                        .forEach { preset ->
                            val clampedPreset = preset.coerceAtMost(effectiveMaxZoom)
                            FilterChip(
                                selected = kotlin.math.abs(sliderZoomRatio - clampedPreset) < 0.25f,
                                onClick = {
                                    sliderZoomRatio = clampedPreset
                                    camera?.cameraControl?.setZoomRatio(
                                        clampedPreset.coerceIn(minHardwareZoom, maxHardwareZoom)
                                    )
                                },
                                label = {
                                    Text(
                                        text = String.format(Locale.US, "%.0fx", preset),
                                        fontFamily = FontFamily.Monospace
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyanAccent,
                                    selectedLabelColor = SlateBg,
                                    containerColor = LabCodeBg,
                                    labelColor = TextSecondary
                                )
                            )
                        }
                }

                // Secondary Actions: Flashlight + Choose Photo from Gallery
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
                            .weight(0.9f)
                            .heightIn(min = 48.dp)
                            .testTag("label_scanner_torch_button")
                    ) {
                        Icon(
                            imageVector = if (torchEnabled) Icons.Default.FlashlightOn else Icons.Default.FlashlightOff,
                            contentDescription = if (torchEnabled) "Apagar linterna" else "Encender linterna",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (torchEnabled) "Linterna ON" else "Linterna",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }

                    OutlinedButton(
                        onClick = onPickFromGallery,
                        enabled = !isCapturing,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = LabCodeBg,
                            contentColor = EmeraldAccent
                        ),
                        modifier = Modifier
                            .weight(1.3f)
                            .heightIn(min = 48.dp)
                            .testTag("label_scanner_gallery_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoLibrary,
                            contentDescription = "Elegir foto de galería",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "🖼️ Elegir Foto de Galería",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }

                // Primary Capture Button
                Button(
                    onClick = {
                        val capture = imageCapture
                        if (capture == null) {
                            onShowToast("La cámara aún se está iniciando. Intenta de nuevo en un segundo.")
                            return@Button
                        }
                        if (isCapturing) return@Button
                        isCapturing = true
                        val outputFile = createLabelScanCacheFile(context)
                        val outputOptions = ImageCapture.OutputFileOptions.Builder(outputFile).build()
                        capture.takePicture(
                            outputOptions,
                            ContextCompat.getMainExecutor(context),
                            object : ImageCapture.OnImageSavedCallback {
                                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                                    isCapturing = false
                                    val savedUri = runCatching {
                                        FileProvider.getUriForFile(
                                            context,
                                            "${context.packageName}.fileprovider",
                                            outputFile
                                        )
                                    }.getOrElse { Uri.fromFile(outputFile) }
                                    onImageReady(savedUri)
                                }

                                override fun onError(exception: ImageCaptureException) {
                                    isCapturing = false
                                    onShowToast("Error al capturar foto: ${exception.localizedMessage ?: "intenta de nuevo"}")
                                }
                            }
                        )
                    },
                    enabled = !isCapturing && cameraError == null,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyanAccent,
                        contentColor = SlateBg
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("label_scanner_capture_button")
                ) {
                    if (isCapturing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = SlateBg,
                            strokeWidth = 2.5.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Text("Capturando etiqueta...", fontWeight = FontWeight.Bold)
                    } else {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Capturar foto de etiqueta",
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Capturar y Analizar Etiqueta", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private fun createLabelScanCacheFile(context: Context): File {
    val photosDir = File(context.cacheDir, "photos").apply { mkdirs() }
    return File(photosDir, "label_scan_${System.currentTimeMillis()}.jpg")
}
