package com.akyz.barcodegenerator.share

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.net.Uri
import android.provider.DocumentsContract
import androidx.core.content.FileProvider
import com.akyz.barcodegenerator.barcode.Code39
import java.io.File
import java.io.IOException
import java.io.OutputStream

object Exporter {

    /** Escribe en el destino elegido con el selector de documentos. */
    fun saveTo(context: Context, uri: Uri, write: (OutputStream) -> Unit) {
        try {
            val stream = context.contentResolver.openOutputStream(uri, "wt")
                ?: throw IOException("No se pudo abrir el destino")
            stream.use(write)
        } catch (e: Exception) {
            // No dejar un archivo vacío o incompleto.
            runCatching { DocumentsContract.deleteDocument(context.contentResolver, uri) }
            throw e
        }
    }

    /** Crea un archivo temporal en la caché privada y devuelve su URI compartible. */
    fun cacheFile(context: Context, name: String, write: (OutputStream) -> Unit): Uri {
        val directory = File(context.cacheDir, "shared").apply { mkdirs() }
        val file = File(directory, name)
        file.outputStream().use(write)
        return FileProvider.getUriForFile(context, "${context.packageName}.files", file)
    }

    fun share(context: Context, uri: Uri, mimeType: String) {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            clipData = ClipData.newRawUri(null, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(send, "Compartir"))
    }

    /** Imagen PNG de un solo código, con módulos de un número entero de píxeles. */
    fun writePng(serial: String, output: OutputStream) {
        val symbol = Code39.encode(serial)
        val module = 4
        val width = symbol.totalModules * module
        val height = 360
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        try {
            val canvas = Canvas(bitmap)
            canvas.drawColor(Color.WHITE)
            val paint = Paint().apply { color = Color.BLACK }
            symbol.bars.forEach { bar ->
                val left = (Code39.QUIET_ZONE_MODULES + bar.start) * module
                canvas.drawRect(left.toFloat(), 40f, (left + bar.width * module).toFloat(), 260f, paint)
            }
            paint.apply {
                isAntiAlias = true
                typeface = Typeface.MONOSPACE
                textAlign = Paint.Align.CENTER
                textSize = 44f
            }
            val textWidth = paint.measureText(serial)
            if (textWidth > width - 20) paint.textSize = 44f * (width - 20) / textWidth
            canvas.drawText(serial, width / 2f, 320f, paint)
            if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)) {
                throw IOException("No se pudo crear la imagen")
            }
        } finally {
            bitmap.recycle()
        }
    }

    /** Nombre de archivo seguro; la serie impresa en el código no cambia. */
    fun pngName(position: Int, serial: String): String =
        "barcode_${position}_" + serial.replace(Regex("[^A-Za-z0-9-]"), "_") + ".png"
}
