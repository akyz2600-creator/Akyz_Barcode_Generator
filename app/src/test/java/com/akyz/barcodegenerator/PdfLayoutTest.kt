package com.akyz.barcodegenerator

import com.akyz.barcodegenerator.barcode.Code39
import com.akyz.barcodegenerator.pdf.PdfLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PdfLayoutTest {

    @Test
    fun pageCount() {
        assertEquals(1, PdfLayout.pageCount(1))
        assertEquals(1, PdfLayout.pageCount(12))
        assertEquals(2, PdfLayout.pageCount(13))
        assertEquals(9, PdfLayout.pageCount(99))
    }

    @Test
    fun everyCellStaysInsideTheMargins() {
        repeat(99) { index ->
            val cell = PdfLayout.cell(index)
            assertTrue(cell.left >= PdfLayout.MARGIN)
            assertTrue(cell.left + PdfLayout.CELL_WIDTH <= PdfLayout.PAGE_WIDTH - PdfLayout.MARGIN + 0.01f)
            assertTrue(cell.top >= PdfLayout.MARGIN)
            assertTrue(cell.top + PdfLayout.CELL_HEIGHT <= PdfLayout.PAGE_HEIGHT - PdfLayout.MARGIN + 0.01f)
            assertTrue(PdfLayout.TEXT_BASELINE < PdfLayout.CELL_HEIGHT)
        }
    }

    @Test
    fun longestSerialFitsWithAPrintableModule() {
        val modules = Code39.encode("W".repeat(Code39.MAX_LENGTH)).totalModules
        val module = PdfLayout.moduleWidth(modules)
        assertTrue(module * modules <= PdfLayout.CELL_WIDTH + 0.01f)
        val millimetres = module * 25.4f / 72f
        assertTrue("módulo de $millimetres mm", millimetres >= 0.19f)
    }
}
