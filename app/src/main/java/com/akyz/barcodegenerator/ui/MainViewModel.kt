package com.akyz.barcodegenerator.ui

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.akyz.barcodegenerator.barcode.Code39
import com.akyz.barcodegenerator.pdf.BarcodePdfWriter
import com.akyz.barcodegenerator.share.Exporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class Screen { QUANTITY, CAPTURE, VIEWER }

data class ShareRequest(val uri: Uri, val mimeType: String)

const val MIN_QUANTITY = 1
const val MAX_QUANTITY = 99
const val PDF_NAME = "Akyz_codigos.pdf"

class MainViewModel(application: Application, private val saved: SavedStateHandle) :
    AndroidViewModel(application) {

    var screen by mutableStateOf(Screen.valueOf(saved["screen"] ?: Screen.QUANTITY.name))
        private set
    var quantityText by mutableStateOf(saved["quantity"] ?: "1")
        private set

    /** Siempre 99 posiciones: reducir la cantidad no borra lo ya escrito. */
    val serials = mutableStateListOf<String>().apply {
        val restored: ArrayList<String>? = saved["serials"]
        addAll(restored ?: List(MAX_QUANTITY) { "" })
    }

    var showErrors by mutableStateOf(false)
        private set
    var position by mutableStateOf(saved["position"] ?: 0)
        private set
    var busy by mutableStateOf(false)
        private set
    var message by mutableStateOf<String?>(null)
        private set
    var shareRequest by mutableStateOf<ShareRequest?>(null)
        private set

    private var pendingPngSerial: String? = saved["pendingPng"]

    val quantity: Int? get() = quantityText.toIntOrNull()?.takeIf { it in MIN_QUANTITY..MAX_QUANTITY }
    val batch: List<String> get() = serials.take(quantity ?: MIN_QUANTITY)

    fun updateQuantityText(text: String) {
        quantityText = text.filter { it in '0'..'9' }.take(2)
        saved["quantity"] = quantityText
    }

    fun changeQuantity(delta: Int) {
        val current = quantityText.toIntOrNull() ?: MIN_QUANTITY
        updateQuantityText((current + delta).coerceIn(MIN_QUANTITY, MAX_QUANTITY).toString())
    }

    fun updateSerial(index: Int, value: String) {
        serials[index] = value
        saved["serials"] = ArrayList(serials)
    }

    fun goTo(target: Screen) {
        screen = target
        saved["screen"] = target.name
    }

    fun start() {
        if (quantity == null) return
        showErrors = false
        goTo(Screen.CAPTURE)
    }

    /** Devuelve el índice del primer campo con error, o null si se generó el lote. */
    fun generate(): Int? {
        showErrors = true
        val firstError = batch.indexOfFirst { Code39.validate(it) != null }
        if (firstError >= 0) {
            return firstError
        }
        showPosition(0)
        goTo(Screen.VIEWER)
        message = if (batch.size == 1) "Listo: se generó 1 código." else "Listo: se generaron ${batch.size} códigos."
        return null
    }

    fun showPosition(index: Int) {
        position = index.coerceIn(0, batch.lastIndex)
        saved["position"] = position
    }

    fun messageShown() {
        message = null
    }

    fun shareHandled() {
        shareRequest = null
    }

    fun reportError(text: String) {
        message = text
    }

    fun savePdf(uri: Uri) {
        val items = batch
        runExport("PDF guardado.") {
            Exporter.saveTo(getApplication(), uri) { BarcodePdfWriter.write(items, it) }
        }
    }

    fun sharePdf() {
        val items = batch
        runExport(null) {
            val uri = Exporter.cacheFile(getApplication(), PDF_NAME) { BarcodePdfWriter.write(items, it) }
            ShareRequest(uri, "application/pdf")
        }
    }

    /** Recuerda qué código se va a guardar mientras el selector está abierto. */
    fun preparePngSave() {
        pendingPngSerial = batch[position]
        saved["pendingPng"] = pendingPngSerial
    }

    fun savePng(uri: Uri) {
        val serial = pendingPngSerial ?: return
        runExport("Imagen guardada.") {
            Exporter.saveTo(getApplication(), uri) { Exporter.writePng(serial, it) }
        }
    }

    fun sharePng() {
        val serial = batch[position]
        val name = Exporter.pngName(position + 1, serial)
        runExport(null) {
            val uri = Exporter.cacheFile(getApplication(), name) { Exporter.writePng(serial, it) }
            ShareRequest(uri, "image/png")
        }
    }

    private fun runExport(success: String?, work: () -> Any?) {
        if (busy) return
        busy = true
        viewModelScope.launch {
            try {
                val result = withContext(Dispatchers.IO) { work() }
                if (result is ShareRequest) shareRequest = result
                if (success != null) message = success
            } catch (e: Exception) {
                message = "No se pudo exportar: ${e.localizedMessage ?: "error desconocido"}"
            } finally {
                busy = false
            }
        }
    }
}
