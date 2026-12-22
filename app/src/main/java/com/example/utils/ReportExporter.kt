package com.example.utils

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.LandUnitsData
import com.example.data.SavedConversion
import com.example.data.StateLandProfile
import com.example.ui.components.CostBreakdown
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class PlotReportData(
    val title: String,
    val state: StateLandProfile,
    val inputSummary: String,
    val totalSqFt: Double,
    val primaryResultLabel: String,
    val primaryResultValue: String,
    val precision: Int,
    val breakdownText: String? = null,
    val perimeterText: String? = null,
    val ratePerUnit: Double? = null,
    val rateUnitLabel: String? = null,
    val totalPrice: Double? = null,
    val costBreakdown: CostBreakdown? = null
)

object ReportExporter {

    private const val PAGE_WIDTH = 595 // A4 points
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 40f

    fun shareTextSummary(context: Context, title: String, body: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        val chooser = Intent.createChooser(intent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun formatLandWhatsAppSummary(data: PlotReportData): String = buildString {
        appendLine("📐 *BhumiScale Plot Summary*")
        if (data.title.isNotBlank()) appendLine("Note: ${data.title}")
        appendLine("State Standard: ${data.state.name}")
        appendLine("━━━━━━━━━━━━━━━━━━")
        appendLine("Input: ${data.inputSummary}")
        appendLine("Result: *${data.primaryResultValue} ${data.primaryResultLabel}*")
        if (!data.breakdownText.isNullOrBlank()) {
            appendLine("Breakdown: ${data.breakdownText}")
        }
        if (!data.perimeterText.isNullOrBlank()) {
            appendLine("Perimeter: ${data.perimeterText}")
        }
        appendLine()
        appendLine("Key Equivalents:")
        appendLine("• Sq Ft: ${FormatUtils.formatNumber(data.totalSqFt, 2)}")
        appendLine("• Sq M: ${FormatUtils.formatNumber(data.totalSqFt / LandUnitsData.SQFT_PER_SQM, 2)}")
        appendLine("• Acre: ${FormatUtils.formatNumber(data.totalSqFt / LandUnitsData.SQFT_PER_ACRE, 4)}")
        val bigha = data.state.units.find { it.id.startsWith("bigha") || it.id == "vigha" }
        if (bigha != null) {
            appendLine("• ${bigha.label}: ${FormatUtils.formatNumber(data.totalSqFt / bigha.toSqFt, 4)}")
        }
        val guntha = data.state.units.find { it.id == "guntha" || it.id == "gunta" }
        if (guntha != null) {
            appendLine("• ${guntha.label}: ${FormatUtils.formatNumber(data.totalSqFt / guntha.toSqFt, 4)}")
        }
        if (data.totalPrice != null && data.totalPrice > 0.0) {
            appendLine()
            val cb = data.costBreakdown
            if (cb != null && cb.hasExtras) {
                appendLine("💰 *Estimated All-In Plot Cost*")
                appendLine("• Base Value: ${FormatUtils.formatINR(cb.basePlotValue)}")
                if (cb.stampDutyAmount > 0.0) {
                    appendLine("• Stamp Duty (${FormatUtils.formatPlainDecimal(cb.stampDutyPct, 2)}%): ${FormatUtils.formatINR(cb.stampDutyAmount)}")
                }
                if (cb.registrationAmount > 0.0) {
                    appendLine("• Registration (${FormatUtils.formatPlainDecimal(cb.registrationPct, 2)}%): ${FormatUtils.formatINR(cb.registrationAmount)}")
                }
                if (cb.brokerageAmount > 0.0) {
                    appendLine("• Brokerage (${FormatUtils.formatPlainDecimal(cb.brokeragePct, 2)}%): ${FormatUtils.formatINR(cb.brokerageAmount)}")
                }
                if (cb.extraFeeAmount > 0.0) {
                    appendLine("• Extra Fee: ${FormatUtils.formatINR(cb.extraFeeAmount)}")
                }
                appendLine("Total Payable: *${FormatUtils.formatINR(cb.grandTotal)}* (${FormatUtils.formatIndianShort(cb.grandTotal)})")
            } else {
                appendLine("💰 *Estimated Plot Value*")
                appendLine("Total: *${FormatUtils.formatINR(data.totalPrice)}* (${FormatUtils.formatIndianShort(data.totalPrice)})")
            }
            if (data.totalSqFt > 0.0) {
                appendLine("Per Sq Ft: ${FormatUtils.formatINR(data.totalPrice / data.totalSqFt)}")
            }
            if (data.ratePerUnit != null && !data.rateUnitLabel.isNullOrBlank()) {
                appendLine("Rate: ${FormatUtils.formatINR(data.ratePerUnit)} / ${data.rateUnitLabel}")
            }
        }
        appendLine("━━━━━━━━━━━━━━━━━━")
        append("Measured with BhumiScale (Offline)")
    }

    fun formatSavedEntryWhatsAppSummary(entry: SavedConversion): String = buildString {
        appendLine("📐 *BhumiScale Saved Conversion*")
        appendLine("*${entry.label}*")
        if (!entry.stateName.isNullOrBlank()) {
            appendLine("State Standard: ${entry.stateName}")
        }
        appendLine("Category: ${entry.kind.replaceFirstChar { it.titlecase(Locale.getDefault()) }}")
        appendLine("━━━━━━━━━━━━━━━━━━")
        appendLine("${FormatUtils.formatNumber(entry.inputValue, 4)} ${entry.fromUnitLabel}")
        appendLine("= *${FormatUtils.formatNumber(entry.outputValue, 4)} ${entry.toUnitLabel}*")
        if (entry.totalPrice != null && entry.totalPrice > 0.0) {
            appendLine()
            appendLine("Est. Value: *${FormatUtils.formatINR(entry.totalPrice)}* (${FormatUtils.formatIndianShort(entry.totalPrice)})")
        }
        appendLine("━━━━━━━━━━━━━━━━━━")
        append("Shared from BhumiScale")
    }

    fun exportLandReportPdf(context: Context, data: PlotReportData): Boolean {
        return try {
            val document = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page = document.startPage(pageInfo)
            val canvas = page.canvas

            val emerald = Color.parseColor("#0F6B4B")
            val emeraldSoft = Color.parseColor("#EEF6F2")
            val textPrimary = Color.parseColor("#111C18")
            val textSecondary = Color.parseColor("#52625B")
            val borderCol = Color.parseColor("#D6DFDA")
            val rowAlt = Color.parseColor("#F7F9F8")

            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 1f
                color = borderCol
            }
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)

            // Header band
            fillPaint.color = emerald
            canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 106f, fillPaint)

            textPaint.color = Color.WHITE
            textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textPaint.textSize = 24f
            canvas.drawText("BhumiScale", MARGIN, 48f, textPaint)

            textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textPaint.textSize = 12f
            textPaint.color = Color.parseColor("#D3EBE1")
            canvas.drawText("Plot Measurement & Land Valuation Report", MARGIN, 70f, textPaint)

            val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.forLanguageTag("en-IN")).format(Date())
            textPaint.textAlign = Paint.Align.RIGHT
            textPaint.textSize = 10.5f
            canvas.drawText(dateStr, PAGE_WIDTH - MARGIN, 48f, textPaint)
            canvas.drawText("Standard: ${data.state.name}", PAGE_WIDTH - MARGIN, 68f, textPaint)
            textPaint.textAlign = Paint.Align.LEFT

            var y = 136f

            // Title / Note
            if (data.title.isNotBlank()) {
                textPaint.color = textPrimary
                textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textPaint.textSize = 15f
                canvas.drawText(data.title.take(64), MARGIN, y, textPaint)
                y += 22f
            }

            // Highlight result card
            val cardRect = RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + if (!data.breakdownText.isNullOrBlank()) 98f else 78f)
            fillPaint.color = emeraldSoft
            canvas.drawRoundRect(cardRect, 10f, 10f, fillPaint)
            strokePaint.color = Color.parseColor("#B8DACB")
            canvas.drawRoundRect(cardRect, 10f, 10f, strokePaint)

            textPaint.color = emerald
            textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textPaint.textSize = 10f
            canvas.drawText("INPUT: ${data.inputSummary.uppercase(Locale.getDefault())}", MARGIN + 16f, y + 24f, textPaint)

            textPaint.color = textPrimary
            textPaint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textPaint.textSize = 22f
            canvas.drawText("${data.primaryResultValue} ${data.primaryResultLabel}", MARGIN + 16f, y + 54f, textPaint)

            if (!data.breakdownText.isNullOrBlank()) {
                textPaint.color = textSecondary
                textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                textPaint.textSize = 10.5f
                canvas.drawText("Breakdown: ${data.breakdownText}", MARGIN + 16f, y + 76f, textPaint)
            }

            y = cardRect.bottom + 24f

            // Perimeter / State summary note
            if (!data.perimeterText.isNullOrBlank()) {
                textPaint.color = textSecondary
                textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                textPaint.textSize = 11f
                canvas.drawText("Perimeter: ${data.perimeterText}", MARGIN, y, textPaint)
                y += 18f
            }

            // Valuation box if present
            if (data.totalPrice != null && data.totalPrice > 0.0) {
                val cb = data.costBreakdown?.takeIf { it.hasExtras }
                textPaint.color = textPrimary
                textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textPaint.textSize = 12.5f
                canvas.drawText(
                    if (cb != null) "Estimated All-In Plot Cost (INR)" else "Estimated Valuation (INR)",
                    MARGIN,
                    y,
                    textPaint
                )
                y += 10f

                val extraLines = buildList {
                    if (cb != null) {
                        add("Base Plot Value" to cb.basePlotValue)
                        if (cb.stampDutyAmount > 0.0) add("Stamp Duty (${FormatUtils.formatPlainDecimal(cb.stampDutyPct, 2)}%)" to cb.stampDutyAmount)
                        if (cb.registrationAmount > 0.0) add("Registration (${FormatUtils.formatPlainDecimal(cb.registrationPct, 2)}%)" to cb.registrationAmount)
                        if (cb.brokerageAmount > 0.0) add("Brokerage (${FormatUtils.formatPlainDecimal(cb.brokeragePct, 2)}%)" to cb.brokerageAmount)
                        if (cb.extraFeeAmount > 0.0) add("Extra / Mutation Fee" to cb.extraFeeAmount)
                    }
                }
                val boxHeight = 56f + extraLines.size * 16f + if (extraLines.isNotEmpty()) 8f else 0f
                val valRect = RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + boxHeight)
                fillPaint.color = rowAlt
                canvas.drawRoundRect(valRect, 8f, 8f, fillPaint)
                strokePaint.color = borderCol
                canvas.drawRoundRect(valRect, 8f, 8f, strokePaint)

                var lineY = y + 18f
                if (extraLines.isNotEmpty()) {
                    extraLines.forEach { (lbl, amt) ->
                        textPaint.color = textSecondary
                        textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                        textPaint.textSize = 9.5f
                        canvas.drawText(lbl, MARGIN + 14f, lineY, textPaint)
                        textPaint.textAlign = Paint.Align.RIGHT
                        textPaint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
                        canvas.drawText(FormatUtils.formatINR(amt), PAGE_WIDTH - MARGIN - 14f, lineY, textPaint)
                        textPaint.textAlign = Paint.Align.LEFT
                        lineY += 16f
                    }
                    strokePaint.color = borderCol
                    canvas.drawLine(MARGIN + 14f, lineY - 8f, PAGE_WIDTH - MARGIN - 14f, lineY - 8f, strokePaint)
                    lineY += 12f
                } else {
                    lineY = y + 26f
                }

                textPaint.color = textPrimary
                textPaint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                textPaint.textSize = 16f
                canvas.drawText(
                    "${FormatUtils.formatINR(data.totalPrice)}  (${FormatUtils.formatIndianShort(data.totalPrice)})",
                    MARGIN + 14f,
                    lineY,
                    textPaint
                )

                val subRate = buildString {
                    if (data.totalSqFt > 0.0) {
                        append("${FormatUtils.formatINR(data.totalPrice / data.totalSqFt)} / sq ft")
                    }
                    if (data.ratePerUnit != null && !data.rateUnitLabel.isNullOrBlank()) {
                        if (isNotEmpty()) append("   •   ")
                        append("Rate: ${FormatUtils.formatINR(data.ratePerUnit)} / ${data.rateUnitLabel}")
                    }
                }
                textPaint.color = textSecondary
                textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                textPaint.textSize = 10f
                canvas.drawText(subRate, MARGIN + 14f, lineY + 18f, textPaint)
                y = valRect.bottom + 24f
            }

            // All Equivalents Table
            textPaint.color = textPrimary
            textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textPaint.textSize = 12.5f
            canvas.drawText("All ${data.state.name} Equivalents", MARGIN, y, textPaint)
            y += 10f

            // Header Row
            val tableWidth = PAGE_WIDTH - MARGIN * 2
            val rowH = 26f
            fillPaint.color = Color.parseColor("#E9F0EC")
            canvas.drawRect(MARGIN, y, MARGIN + tableWidth, y + rowH, fillPaint)
            textPaint.color = textSecondary
            textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textPaint.textSize = 10f
            canvas.drawText("UNIT", MARGIN + 12f, y + 17f, textPaint)
            canvas.drawText("NOTE", MARGIN + 195f, y + 17f, textPaint)
            textPaint.textAlign = Paint.Align.RIGHT
            canvas.drawText("VALUE", MARGIN + tableWidth - 12f, y + 17f, textPaint)
            textPaint.textAlign = Paint.Align.LEFT
            y += rowH

            data.state.units.forEachIndexed { idx, unit ->
                if (y + rowH > PAGE_HEIGHT - 90f) return@forEachIndexed
                if (idx % 2 == 1) {
                    fillPaint.color = rowAlt
                    canvas.drawRect(MARGIN, y, MARGIN + tableWidth, y + rowH, fillPaint)
                }
                strokePaint.color = borderCol
                canvas.drawLine(MARGIN, y + rowH, MARGIN + tableWidth, y + rowH, strokePaint)

                val valueInUnit = data.totalSqFt / unit.toSqFt
                textPaint.color = textPrimary
                textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                textPaint.textSize = 10.5f
                canvas.drawText(unit.label, MARGIN + 12f, y + 17f, textPaint)

                textPaint.color = textSecondary
                textPaint.textSize = 9.5f
                canvas.drawText((unit.note ?: "").take(32), MARGIN + 195f, y + 17f, textPaint)

                textPaint.color = textPrimary
                textPaint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                textPaint.textSize = 10.5f
                textPaint.textAlign = Paint.Align.RIGHT
                canvas.drawText(
                    "${FormatUtils.formatNumber(valueInUnit, data.precision)} ${unit.shortLabel}",
                    MARGIN + tableWidth - 12f,
                    y + 17f,
                    textPaint
                )
                textPaint.textAlign = Paint.Align.LEFT
                y += rowH
            }

            // Footer disclaimer
            val footerY = PAGE_HEIGHT - 54f
            strokePaint.color = borderCol
            canvas.drawLine(MARGIN, footerY - 12f, PAGE_WIDTH - MARGIN, footerY - 12f, strokePaint)
            textPaint.color = textSecondary
            textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textPaint.textSize = 8.8f
            canvas.drawText(
                "Note: Traditional Indian land units (bigha, katha, biswa, guntha) may vary by district or tehsil.",
                MARGIN,
                footerY + 2f,
                textPaint
            )
            canvas.drawText(
                "Always verify official revenue records (7/12, Jamabandi, RTC/Pahani, Khatiyan) before legal registration.",
                MARGIN,
                footerY + 15f,
                textPaint
            )

            document.finishPage(page)

            val fileDate = SimpleDateFormat("yyyy-MM-dd-HHmm", Locale.US).format(Date())
            val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val pdfFile = File(exportsDir, "bhumiscale-report-$fileDate.pdf")
            FileOutputStream(pdfFile).use { out ->
                document.writeTo(out)
            }
            document.close()

            sharePdfFile(context, pdfFile, "BhumiScale Plot Report")
            true
        } catch (_: Exception) {
            false
        }
    }

    fun exportSavedEntriesPdf(context: Context, entries: List<SavedConversion>): Boolean {
        if (entries.isEmpty()) return false
        return try {
            val document = PdfDocument()
            val emerald = Color.parseColor("#0F6B4B")
            val textPrimary = Color.parseColor("#111C18")
            val textSecondary = Color.parseColor("#52625B")
            val borderCol = Color.parseColor("#D6DFDA")
            val rowAlt = Color.parseColor("#F7F9F8")

            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 1f
                color = borderCol
            }
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            val dateFmt = SimpleDateFormat("d MMM yyyy", Locale.forLanguageTag("en-IN"))

            var pageNum = 1
            var page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
            var canvas = page.canvas

            fun drawHeader() {
                fillPaint.color = emerald
                canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 84f, fillPaint)
                textPaint.color = Color.WHITE
                textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textPaint.textSize = 20f
                canvas.drawText("BhumiScale — Saved Conversions", MARGIN, 42f, textPaint)
                textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                textPaint.textSize = 10.5f
                textPaint.color = Color.parseColor("#D3EBE1")
                canvas.drawText("${entries.size} entries · Exported ${dateFmt.format(Date())}", MARGIN, 62f, textPaint)
            }

            drawHeader()
            var y = 112f

            entries.forEachIndexed { idx, entry ->
                if (y + 62f > PAGE_HEIGHT - 56f) {
                    document.finishPage(page)
                    pageNum++
                    page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
                    canvas = page.canvas
                    drawHeader()
                    y = 112f
                }

                if (idx % 2 == 1) {
                    fillPaint.color = rowAlt
                    canvas.drawRoundRect(RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + 54f), 6f, 6f, fillPaint)
                }

                textPaint.color = textPrimary
                textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textPaint.textSize = 11f
                canvas.drawText(entry.label.take(46), MARGIN + 10f, y + 18f, textPaint)

                textPaint.color = textSecondary
                textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                textPaint.textSize = 9.5f
                textPaint.textAlign = Paint.Align.RIGHT
                val meta = "${entry.stateName ?: entry.kind.replaceFirstChar { it.titlecase(Locale.getDefault()) }} · ${dateFmt.format(Date(entry.createdAtMillis))}"
                canvas.drawText(meta, PAGE_WIDTH - MARGIN - 10f, y + 18f, textPaint)
                textPaint.textAlign = Paint.Align.LEFT

                textPaint.color = emerald
                textPaint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                textPaint.textSize = 10.5f
                val conv = "${FormatUtils.formatNumber(entry.inputValue, 4)} ${entry.fromUnitLabel} = ${FormatUtils.formatNumber(entry.outputValue, 4)} ${entry.toUnitLabel}"
                canvas.drawText(conv.take(66), MARGIN + 10f, y + 36f, textPaint)

                if (entry.totalPrice != null && entry.totalPrice > 0.0) {
                    textPaint.color = textSecondary
                    textPaint.textSize = 9.5f
                    textPaint.textAlign = Paint.Align.RIGHT
                    canvas.drawText(FormatUtils.formatINR(entry.totalPrice), PAGE_WIDTH - MARGIN - 10f, y + 36f, textPaint)
                    textPaint.textAlign = Paint.Align.LEFT
                }

                strokePaint.color = borderCol
                canvas.drawLine(MARGIN, y + 54f, PAGE_WIDTH - MARGIN, y + 54f, strokePaint)
                y += 58f
            }

            document.finishPage(page)

            val fileDate = SimpleDateFormat("yyyy-MM-dd-HHmm", Locale.US).format(Date())
            val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val pdfFile = File(exportsDir, "bhumiscale-saved-$fileDate.pdf")
            FileOutputStream(pdfFile).use { out ->
                document.writeTo(out)
            }
            document.close()

            sharePdfFile(context, pdfFile, "BhumiScale Saved Conversions PDF")
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun sharePdfFile(context: Context, pdfFile: File, title: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}
