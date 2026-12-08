package com.example.util

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.model.DiagnosticReport
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfReportExporter {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_X = 40f
    private const val CONTENT_WIDTH = (PAGE_WIDTH - 80)
    private const val TOP_START_Y = 48f
    private const val BOTTOM_LIMIT_Y = 790f

    suspend fun exportDiagnosticReport(
        context: Context,
        report: DiagnosticReport
    ): Uri = withContext(Dispatchers.IO) {
        val document = PdfDocument()
        var pageNumber = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
        var canvas = page.canvas
        var y = 0f

        val headerBgPaint = Paint().apply { color = Color.parseColor("#0B1120") }
        val accentBarPaint = Paint().apply { color = Color.parseColor("#38BDF8") }
        val cardBgPaint = Paint().apply { color = Color.parseColor("#F1F5F9") }
        val borderPaint = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 9f
        }
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#38BDF8")
            textSize = 10.5f
        }
        val sectionTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 12.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            textSize = 10.5f
        }
        val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#334155")
            textSize = 10f
        }

        fun drawFooter() {
            canvas.drawText(
                "TechDiagGL · Laboratorio de Diagnóstico PC · Página $pageNumber",
                MARGIN_X,
                PAGE_HEIGHT - 24f,
                footerPaint
            )
        }

        fun nextPage() {
            drawFooter()
            document.finishPage(page)
            pageNumber++
            page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
            canvas = page.canvas
            y = TOP_START_Y
        }

        fun drawWrappedText(text: String, paint: TextPaint, extraSpace: Float = 8f) {
            val cleanLines = text.replace("\r\n", "\n").split("\n")
            for (paragraph in cleanLines) {
                if (paragraph.isBlank()) {
                    y += 6f
                    if (y > BOTTOM_LIMIT_Y) nextPage()
                    continue
                }
                val layout = StaticLayout.Builder
                    .obtain(paragraph, 0, paragraph.length, paint, CONTENT_WIDTH)
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setLineSpacing(2f, 1.12f)
                    .build()
                for (lineIdx in 0 until layout.lineCount) {
                    val lineTop = layout.getLineTop(lineIdx)
                    val lineBottom = layout.getLineBottom(lineIdx)
                    val lineHeight = (lineBottom - lineTop).toFloat()
                    if (y + lineHeight > BOTTOM_LIMIT_Y) {
                        nextPage()
                    }
                    val start = layout.getLineStart(lineIdx)
                    val end = layout.getLineEnd(lineIdx)
                    val lineText = paragraph.substring(start, end)
                    canvas.drawText(lineText, MARGIN_X, y - layout.getLineAscent(lineIdx), paint)
                    y += lineHeight
                }
                y += 3f
            }
            y += extraSpace
        }

        // Banner superior
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 88f, headerBgPaint)
        canvas.drawRect(0f, 84f, PAGE_WIDTH.toFloat(), 88f, accentBarPaint)
        canvas.drawText("TechDiagGL · Informe Técnico de Diagnóstico", MARGIN_X, 38f, titlePaint)
        val dateText = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(report.timestamp))
        canvas.drawText("Emitido: $dateText  |  Laboratorio de Soporte PC y Laptops", MARGIN_X, 60f, subtitlePaint)

        y = 108f

        // Tarjeta de resumen de equipo
        val deviceTitle = listOf(report.brand, report.model).filter { it.isNotBlank() }
            .joinToString(" ").ifBlank { "Equipo sin modelo especificado" }
        val boardLabel = report.motherboardRev.ifBlank { "No especificada" }
        val infoBox = RectF(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + 66f)
        canvas.drawRoundRect(infoBox, 8f, 8f, cardBgPaint)
        canvas.drawRoundRect(infoBox, 8f, 8f, borderPaint)
        canvas.drawText("Equipo: $deviceTitle", MARGIN_X + 12f, y + 22f, sectionTitlePaint)
        canvas.drawText("Placa / Rev: $boardLabel", MARGIN_X + 12f, y + 40f, metaPaint)
        canvas.drawText("Motor IA: ${report.modelUsed.ifBlank { "Estándar" }}", MARGIN_X + 12f, y + 55f, metaPaint)
        y += 82f

        // Falla reportada
        drawWrappedText("FALLA REPORTADA POR EL TÉCNICO / CLIENTE", sectionTitlePaint, 2f)
        drawWrappedText(report.symptoms, bodyPaint, 10f)

        // Secciones del diagnóstico
        report.sections.forEach { section ->
            if (y + 36f > BOTTOM_LIMIT_Y) nextPage()
            val cleanTitle = section.title.uppercase(Locale.getDefault())
            canvas.drawRect(MARGIN_X, y, MARGIN_X + 4f, y + 14f, accentBarPaint)
            canvas.drawText(cleanTitle, MARGIN_X + 10f, y + 12f, sectionTitlePaint)
            y += 22f
            drawWrappedText(section.content, bodyPaint, 10f)
        }

        drawFooter()
        document.finishPage(page)

        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val pdfFile = File(reportsDir, "Informe_TechDiagGL_${System.currentTimeMillis()}.pdf")
        FileOutputStream(pdfFile).use { out ->
            document.writeTo(out)
        }
        document.close()

        FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile
        )
    }
}
