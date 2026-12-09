package com.akyz.barcodegenerator.barcode

import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.oned.Code39Writer

/** Resultado de validar un número de serie. El texto nunca se modifica. */
sealed interface SerialError {
    data object Empty : SerialError
    data class InvalidCharacters(val characters: List<Char>) : SerialError
    data class TooLong(val length: Int) : SerialError
}

/** Una barra negra, medida en módulos desde el inicio del símbolo (sin zona silenciosa). */
data class Bar(val start: Int, val width: Int)

data class Code39Symbol(val serial: String, val moduleCount: Int, val bars: List<Bar>) {
    /** Ancho total en módulos, incluyendo las zonas silenciosas de ambos lados. */
    val totalModules: Int get() = moduleCount + 2 * Code39.QUIET_ZONE_MODULES
}

object Code39 {
    const val ALPHABET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ-. $/+%"

    /** Límite para que el módulo impreso en media página no baje de ~0.19 mm. */
    const val MAX_LENGTH = 32
    const val QUIET_ZONE_MODULES = 10

    fun validate(serial: String): SerialError? {
        if (serial.isBlank()) return SerialError.Empty
        val invalid = serial.filter { it !in ALPHABET }.toList().distinct()
        if (invalid.isNotEmpty()) return SerialError.InvalidCharacters(invalid)
        if (serial.length > MAX_LENGTH) return SerialError.TooLong(serial.length)
        return null
    }

    fun message(error: SerialError): String = when (error) {
        SerialError.Empty -> "Introduce un número de serie."
        is SerialError.InvalidCharacters -> {
            val list = error.characters.joinToString(", ") { describe(it) }
            val hint = if (error.characters.any { it in 'a'..'z' }) " Code 39 solo admite mayúsculas." else ""
            "No permitido en Code 39: $list.$hint"
        }
        is SerialError.TooLong -> "Máximo $MAX_LENGTH caracteres (tiene ${error.length})."
    }

    private fun describe(c: Char): String = when (c) {
        '\n', '\r' -> "salto de línea"
        '\t' -> "tabulación"
        '*' -> "* (reservado para inicio y fin)"
        else -> "«$c»"
    }

    /** Codifica con ZXing. Exige un texto válido para que ZXing no use el modo extendido. */
    fun encode(serial: String): Code39Symbol {
        require(validate(serial) == null) { "Número de serie no válido para Code 39" }
        // Ancho 0: ZXing devuelve exactamente un píxel por módulo.
        val matrix = Code39Writer().encode(serial, BarcodeFormat.CODE_39, 0, 1, mapOf(EncodeHintType.MARGIN to 0))
        val bars = mutableListOf<Bar>()
        var x = 0
        while (x < matrix.width) {
            if (matrix.get(x, 0)) {
                val start = x
                while (x < matrix.width && matrix.get(x, 0)) x++
                bars += Bar(start, x - start)
            } else {
                x++
            }
        }
        return Code39Symbol(serial, matrix.width, bars)
    }
}
