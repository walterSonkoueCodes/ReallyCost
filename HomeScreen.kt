package net.trivialapps.reallycost.core.export

import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import net.trivialapps.reallycost.feature.credit.AmortizationRow
import net.trivialapps.reallycost.feature.credit.CreditResult
import kotlin.math.min

fun buildCreditPdfBytes(
    title: String,
    result: CreditResult,
    rows: List<AmortizationRow>
): ByteArray {
    val doc = PdfDocument()

    val pageWidth = 595  // A4 ~ 72dpi
    val pageHeight = 842
    val margin = 28

    val paintTitle = Paint().apply { textSize = 16f; isAntiAlias = true }
    val paint = Paint().apply { textSize = 10.5f; isAntiAlias = true }
    val paintMuted = Paint().apply { textSize = 10.5f; alpha = 200; isAntiAlias = true }

    var index = 0
    var pageNumber = 1

    while (index < rows.size || pageNumber == 1) {
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas

        var y = margin

        canvas.drawText(title, margin.toFloat(), y.toFloat(), paintTitle)
        y += 22

        canvas.drawText("Principal: ${result.principal}", margin.toFloat(), y.toFloat(), paintMuted)
        y += 14
        canvas.drawText("Rate: ${result.annualRatePercent}%   Months: ${result.months}", margin.toFloat(), y.toFloat(), paintMuted)
        y += 16

        canvas.drawText("Month", margin.toFloat(), y.toFloat(), paint)
        canvas.drawText("Pay", (margin + 55).toFloat(), y.toFloat(), paint)
        canvas.drawText("Int.", (margin + 120).toFloat(), y.toFloat(), paint)
        canvas.drawText("Prin.", (margin + 175).toFloat(), y.toFloat(), paint)
        canvas.drawText("Ins.", (margin + 240).toFloat(), y.toFloat(), paint)
        canvas.drawText("Remain", (margin + 295).toFloat(), y.toFloat(), paint)
        y += 12

        val maxRowsThisPage = ((pageHeight - y - margin) / 12)
        val end = min(index + maxRowsThisPage, rows.size)

        while (index < end) {
            val r = rows[index]
            canvas.drawText(r.monthIndex.toString(), margin.toFloat(), y.toFloat(), paint)
            canvas.drawText(r.basePayment.toString(), (margin + 55).toFloat(), y.toFloat(), paint)
            canvas.drawText(r.interest.toString(), (margin + 120).toFloat(), y.toFloat(), paint)
            canvas.drawText(r.principalPaid.toString(), (margin + 175).toFloat(), y.toFloat(), paint)
            canvas.drawText(r.insurance.toString(), (margin + 240).toFloat(), y.toFloat(), paint)
            canvas.drawText(r.remaining.toString(), (margin + 295).toFloat(), y.toFloat(), paint)
            y += 12
            index++
        }

        doc.finishPage(page)
        pageNumber++
        if (rows.isEmpty()) break
    }

    val out = java.io.ByteArrayOutputStream()
    doc.writeTo(out)
    doc.close()
    return out.toByteArray()
}