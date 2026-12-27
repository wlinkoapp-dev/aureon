package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.domain.BusinessLogic
import com.example.data.model.BusinessSettings
import com.example.data.model.Quotation
import java.io.File
import java.io.FileOutputStream

object QuotationPdfExporter {
    fun generateAndSharePdf(
        context: Context,
        quotation: Quotation,
        settings: BusinessSettings,
    ): Result<Uri> = try {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas

        val bgPaint = Paint().apply { color = Color.parseColor("#0F0F12") }
        val goldPaint = Paint().apply { color = Color.parseColor("#C7A054") }
        val ivoryPaint = Paint().apply {
            color = Color.parseColor("#1C1C20")
            textSize = 11f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val mutedPaint = Paint().apply {
            color = Color.parseColor("#5C5954")
            textSize = 10f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val titlePaint = Paint().apply {
            color = Color.parseColor("#F6F1E7")
            textSize = 24f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val headerSubPaint = Paint().apply {
            color = Color.parseColor("#D4AF6A")
            textSize = 10f
            letterSpacing = 0.14f
            isAntiAlias = true
        }
        val sectionPaint = Paint().apply {
            color = Color.parseColor("#1C1C20")
            textSize = 12f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val linePaint = Paint().apply {
            color = Color.parseColor("#DED8CC")
            strokeWidth = 1f
        }

        // Top Dark Luxury Header
        canvas.drawRect(0f, 0f, 595f, 118f, bgPaint)
        canvas.drawRect(0f, 114f, 595f, 118f, goldPaint)
        canvas.drawText(settings.businessName.ifBlank { "AUREON EVENTS" }, 40f, 52f, titlePaint)
        canvas.drawText("EVENT RENTALS & DECORATION STYLING • PUNE", 40f, 72f, headerSubPaint)
        headerSubPaint.color = Color.parseColor("#CFC8BA")
        canvas.drawText(
            "${settings.phone}  |  ${settings.instagram}  |  ${settings.location}",
            40f, 94f, headerSubPaint
        )

        var y = 152f
        val boldRight = Paint(sectionPaint).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText("QUOTATION", 40f, y, sectionPaint)
        canvas.drawText(quotation.quotationNo, 555f, y, boldRight)
        y += 18f
        canvas.drawText("Status: ${quotation.statusEnum.label}", 40f, y, mutedPaint)
        if (quotation.validityDate.isNotBlank()) {
            val rightMuted = Paint(mutedPaint).apply { textAlign = Paint.Align.RIGHT }
            canvas.drawText("Valid Until: ${quotation.validityDate}", 555f, y, rightMuted)
        }
        y += 18f
        canvas.drawLine(40f, y, 555f, y, linePaint)
        y += 24f

        // Customer & Event details
        canvas.drawText("PREPARED FOR", 40f, y, mutedPaint)
        canvas.drawText("EVENT DETAILS", 320f, y, mutedPaint)
        y += 16f
        canvas.drawText(quotation.customerName, 40f, y, sectionPaint)
        canvas.drawText(quotation.eventDate.ifBlank { "Date TBC" }, 320f, y, sectionPaint)
        y += 16f
        if (quotation.customerPhone.isNotBlank()) {
            canvas.drawText(quotation.customerPhone, 40f, y, ivoryPaint)
        }
        canvas.drawText(quotation.eventLocation.ifBlank { "Pune" }, 320f, y, ivoryPaint)
        y += 26f
        canvas.drawLine(40f, y, 555f, y, linePaint)
        y += 24f

        // Line items
        canvas.drawText("PRODUCTS / SETUP BREAKDOWN", 40f, y, sectionPaint)
        y += 18f
        quotation.lineItemsSummary.lines().take(16).forEach { line ->
            canvas.drawText(line.take(82), 40f, y, ivoryPaint)
            y += 16f
        }
        y += 10f
        canvas.drawLine(40f, y, 555f, y, linePaint)
        y += 22f

        fun drawMoneyRow(label: String, amount: Double, bold: Boolean = false) {
            val lp = if (bold) sectionPaint else ivoryPaint
            val rp = Paint(lp).apply { textAlign = Paint.Align.RIGHT }
            canvas.drawText(label, 300f, y, lp)
            canvas.drawText(BusinessLogic.formatInr(amount), 555f, y, rp)
            y += if (bold) 22f else 18f
        }

        drawMoneyRow("Rental / Setup Subtotal", quotation.subtotalAmount)
        drawMoneyRow("Transport & Setup Charges", quotation.transportSetupCharges)
        if (quotation.taxPercent > 0.0) {
            drawMoneyRow("Tax (${quotation.taxPercent}%)", quotation.taxAmount)
        }
        drawMoneyRow("Security Deposit (Refundable)", quotation.securityDeposit)
        y += 4f
        canvas.drawLine(300f, y - 10f, 555f, y - 10f, linePaint)
        drawMoneyRow("FINAL ESTIMATED TOTAL", quotation.finalAmount, bold = true)
        drawMoneyRow("Advance Payable", quotation.advanceAmount)
        drawMoneyRow("Balance Amount", quotation.balanceAmount, bold = true)

        y += 18f
        canvas.drawLine(40f, y, 555f, y, linePaint)
        y += 22f
        canvas.drawText("TERMS & CONDITIONS", 40f, y, sectionPaint)
        y += 16f
        val terms = quotation.termsAndConditions.ifBlank { settings.rentalPolicies }
        terms.chunked(86).take(8).forEach { chunk ->
            canvas.drawText(chunk, 40f, y, mutedPaint)
            y += 14f
        }

        canvas.drawText(
            "Thank you for choosing ${settings.businessName}. Security deposit is accounted separately from rental charges.",
            40f, 804f, mutedPaint
        )

        doc.finishPage(page)

        val dir = File(context.cacheDir, "quotations").apply { mkdirs() }
        val file = File(dir, "${quotation.quotationNo.replace(Regex("[^a-zA-Z0-9_-]"), "_")}.pdf")
        FileOutputStream(file).use { out -> doc.writeTo(out) }
        doc.close()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "AUREON EVENTS Quotation ${quotation.quotationNo}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share Quotation PDF"))
        Result.success(uri)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
