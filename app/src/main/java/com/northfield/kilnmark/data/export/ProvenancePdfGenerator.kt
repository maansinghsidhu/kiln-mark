package com.northfield.kilnmark.data.export

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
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

        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = document.startPage(pageInfo)
        drawDossierPage(page.canvas, finds, cropBitmap)
        document.finishPage(page)

        FileOutputStream(file).use { out ->
            document.writeTo(out)
        }
        document.close()
        file
    }

    private fun drawDossierPage(
        canvas: Canvas,
        finds: List<ThriftFindEntity>,
        cropBitmap: Bitmap?,
    ) {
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

        var y = 122f
        if (cropBitmap != null) {
            val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(176, 125, 59)
                textSize = 11f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            canvas.drawText("MACRO HALLMARK EVIDENCE", 36f, y, labelPaint)
            y += 10f
            val destRect = Rect(36, y.toInt(), 186, (y + 100).toInt())
            canvas.drawBitmap(cropBitmap, null, destRect, null)
            y += 120f
        }

        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(28, 25, 23)
            textSize = 14f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(68, 62, 55)
            textSize = 10.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val linePaint = Paint().apply {
            color = Color.rgb(213, 204, 192)
            strokeWidth = 1f
        }

        val itemsToRender = finds.take(8)
        if (itemsToRender.isEmpty()) {
            canvas.drawText("No saved estate items in ledger yet.", 36f, y + 16f, bodyPaint)
            return
        }

        for (item in itemsToRender) {
            if (y > 760f) break
            val calc = FlipMarginCalculator.calculate(
                FlipCalculationInput(
                    purchasePrice = item.purchasePrice,
                    expectedSalePrice = item.estimatedValue,
                    platformFeePercent = item.platformFeePercent,
                    shippingAndPackingCost = item.shippingCost,
                ),
            )
            canvas.drawText("${item.title} (${item.category})", 36f, y, sectionPaint)
            y += 16f
            val era = "${item.yearStart}-${item.yearEnd}"
            canvas.drawText(
                "Maker: ${item.makerName} · ${item.origin} · Era $era · Mark ${item.dateLetterOrCode}",
                36f,
                y,
                bodyPaint,
            )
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
            y += 22f
        }
    }
}
