package com.akyz.barcodegenerator.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akyz.barcodegenerator.barcode.Code39
import com.akyz.barcodegenerator.barcode.SerialError
import kotlinx.coroutines.launch

@Composable
fun CaptureScreen(model: MainViewModel) {
    val total = model.batch.size
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val focus = LocalFocusManager.current
    val filled = model.batch.count { it.isNotBlank() }

    Column(Modifier.widthIn(max = 640.dp).fillMaxSize()) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text("Números de serie", style = MaterialTheme.typography.titleLarge)
            Text(
                "$filled de $total capturados · A–Z, 0–9, espacio y - . $ / + %",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth().testTag("serialList"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            items(total) { index ->
                val value = model.serials[index]
                val error = Code39.validate(value)
                // "Vacío" solo se marca tras intentar generar; lo demás, al escribir.
                val visibleError = error?.takeIf { model.showErrors || it != SerialError.Empty }
                val edgeSpace = value.isNotBlank() && (value.first() == ' ' || value.last() == ' ')
                OutlinedTextField(
                    value = value,
                    onValueChange = { model.updateSerial(index, it) },
                    modifier = Modifier.fillMaxWidth().testTag("serial$index"),
                    label = { Text("Barcode ${index + 1}") },
                    singleLine = true,
                    isError = visibleError != null,
                    supportingText = when {
                        visibleError != null -> ({ Text(Code39.message(visibleError)) })
                        edgeSpace -> ({ Text("Atención: hay espacios al inicio o al final y se codificarán.") })
                        else -> null
                    },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        autoCorrectEnabled = false,
                        keyboardType = KeyboardType.Ascii,
                        imeAction = if (index == total - 1) ImeAction.Done else ImeAction.Next,
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focus.moveFocus(FocusDirection.Down) },
                        onDone = { focus.clearFocus() },
                    ),
                )
            }
        }
        val invalid = if (model.showErrors) model.batch.count { Code39.validate(it) != null } else 0
        if (invalid > 0) {
            Text(
                if (invalid == 1) "Revisa 1 campo marcado." else "Revisa $invalid campos marcados.",
                modifier = Modifier.padding(start = 16.dp, top = 8.dp),
                color = MaterialTheme.colorScheme.error,
            )
        }
        Button(
            onClick = {
                focus.clearFocus()
                model.generate()?.let { index -> scope.launch { listState.animateScrollToItem(index) } }
            },
            modifier = Modifier.fillMaxWidth().padding(16.dp).heightIn(min = 56.dp),
        ) {
            Text("Generar códigos", fontSize = 18.sp)
        }
    }
}
