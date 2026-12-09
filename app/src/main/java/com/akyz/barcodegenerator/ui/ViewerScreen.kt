package com.akyz.barcodegenerator.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akyz.barcodegenerator.barcode.Code39
import com.akyz.barcodegenerator.barcode.Code39Symbol
import com.akyz.barcodegenerator.share.Exporter
import kotlin.math.floor

@Composable
fun ViewerScreen(model: MainViewModel) {
    val batch = model.batch
    val position = model.position.coerceIn(0, batch.lastIndex)
    val serial = batch[position]
    // Estado restaurado con datos incompletos: volver a la captura en lugar de fallar.
    if (Code39.validate(serial) != null) {
        androidx.compose.runtime.LaunchedEffect(Unit) { model.goTo(Screen.CAPTURE) }
        return
    }
    val symbol = remember(serial) { Code39.encode(serial) }

    val savePdf = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf"),
    ) { uri -> uri?.let(model::savePdf) }
    val savePng = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("image/png"),
    ) { uri -> uri?.let(model::savePng) }

    fun launchPicker(launch: () -> Unit) {
        runCatching(launch).onFailure { model.reportError("Este dispositivo no tiene selector de documentos.") }
    }

    Column(
        modifier = Modifier
            .widthIn(max = 720.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("${position + 1} de ${batch.size}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("Barcode ${position + 1}", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
            Column(Modifier.padding(vertical = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Barcode(symbol, Modifier.fillMaxWidth().height(140.dp))
                Spacer(Modifier.height(12.dp))
                Text(
                    serial,
                    modifier = Modifier.padding(horizontal = 12.dp),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 18.sp,
                    color = Color.Black,
                    textAlign = TextAlign.Center,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            OutlinedButton(onClick = { model.showPosition(position - 1) }, enabled = position > 0) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null)
                Text("Anterior")
            }
            OutlinedButton(onClick = { model.showPosition(position + 1) }, enabled = position < batch.lastIndex) {
                Text("Siguiente")
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
            }
        }
        Row {
            TextButton(onClick = model::sharePng, enabled = !model.busy) { Text("Compartir imagen") }
            TextButton(
                onClick = {
                    model.preparePngSave()
                    launchPicker { savePng.launch(Exporter.pngName(position + 1, serial)) }
                },
                enabled = !model.busy,
            ) { Text("Guardar imagen") }
        }
        Spacer(Modifier.height(12.dp))
        if (model.busy) {
            LinearProgressIndicator(Modifier.fillMaxWidth().padding(bottom = 12.dp))
        }
        Button(
            onClick = { launchPicker { savePdf.launch(PDF_NAME) } },
            enabled = !model.busy,
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
        ) { Text("Guardar PDF (${batch.size})") }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = model::sharePdf,
            enabled = !model.busy,
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
        ) { Text("Compartir PDF") }
        TextButton(onClick = { model.goTo(Screen.CAPTURE) }) { Text("Editar series") }
    }
}

@Composable
private fun Barcode(symbol: Code39Symbol, modifier: Modifier) {
    Canvas(modifier.semantics { contentDescription = "Código de barras ${symbol.serial}" }) {
        // Módulos de píxeles enteros siempre que quepan: barras uniformes al escanear la pantalla.
        val exact = size.width / symbol.totalModules
        val module = if (exact >= 1f) floor(exact) else exact
        val origin = floor((size.width - module * symbol.totalModules) / 2) + module * Code39.QUIET_ZONE_MODULES
        symbol.bars.forEach { bar ->
            drawRect(Color.Black, Offset(origin + bar.start * module, 0f), Size(bar.width * module, size.height))
        }
    }
}
