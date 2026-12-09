package com.akyz.barcodegenerator.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.akyz.barcodegenerator.share.Exporter
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AkyzApp(model: MainViewModel = viewModel()) {
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    LaunchedEffect(model.message) {
        val text = model.message ?: return@LaunchedEffect
        model.messageShown()
        // En otro ámbito para que limpiar el mensaje no cancele el aviso.
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(text)
        }
    }
    LaunchedEffect(model.shareRequest) {
        val request = model.shareRequest ?: return@LaunchedEffect
        model.shareHandled()
        runCatching { Exporter.share(context, request.uri, request.mimeType) }
            .onFailure { model.reportError("No hay ninguna app disponible para compartir.") }
    }

    val back: (() -> Unit)? = when (model.screen) {
        Screen.QUANTITY -> null
        Screen.CAPTURE -> ({ model.goTo(Screen.QUANTITY) })
        Screen.VIEWER -> ({ model.goTo(Screen.CAPTURE) })
    }
    BackHandler(enabled = back != null) { back?.invoke() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("AKYZ", fontWeight = FontWeight.Black, letterSpacing = 4.sp)
                        Text("Barcode Generator · Code 39", fontSize = 12.sp)
                    }
                },
                navigationIcon = {
                    if (back != null) {
                        IconButton(onClick = back) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AkyzNavy,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                ),
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .background(AkyzBackground)
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            when (model.screen) {
                Screen.QUANTITY -> QuantityScreen(model)
                Screen.CAPTURE -> CaptureScreen(model)
                Screen.VIEWER -> ViewerScreen(model)
            }
        }
    }
}
