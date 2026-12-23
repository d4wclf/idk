package com.example.service

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.model.GeometryDiagramType
import com.example.model.MathExam
import com.example.ui.components.MathFormatter
import java.io.File
import java.io.FileOutputStream

/**
 * Generates a clean A4 exam paper PDF (strictly hiding answers, rubrics, and UI chrome)
 * and opens the Android Share Sheet so users can print or send via Zalo / Email / Drive.
 */
object ExamPdfExporter {
    private const val PAGE_WIDTH = 595 // A4 @ 72dpi
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_X = 42f
    private const val MARGIN_TOP = 44f
    private const val MARGIN_BOTTOM = 44f
    private const val CONTENT_WIDTH = PAGE_WIDTH - 84

    fun exportAndShareExamPdf(context: Context, exam: MathExam): Result<File> {
        return try {
            val pdf = PdfDocument()
            var pageNumber = 1
            var page = pdf.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
            var canvas = page.canvas
            var y = MARGIN_TOP

            val headerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0F172A")
                textSize = 15f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val subHeaderPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#334155")
                textSize = 11f
            }
            val sectionPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#16A34A")
                textSize = 12.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0F172A")
                textSize = 11f
            }
            val boldBodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0F172A")
                textSize = 11f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#CBD5E1")
                strokeWidth = 0.8f
            }

            fun newPageIfNeeded(requiredHeight: Float) {
                if (y + requiredHeight > PAGE_HEIGHT - MARGIN_BOTTOM) {
                    pdf.finishPage(page)
                    pageNumber += 1
                    page = pdf.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
                    canvas = page.canvas
                    y = MARGIN_TOP
                }
            }

            fun drawWrappedText(text: String, paint: TextPaint, indent: Float = 0f, spaceAfter: Float = 6f) {
                val clean = MathFormatter.formatToUnicode(text)
                val width = (CONTENT_WIDTH - indent).toInt().coerceAtLeast(100)
                val layout = StaticLayout.Builder.obtain(clean, 0, clean.length, paint, width)
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setLineSpacing(2f, 1.0f)
                    .build()
                newPageIfNeeded(layout.height + spaceAfter)
                canvas.save()
                canvas.translate(MARGIN_X + indent, y)
                layout.draw(canvas)
                canvas.restore()
                y += layout.height + spaceAfter
            }

            // ---- Clean Official Exam Header ----
            drawWrappedText("TOÁN 6 KẾT NỐI TRI THỨC — ĐỀ THI GIẤY", subHeaderPaint, spaceAfter = 2f)
            drawWrappedText(exam.title, headerPaint, spaceAfter = 4f)
            drawWrappedText(
                "Kỳ thi: ${exam.period}   |   Thời gian làm bài: ${exam.durationMinutes} phút   |   Phong cách: ${exam.provinceStyle}",
                subHeaderPaint,
                spaceAfter = 6f
            )
            drawWrappedText("Họ và tên học sinh: ...........................................................   Lớp: 6......", bodyPaint, spaceAfter = 8f)
            canvas.drawLine(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y, linePaint)
            y += 14f

            // ---- Part I: MCQ ----
            drawWrappedText("PHẦN I. TRẮC NGHIỆM KHÁCH QUAN (3,0 điểm) — Chọn 1 đáp án đúng nhất", sectionPaint, spaceAfter = 8f)
            val optionLabels = listOf("A", "B", "C", "D")
            exam.mcqQuestions.forEach { q ->
                val optionsLine = q.options.mapIndexed { idx, opt ->
                    "${optionLabels.getOrElse(idx) { "" }}. $opt"
                }.joinToString("     ")
                drawWrappedText("Câu ${q.number}. ${q.prompt}", boldBodyPaint, spaceAfter = 3f)
                drawWrappedText(optionsLine, bodyPaint, indent = 12f, spaceAfter = 8f)
            }

            // ---- Part II: Essay ----
            y += 6f
            drawWrappedText("PHẦN II. TỰ LUẬN (7,0 điểm) — Trình bày chi tiết các bước giải", sectionPaint, spaceAfter = 8f)
            exam.essayProblems.forEach { p ->
                drawWrappedText(p.title, boldBodyPaint, spaceAfter = 3f)
                drawWrappedText(p.prompt, bodyPaint, indent = 8f, spaceAfter = 8f)
                if (p.diagramType != GeometryDiagramType.NONE) {
                    newPageIfNeeded(115f)
                    drawPdfDiagram(canvas, MARGIN_X + 20f, y, 280f, 96f, p.diagramType)
                    y += 104f
                }
            }

            // ---- Clean Footer Note (NO answers printed!) ----
            newPageIfNeeded(30f)
            y += 8f
            canvas.drawLine(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y, linePaint)
            y += 12f
            drawWrappedText("--- HẾT ĐỀ THI (Học sinh làm bài ra giấy rồi chụp ảnh để AI chấm chi tiết) ---", subHeaderPaint)

            pdf.finishPage(page)

            val dir = File(context.cacheDir, "exam_pdfs").apply { mkdirs() }
            val safeName = exam.id.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            val file = File(dir, "De_Toan6_${safeName}.pdf")
            FileOutputStream(file).use { out -> pdf.writeTo(out) }
            pdf.close()

            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, exam.title)
                putExtra(Intent.EXTRA_TEXT, "Đề thi giấy Toán 6: ${exam.title} (${exam.durationMinutes} phút).")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "Gửi file PDF đề giấy qua Zalo / Email").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun drawPdfDiagram(canvas: Canvas, x: Float, y: Float, w: Float, h: Float, type: GeometryDiagramType) {
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            style = Paint.Style.STROKE
            strokeWidth = 1.4f
        }
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DCFCE7")
            style = Paint.Style.FILL
        }
        val walkwayFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E2E8F0")
            style = Paint.Style.FILL
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 9.5f
        }
        when (type) {
            GeometryDiagramType.RECTANGLE_WALKWAY, GeometryDiagramType.TILED_COURTYARD -> {
                canvas.drawRect(x, y + 12f, x + 190f, y + 82f, fill)
                canvas.drawRect(x + 84f, y + 12f, x + 106f, y + 82f, walkwayFill)
                canvas.drawRect(x, y + 12f, x + 190f, y + 82f, stroke)
                canvas.drawRect(x + 84f, y + 12f, x + 106f, y + 82f, stroke)
                canvas.drawText("20 m", x + 82f, y + 9f, labelPaint)
                canvas.drawText("2 m", x + 86f, y + 50f, labelPaint)
                canvas.drawText("12 m", x + 195f, y + 50f, labelPaint)
            }
            GeometryDiagramType.TRAPEZOID_GARDEN -> {
                val path = Path().apply {
                    moveTo(x + 40f, y + 14f)
                    lineTo(x + 150f, y + 14f)
                    lineTo(x + 190f, y + 80f)
                    lineTo(x, y + 80f)
                    close()
                }
                canvas.drawPath(path, fill)
                canvas.drawPath(path, stroke)
                canvas.drawRect(x + 80f, y + 36f, x + 110f, y + 66f, walkwayFill)
                canvas.drawRect(x + 80f, y + 36f, x + 110f, y + 66f, stroke)
                val dash = Paint(stroke).apply { pathEffect = DashPathEffect(floatArrayOf(4f, 4f), 0f) }
                canvas.drawLine(x + 40f, y + 14f, x + 40f, y + 80f, dash)
                canvas.drawText("10 m", x + 84f, y + 10f, labelPaint)
                canvas.drawText("18 m", x + 84f, y + 92f, labelPaint)
                canvas.drawText("h=8m", x + 44f, y + 50f, labelPaint)
                canvas.drawText("Ao 4m", x + 82f, y + 54f, labelPaint)
            }
            GeometryDiagramType.SEGMENT_MIDPOINT -> {
                val midY = y + 48f
                canvas.drawLine(x, midY, x + 240f, midY, stroke)
                val dot = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#16A34A") }
                listOf(x + 20f to "O", x + 90f to "A", x + 145f to "M", x + 200f to "B").forEach { (px, lbl) ->
                    canvas.drawCircle(px, midY, 3f, dot)
                    canvas.drawText(lbl, px - 4f, midY - 10f, labelPaint)
                }
                canvas.drawText("x", x + 236f, midY - 8f, labelPaint)
            }
            GeometryDiagramType.NONE -> Unit
        }
    }
}
