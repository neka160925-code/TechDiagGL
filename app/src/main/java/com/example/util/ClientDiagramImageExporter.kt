package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.data.ClientExplainerData
import com.example.data.ClientLaptopStage
import java.io.File
import java.io.FileOutputStream

/**
 * Genera una imagen PNG limpia y educativa (1080x1350) del esquema de falla del equipo
 * y su explicación sencilla para compartir por WhatsApp vía Intent.ACTION_SEND.
 * No incluye precios, cobros ni presupuestos: 100% explicativo y demostrativo.
 */
object ClientDiagramImageExporter {

    fun exportFaultSchematicPng(
        context: Context,
        selectedFaultStage: ClientLaptopStage?
    ): Result<Uri> = runCatching {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Precision Lab Dark Graphite Palette
        val bgColor = Color.parseColor("#090D16")
        val cardColor = Color.parseColor("#111827")
        val borderColor = Color.parseColor("#1F2937")
        val codeBg = Color.parseColor("#0F172A")
        val cyan = Color.parseColor("#06B6D4")
        val emerald = Color.parseColor("#10B981")
        val coral = Color.parseColor("#F87171")
        val amber = Color.parseColor("#F59E0B")
        val textPrimary = Color.parseColor("#F8FAFC")
        val textSecondary = Color.parseColor("#94A3B8")

        // Background
        canvas.drawColor(bgColor)

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
        }

        // Top Header Card
        val headerRect = RectF(48f, 44f, width - 48f, 196f)
        fillPaint.color = cardColor
        canvas.drawRoundRect(headerRect, 28f, 28f, fillPaint)
        strokePaint.color = if (selectedFaultStage != null) coral else emerald
        strokePaint.strokeWidth = 3f
        canvas.drawRoundRect(headerRect, 28f, 28f, strokePaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cyan
            textSize = 30f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        canvas.drawText("TECHDIAGGL · ESQUEMA EXPLICATIVO", 82f, 96f, titlePaint)

        val mainHeadingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimary
            textSize = 40f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val headingText = if (selectedFaultStage != null) {
            "Falla detectada: ${selectedFaultStage.title}"
        } else {
            "Cómo funciona tu equipo por dentro"
        }
        drawWrappedText(canvas, headingText, 82f, 114f, width - 164, mainHeadingPaint, 1.15f)

        // Interactive Flow Schematic Box
        val flowCard = RectF(48f, 224f, width - 48f, 700f)
        fillPaint.color = cardColor
        canvas.drawRoundRect(flowCard, 28f, 28f, fillPaint)
        strokePaint.color = borderColor
        strokePaint.strokeWidth = 2.5f
        canvas.drawRoundRect(flowCard, 28f, 28f, strokePaint)

        val sectionLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textSecondary
            textSize = 24f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        canvas.drawText("FLUJO INTERNO DE ENERGÍA Y SEÑALES", 82f, 276f, sectionLabelPaint)

        // Draw 5 Stages in 2 rows (Row 1: 1-2-3, Row 2: 4-5)
        val stages = ClientExplainerData.laptopStages
        val faultIdx = selectedFaultStage?.let { s -> stages.indexOfFirst { it.id == s.id } } ?: -1

        val centers = listOf(
            Pair(210f, 400f),
            Pair(540f, 400f),
            Pair(870f, 400f),
            Pair(350f, 595f),
            Pair(730f, 595f)
        )

        // Draw connecting lines first
        for (i in 0 until stages.lastIndex) {
            val (x1, y1) = centers[i]
            val (x2, y2) = centers[i + 1]
            val isEnergized = faultIdx == -1 || i < faultIdx
            val stopsNext = faultIdx != -1 && i == faultIdx - 1

            val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = if (isEnergized) 10f else 6f
                strokeCap = Paint.Cap.ROUND
                color = when {
                    stopsNext -> amber
                    isEnergized -> emerald
                    else -> Color.parseColor("#334155")
                }
                if (!isEnergized) {
                    pathEffect = DashPathEffect(floatArrayOf(18f, 14f), 0f)
                }
            }

            if (i == 2) {
                val midY = 498f
                canvas.drawLine(x1, y1, x1, midY, linePaint)
                canvas.drawLine(x1, midY, x2, midY, linePaint)
                canvas.drawLine(x2, midY, x2, y2, linePaint)
            } else {
                canvas.drawLine(x1, y1, x2, y2, linePaint)
            }
        }

        // Draw each stage block
        val boxW = 248f
        val boxH = 122f
        val nodeTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val nodeStatusPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 21f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        stages.forEachIndexed { idx, stage ->
            val (cx, cy) = centers[idx]
            val isFault = idx == faultIdx
            val isDownstream = faultIdx != -1 && idx > faultIdx

            val rect = RectF(cx - boxW / 2f, cy - boxH / 2f, cx + boxW / 2f, cy + boxH / 2f)
            fillPaint.color = when {
                isFault -> Color.parseColor("#3B151B")
                isDownstream -> Color.parseColor("#0D1320")
                else -> codeBg
            }
            canvas.drawRoundRect(rect, 20f, 20f, fillPaint)

            strokePaint.color = when {
                isFault -> coral
                isDownstream -> Color.parseColor("#334155")
                else -> emerald
            }
            strokePaint.strokeWidth = if (isFault) 5f else 3f
            canvas.drawRoundRect(rect, 20f, 20f, strokePaint)

            nodeTitlePaint.color = if (isDownstream) textSecondary else textPrimary
            canvas.drawText("${stage.number}. ${stage.shortLabel}", cx, cy - 8f, nodeTitlePaint)

            nodeStatusPaint.color = when {
                isFault -> coral
                isDownstream -> textSecondary
                else -> emerald
            }
            val badgeText = when {
                isFault -> "✕ BLOQUEO AQUÍ"
                isDownstream -> "SIN ENERGÍA"
                else -> "● FLUJO OK"
            }
            canvas.drawText(badgeText, cx, cy + 32f, nodeStatusPaint)
        }

        // Explanation Cards below diagram
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimary
            textSize = 28f
            typeface = Typeface.DEFAULT
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 24f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }

        var cursorY = 732f

        fun drawInfoBlock(accent: Int, header: String, body: String, minHeight: Float = 165f) {
            val blockHeight = maxOf(minHeight, measureWrappedHeight(body, width - 164, bodyPaint) + 92f)
            val rect = RectF(48f, cursorY, width - 48f, cursorY + blockHeight)
            fillPaint.color = cardColor
            canvas.drawRoundRect(rect, 24f, 24f, fillPaint)
            strokePaint.color = accent
            strokePaint.strokeWidth = 2.5f
            canvas.drawRoundRect(rect, 24f, 24f, strokePaint)

            labelPaint.color = accent
            canvas.drawText(header, 82f, cursorY + 46f, labelPaint)
            drawWrappedText(canvas, body, 82f, cursorY + 66f, width - 164, bodyPaint, 1.2f)
            cursorY += blockHeight + 22f
        }

        if (selectedFaultStage != null) {
            drawInfoBlock(
                accent = coral,
                header = "QUÉ SÍNTOMA PRESENTA TU EQUIPO",
                body = selectedFaultStage.clientSymptom,
                minHeight = 148f
            )
            drawInfoBlock(
                accent = amber,
                header = "POR QUÉ OCURRE ESTA FALLA",
                body = selectedFaultStage.whyItHappens,
                minHeight = 165f
            )
            drawInfoBlock(
                accent = emerald,
                header = "EN PALABRAS SIMPLES (ANALOGÍA)",
                body = selectedFaultStage.everydayAnalogy,
                minHeight = 165f
            )
        } else {
            drawInfoBlock(
                accent = emerald,
                header = "FUNCIONAMIENTO NORMAL DEL EQUIPO",
                body = "La energía entra desde el cargador, pasa por las protecciones y reguladores de voltaje, despierta el chip de arranque (BIOS) y llega limpia al procesador y pantalla.",
                minHeight = 190f
            )
            drawInfoBlock(
                accent = cyan,
                header = "RECOMENDACIÓN DE CUIDADO",
                body = "Usa regulador de voltaje, evita superficies blandas que tapen la ventilación y nunca enciendas el equipo si sufrió algún derrame de líquido.",
                minHeight = 180f
            )
        }

        // Footer watermark
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textSecondary
            textSize = 22f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        }
        canvas.drawText(
            "Guía visual educativa generada con TechDiagGL · Solo uso explicativo",
            width / 2f,
            height - 32f,
            footerPaint
        )

        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val fileName = "esquema_explicativo_${selectedFaultStage?.id?.name?.lowercase() ?: "normal"}.png"
        val outFile = File(reportsDir, fileName)
        FileOutputStream(outFile).use { fos ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, fos)
        }
        bitmap.recycle()

        FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            outFile
        )
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        maxWidth: Int,
        paint: Paint,
        lineMult: Float
    ) {
        val tp = TextPaint(paint)
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, tp, maxWidth)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(0f, lineMult)
            .build()
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
    }

    private fun measureWrappedHeight(text: String, maxWidth: Int, paint: Paint): Float {
        val tp = TextPaint(paint)
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, tp, maxWidth)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(0f, 1.2f)
            .build()
        return layout.height.toFloat()
    }
}
