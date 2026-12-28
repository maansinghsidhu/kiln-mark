package com.northfield.kilnmark.data.export

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Build
import com.northfield.kilnmark.data.local.ThriftFindEntity
import com.northfield.kilnmark.domain.FlipCalculationInput
import com.northfield.kilnmark.domain.FlipMarginCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ProvenancePdfGenerator {
    suspend fun generateDossierPdf(
        context: Context,
        finds: List<ThriftFindEntity>,
        cropBitmap: Bitmap? = null,
    ): File = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "dossiers").apply { mkdirs() }
        val file = File(dir, "kilnmark_provenance_dossier.pdf")

        val safeBitmap = toSoftwareBitmap(cropBitmap)
        val document = PdfDocument()
        try {
            renderAllPages(document, finds, safeBitmap)
            FileOutputStream(file).use { out ->
                document.writeTo(out)
            }
        } finally {
            document.close()
        }
        file
    }

    private fun renderAllPages(
        document: PdfDocument,
        finds: List<ThriftFindEntity>,
        cropBitmap: Bitmap?,
    ) {
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(68, 62, 55)
            textSize = 10.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        if (finds.isEmpty()) {
            val page = document.startPage(PdfDocument.PageInfo.Builder(595, 842, 1).create())
            drawHeaderBand(page.canvas)
            val y = drawMacroEvidence(page.canvas, cropBitmap, 122f)
            page.canvas.drawText("No saved estate items in ledger yet.", 36f, y + 16f, bodyPaint)
            document.finishPage(page)
            return
        }

        var pageNumber = 1
        var index = 0
        while (index < finds.size) {
            val page = document.startPage(PdfDocument.PageInfo.Builder(595, 842, pageNumber).create())
            drawHeaderBand(page.canvas)
            var y = if (pageNumber == 1) drawMacroEvidence(page.canvas, cropBitmap, 122f) else 122f
            while (index < finds.size && y <= 760f) {
                y = drawFindEntry(page.canvas, finds[index], y, bodyPaint)
                index++
            }
            document.finishPage(page)
            pageNumber++
        }
    }

    private fun toSoftwareBitmap(bitmap: Bitmap?): Bitmap? {
        if (bitmap == null) return null
        val isHardware = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            bitmap.config == Bitmap.Config.HARDWARE
        return if (isHardware) bitmap.copy(Bitmap.Config.ARGB_8888, false) else bitmap
    }

    private fun drawHeaderBand(canvas: Canvas) {
        val bgPaint = Paint().apply { color = Color.rgb(250, 247, 242) }
        canvas.drawRect(0f, 0f, 595f, 842f, bgPaint)

        val headerPaint = Paint().apply { color = Color.rgb(46, 91, 115) }
        canvas.drawRect(0f, 0f, 595f, 92f, headerPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 22f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        canvas.drawText("KilnMark Provenance & Appraisal Dossier", 36f, 44f, titlePaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(212, 230, 241)
            textSize = 11f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val dateText = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
        canvas.drawText("Northfield Curatorial Ledger · Generated $dateText", 36f, 68f, subPaint)
    }

    private fun drawMacroEvidence(canvas: Canvas, cropBitmap: Bitmap?, startY: Float): Float {
        if (cropBitmap == null) return startY
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(131, 88, 31)
            textSize = 11f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText("MACRO HALLMARK EVIDENCE", 36f, startY, labelPaint)
        val top = startY + 10f
        val destRect = Rect(36, top.toInt(), 186, (top + 100).toInt())
        canvas.drawBitmap(cropBitmap, null, destRect, null)
        return top + 120f
    }

    private fun drawFindEntry(
        canvas: Canvas,
        item: ThriftFindEntity,
        startY: Float,
        bodyPaint: Paint,
    ): Float {
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(28, 25, 23)
            textSize = 14f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val linePaint = Paint().apply {
            color = Color.rgb(213, 204, 192)
            strokeWidth = 1f
        }
        val calc = FlipMarginCalculator.calculate(
            FlipCalculationInput(
                purchasePrice = item.purchasePrice,
                expectedSalePrice = item.estimatedValue,
                platformFeePercent = item.platformFeePercent,
                shippingAndPackingCost = item.shippingCost,
            ),
        )
        var y = startY
        canvas.drawText("${item.title.take(48)} (${item.category})", 36f, y, sectionPaint)
        y += 16f
        val era = "${item.yearStart}-${item.yearEnd}"
        val line = "Maker: ${item.makerName.take(28)} · ${item.origin.take(24)} · $era · ${item.dateLetterOrCode}"
        canvas.drawText(line.take(86), 36f, y, bodyPaint)
        y += 14f
        canvas.drawText(
            String.format(
                Locale.US,
                "Cost: $%.2f · Est Value: $%.2f · Net Profit: $%.2f (%.1f%% ROI)",
                item.purchasePrice,
                item.estimatedValue,
                calc.netProfit,
                calc.roiPercent,
            ),
            36f,
            y,
            bodyPaint,
        )
        y += 12f
        canvas.drawLine(36f, y, 559f, y, linePaint)
        return y + 22f
    }
}
