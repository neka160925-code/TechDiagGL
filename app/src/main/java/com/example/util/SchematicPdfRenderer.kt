package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/**
 * Motor seguro y reutilizable de renderizado PDF nativo con Android PdfRenderer.
 * Copia el documento seleccionado mediante SAF (OpenDocument) a un archivo seekable en caché
 * para evitar errores en proveedores cloud/Descargas y renderiza páginas en alta nitidez en Dispatchers.IO.
 */
class SchematicPdfDocumentSession(
    private val cachedFile: File,
    private val pfd: ParcelFileDescriptor,
    private val renderer: PdfRenderer,
    val displayName: String
) {
    private val renderMutex = Mutex()
    val pageCount: Int get() = renderer.pageCount

    suspend fun renderPage(pageIndex: Int, maxDimensionPx: Int = 1850): Bitmap? =
        withContext(Dispatchers.IO) {
            renderMutex.withLock {
                if (pageIndex !in 0 until renderer.pageCount) return@withLock null
                runCatching {
                    renderer.openPage(pageIndex).use { page ->
                        val pw = page.width.coerceAtLeast(1)
                        val ph = page.height.coerceAtLeast(1)
                        val scale = (maxDimensionPx.toFloat() / maxOf(pw, ph).toFloat()).coerceIn(1f, 3.2f)
                        val bmpW = (pw * scale).toInt().coerceAtLeast(1)
                        val bmpH = (ph * scale).toInt().coerceAtLeast(1)

                        val bitmap = Bitmap.createBitmap(bmpW, bmpH, Bitmap.Config.ARGB_8888)
                        // White paper background so black schematic lines are razor sharp
                        Canvas(bitmap).drawColor(Color.WHITE)
                        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bitmap
                    }
                }.getOrNull()
            }
        }

    fun close() {
        runCatching { renderer.close() }
        runCatching { pfd.close() }
        runCatching { if (cachedFile.exists()) cachedFile.delete() }
    }

    companion object {
        suspend fun openFromUri(context: Context, uri: Uri): SchematicPdfDocumentSession =
            withContext(Dispatchers.IO) {
                val resolver = context.contentResolver
                val displayName = resolveDisplayName(context, uri)
                val cacheFile = File(context.cacheDir, "techdiag_schematic_${System.currentTimeMillis()}.pdf")

                resolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(cacheFile).use { output ->
                        input.copyTo(output)
                    }
                } ?: throw IllegalStateException("No se pudo abrir el archivo PDF seleccionado.")

                if (!cacheFile.exists() || cacheFile.length() == 0L) {
                    throw IllegalStateException("El archivo PDF está vacío o no se pudo leer.")
                }

                val pfd = ParcelFileDescriptor.open(cacheFile, ParcelFileDescriptor.MODE_READ_ONLY)
                val renderer = try {
                    PdfRenderer(pfd)
                } catch (e: Exception) {
                    runCatching { pfd.close() }
                    runCatching { cacheFile.delete() }
                    throw IllegalStateException("El archivo no es un PDF válido o está protegido con contraseña.")
                }

                if (renderer.pageCount <= 0) {
                    runCatching { renderer.close() }
                    runCatching { pfd.close() }
                    runCatching { cacheFile.delete() }
                    throw IllegalStateException("El documento PDF no contiene páginas.")
                }

                SchematicPdfDocumentSession(
                    cachedFile = cacheFile,
                    pfd = pfd,
                    renderer = renderer,
                    displayName = displayName
                )
            }

        private fun resolveDisplayName(context: Context, uri: Uri): String {
            return runCatching {
                context.contentResolver.query(
                    uri,
                    arrayOf(OpenableColumns.DISPLAY_NAME),
                    null,
                    null,
                    null
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else null
                    } else null
                }
            }.getOrNull()?.takeIf { it.isNotBlank() } ?: "esquematico.pdf"
        }

        /**
         * Extrae el recorte exacto visible en pantalla cuando el usuario hizo zoom/pan,
         * o devuelve la página completa si está en escala normal (<= 1.15x).
         */
        fun captureVisibleRegionBitmap(
            pageBitmap: Bitmap,
            containerSize: IntSize,
            scale: Float,
            offset: Offset
        ): Pair<Bitmap, Boolean> {
            if (scale <= 1.15f || containerSize.width <= 0 || containerSize.height <= 0) {
                return pageBitmap to false
            }

            val cw = containerSize.width.toFloat()
            val ch = containerSize.height.toFloat()
            val bw = pageBitmap.width.toFloat()
            val bh = pageBitmap.height.toFloat()

            val fitScale = minOf(cw / bw, ch / bh)
            val fittedW = bw * fitScale
            val fittedH = bh * fitScale
            val originX = (cw - fittedW) / 2f
            val originY = (ch - fittedH) / 2f
            val cx = cw / 2f
            val cy = ch / 2f

            val visMinX = (0f - cx - offset.x) / scale + cx
            val visMaxX = (cw - cx - offset.x) / scale + cx
            val visMinY = (0f - cy - offset.y) / scale + cy
            val visMaxY = (ch - cy - offset.y) / scale + cy

            val left = ((visMinX - originX) / fitScale).toInt().coerceIn(0, pageBitmap.width - 1)
            val top = ((visMinY - originY) / fitScale).toInt().coerceIn(0, pageBitmap.height - 1)
            val right = ((visMaxX - originX) / fitScale).toInt().coerceIn(left + 1, pageBitmap.width)
            val bottom = ((visMaxY - originY) / fitScale).toInt().coerceIn(top + 1, pageBitmap.height)

            val cropW = (right - left).coerceAtLeast(32).coerceAtMost(pageBitmap.width - left)
            val cropH = (bottom - top).coerceAtLeast(32).coerceAtMost(pageBitmap.height - top)

            return runCatching {
                Bitmap.createBitmap(pageBitmap, left, top, cropW, cropH) to true
            }.getOrElse {
                pageBitmap to false
            }
        }
    }
}
