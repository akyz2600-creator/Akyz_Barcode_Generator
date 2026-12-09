package com.akyz.barcodegenerator

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.akyz.barcodegenerator.barcode.Code39
import com.akyz.barcodegenerator.pdf.BarcodePdfWriter
import com.akyz.barcodegenerator.pdf.PdfLayout
import com.google.zxing.BinaryBitmap
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.oned.Code39Reader
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** Genera el PDF real con PdfDocument, lo rasteriza a 300 ppp y escanea cada código. */
@RunWith(AndroidJUnit4::class)
class PdfExportTest {

    private val scale = 300f / 72f

    @Test
    fun ninetyNineCodesCanBeReadBackFromThePdf() {
        val serials = (1..99).map {
            when (it % 4) {
                0 -> "W".repeat(Code39.MAX_LENGTH - 3) + "%03d".format(it)
                1 -> "SN-%05d".format(it)
                2 -> "AB $it.$/+%"
                else -> "$it"
            }
        }
        verify(serials, "Akyz_99_codigos.pdf")
    }

    @Test
    fun singleCode() = verify(listOf("AKYZ-1"), "Akyz_1_codigo.pdf")

    private fun verify(serials: List<String>, name: String) {
        // Gradle copia esta carpeta al equipo al terminar, para poder revisar el PDF.
        val extra = InstrumentationRegistry.getArguments().getString("additionalTestOutputDir")
        val directory = extra?.let(::File) ?: InstrumentationRegistry.getInstrumentation().targetContext.cacheDir
        val file = File(directory, name)
        file.outputStream().use { BarcodePdfWriter.write(serials, it) }

        PdfRenderer(ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)).use { renderer ->
            assertEquals(PdfLayout.pageCount(serials.size), renderer.pageCount)
            for (pageIndex in 0 until renderer.pageCount) {
                val bitmap = Bitmap.createBitmap(
                    (PdfLayout.PAGE_WIDTH * scale).toInt(),
                    (PdfLayout.PAGE_HEIGHT * scale).toInt(),
                    Bitmap.Config.ARGB_8888,
                )
                bitmap.eraseColor(Color.WHITE)
                renderer.openPage(pageIndex).use { it.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT) }
                serials.indices.filter { PdfLayout.cell(it).page == pageIndex }.forEach { index ->
                    assertEquals("código ${index + 1}", serials[index], scan(bitmap, index))
                }
                bitmap.recycle()
            }
        }
    }

    private fun scan(page: Bitmap, index: Int): String {
        val cell = PdfLayout.cell(index)
        val left = (cell.left * scale).toInt()
        val top = ((cell.top + PdfLayout.BAR_TOP + 4) * scale).toInt()
        val width = (PdfLayout.CELL_WIDTH * scale).toInt()
        val height = ((PdfLayout.BAR_HEIGHT - 8) * scale).toInt()
        val pixels = IntArray(width * height)
        page.getPixels(pixels, 0, width, left, top, width, height)
        val image = BinaryBitmap(HybridBinarizer(RGBLuminanceSource(width, height, pixels)))
        return Code39Reader().decode(image).text
    }
}
