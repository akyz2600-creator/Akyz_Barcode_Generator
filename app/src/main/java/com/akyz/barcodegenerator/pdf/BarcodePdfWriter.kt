package com.akyz.barcodegenerator.pdf

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.akyz.barcodegenerator.barcode.Code39
import java.io.OutputStream

/** Dibuja las barras como rectángulos vectoriales, así no pierden nitidez al imprimir. */
object BarcodePdfWriter {

    fun write(serials: List<String>, output: OutputStream) {
        require(serials.isNotEmpty()) { "No hay códigos para exportar" }
        val symbols = serials.map(Code39::encode)
        val pages = PdfLayout.pageCount(symbols.size)

        val barPaint = Paint().apply {
            color = Color.BLACK
            style = Paint.Style.FILL
            isAntiAlias = false
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = Typeface.MONOSPACE
            textAlign = Paint.Align.CENTER
        }
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.DKGRAY
            textSize = 8f
            textAlign = Paint.Align.CENTER
        }

        val document = PdfDocument()
        try {
            symbols.chunked(PdfLayout.PER_PAGE).forEachIndexed { pageIndex, pageSymbols ->
                val info = PdfDocument.PageInfo.Builder(PdfLayout.PAGE_WIDTH, PdfLayout.PAGE_HEIGHT, pageIndex + 1).create()
                val page = document.startPage(info)
                val canvas: Canvas = page.canvas
                pageSymbols.forEachIndexed { position, symbol ->
                    val cell = PdfLayout.cell(pageIndex * PdfLayout.PER_PAGE + position)
                    val module = PdfLayout.moduleWidth(symbol.totalModules)
                    val symbolWidth = module * symbol.totalModules
                    val origin = cell.left + (PdfLayout.CELL_WIDTH - symbolWidth) / 2 +
                        module * Code39.QUIET_ZONE_MODULES
                    val top = cell.top + PdfLayout.BAR_TOP
                    symbol.bars.forEach { bar ->
                        val left = origin + bar.start * module
                        canvas.drawRect(left, top, left + bar.width * module, top + PdfLayout.BAR_HEIGHT, barPaint)
                    }
                    textPaint.textSize = PdfLayout.TEXT_SIZE
                    val textWidth = textPaint.measureText(symbol.serial)
                    if (textWidth > PdfLayout.CELL_WIDTH) {
                        textPaint.textSize = PdfLayout.TEXT_SIZE * PdfLayout.CELL_WIDTH / textWidth
                    }
                    canvas.drawText(
                        symbol.serial,
                        cell.left + PdfLayout.CELL_WIDTH / 2,
                        cell.top + PdfLayout.TEXT_BASELINE,
                        textPaint,
                    )
                }
                canvas.drawText(
                    "AKYZ · Code 39 · Página ${pageIndex + 1} de $pages",
                    PdfLayout.PAGE_WIDTH / 2f,
                    PdfLayout.PAGE_HEIGHT - PdfLayout.MARGIN,
                    footerPaint,
                )
                document.finishPage(page)
            }
            document.writeTo(output)
        } finally {
            document.close()
        }
    }
}
