package com.akyz.barcodegenerator

import com.akyz.barcodegenerator.barcode.Code39
import com.akyz.barcodegenerator.barcode.Code39Symbol
import com.akyz.barcodegenerator.barcode.SerialError
import com.google.zxing.BinaryBitmap
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.oned.Code39Reader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class Code39Test {

    /** Rasteriza el símbolo y lo lee con el decodificador Code 39 de ZXing. */
    private fun decode(symbol: Code39Symbol): String {
        val module = 3
        val width = symbol.totalModules * module
        val height = 60
        val pixels = IntArray(width * height) { 0xFFFFFFFF.toInt() }
        symbol.bars.forEach { bar ->
            val start = (Code39.QUIET_ZONE_MODULES + bar.start) * module
            for (y in 0 until height) {
                for (x in start until start + bar.width * module) pixels[y * width + x] = 0xFF000000.toInt()
            }
        }
        val bitmap = BinaryBitmap(HybridBinarizer(RGBLuminanceSource(width, height, pixels)))
        return Code39Reader().decode(bitmap).text
    }

    private fun assertRoundTrip(serial: String) = assertEquals(serial, decode(Code39.encode(serial)))

    @Test
    fun everyAllowedCharacterIsEncodedAndDecoded() {
        Code39.ALPHABET.chunked(11).forEach { assertRoundTrip("A${it}Z") }
    }

    @Test
    fun serialIsNotModified() {
        listOf("SN-000123", "0007", "AB 12.CD", " X ", "$/+%").forEach(::assertRoundTrip)
    }

    @Test
    fun maximumLengthAndFullBatchWork() {
        assertRoundTrip("A".repeat(Code39.MAX_LENGTH))
        (1..99).forEach { assertRoundTrip("AKYZ-%05d".format(it)) }
    }

    @Test
    fun symbolHasStandardWidth() {
        // 13 módulos por carácter (incluidos los dos asteriscos), sin separación al final.
        assertEquals(13 * 5 - 1, Code39.encode("ABC").moduleCount)
    }

    @Test
    fun validationRejectsWithoutCorrecting() {
        assertEquals(SerialError.Empty, Code39.validate(""))
        assertEquals(SerialError.Empty, Code39.validate("   "))
        assertEquals(SerialError.InvalidCharacters(listOf('a', 'b')), Code39.validate("abAB"))
        assertEquals(SerialError.InvalidCharacters(listOf('*')), Code39.validate("A*B"))
        assertEquals(SerialError.InvalidCharacters(listOf('Ñ', '\n')), Code39.validate("Ñ1\n"))
        assertEquals(SerialError.TooLong(33), Code39.validate("1".repeat(33)))
        assertNull(Code39.validate("1".repeat(32)))
        assertThrows(IllegalArgumentException::class.java) { Code39.encode("abc") }
    }
}
