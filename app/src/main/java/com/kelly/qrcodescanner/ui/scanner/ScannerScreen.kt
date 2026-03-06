@file:OptIn(ExperimentalPermissionsApi::class)

package com.kelly.qrcodescanner.ui.scanner

import android.content.Context
import android.util.Log
import androidx.annotation.OptIn
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.kelly.qrcodescanner.R
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@Composable
fun ScannerScreen(
    onScanResult: (String) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: ScannerViewModel = hiltViewModel()
) {
    val cameraPermission = rememberPermissionState(android.Manifest.permission.CAMERA)
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        if (!cameraPermission.status.isGranted) {
            cameraPermission.launchPermissionRequest()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            cameraPermission.status.isGranted -> {
                CameraPreview(
                    torchEnabled = uiState.torchEnabled,
                    onScanResult = { content ->
                        viewModel.onScanSuccess(content, onScanResult)
                    }
                )
                ScannerOverlay()
            }
            cameraPermission.status.shouldShowRationale -> {
                PermissionRationaleContent(
                    onGrantPermission = { cameraPermission.launchPermissionRequest() }
                )
            }
            else -> {
                PermissionDeniedContent()
            }
        }

        // Top bar overlay
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onNavigateBack,
                colors = IconButtonDefaults.iconButtonColors(containerColor = Color.Black.copy(alpha = 0.4f))
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }

            Text(
                stringResource(R.string.scanner_title),
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )

            if (cameraPermission.status.isGranted) {
                IconButton(
                    onClick = { viewModel.toggleTorch() },
                    colors = IconButtonDefaults.iconButtonColors(containerColor = Color.Black.copy(alpha = 0.4f))
                ) {
                    Icon(
                        if (uiState.torchEnabled) Icons.Default.FlashOff else Icons.Default.FlashOn,
                        contentDescription = if (uiState.torchEnabled) "Turn off torch" else "Turn on torch",
                        tint = Color.White
                    )
                }
            } else {
                Spacer(Modifier.size(48.dp))
            }
        }

        // Bottom instruction
        if (cameraPermission.status.isGranted) {
            Text(
                stringResource(R.string.scanner_instruction),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 80.dp),
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun CameraPreview(
    torchEnabled: Boolean,
    onScanResult: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val cameraController = remember {
        LifecycleCameraController(context).apply {
            setEnabledUseCases(CameraController.IMAGE_ANALYSIS)
        }
    }

    LaunchedEffect(torchEnabled) {
        cameraController.enableTorch(torchEnabled)
    }

    val barcodeScanner: BarcodeScanner = remember {
        BarcodeScanning.getClient(
            BarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                .build()
        )
    }

    DisposableEffect(Unit) {
        cameraController.setImageAnalysisAnalyzer(
            ContextCompat.getMainExecutor(context),
            MlKitAnalyzer(
                listOf(barcodeScanner),
                CameraController.COORDINATE_SYSTEM_VIEW_REFERENCED,
                ContextCompat.getMainExecutor(context)
            ) { result ->
                val barcodeResults = result?.getValue(barcodeScanner)
                if (!barcodeResults.isNullOrEmpty()) {
                    val firstBarcode = barcodeResults.first()
                    firstBarcode.rawValue?.let { value ->
                        if (value.isNotBlank()) {
                            onScanResult(value)
                        }
                    }
                }
            }
        )
        cameraController.bindToLifecycle(lifecycleOwner)

        onDispose {
            cameraController.unbind()
            barcodeScanner.close()
        }
    }

    AndroidView(
        factory = { ctx ->
            PreviewView(ctx).apply {
                controller = cameraController
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
private fun ScannerOverlay() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        val rectSize = minOf(canvasWidth, canvasHeight) * 0.65f
        val left = (canvasWidth - rectSize) / 2f
        val top = (canvasHeight - rectSize) / 2f
        val cornerRadius = 24f
        val cornerLength = rectSize * 0.12f
        val strokeWidth = 8f

        // Dark overlay outside scan box
        drawRect(color = Color.Black.copy(alpha = 0.55f))

        // Clear the scan box
        drawRoundRect(
            color = Color.Transparent,
            topLeft = Offset(left, top),
            size = Size(rectSize, rectSize),
            cornerRadius = CornerRadius(cornerRadius),
            blendMode = BlendMode.Clear
        )

        // Corner markers
        val cornerColor = Color(0xFF1976D2)
        // Top-left
        drawLine(cornerColor, Offset(left, top + cornerRadius), Offset(left, top + cornerLength), strokeWidth)
        drawLine(cornerColor, Offset(left + cornerRadius, top), Offset(left + cornerLength, top), strokeWidth)
        // Top-right
        drawLine(cornerColor, Offset(left + rectSize, top + cornerRadius), Offset(left + rectSize, top + cornerLength), strokeWidth)
        drawLine(cornerColor, Offset(left + rectSize - cornerRadius, top), Offset(left + rectSize - cornerLength, top), strokeWidth)
        // Bottom-left
        drawLine(cornerColor, Offset(left, top + rectSize - cornerRadius), Offset(left, top + rectSize - cornerLength), strokeWidth)
        drawLine(cornerColor, Offset(left + cornerRadius, top + rectSize), Offset(left + cornerLength, top + rectSize), strokeWidth)
        // Bottom-right
        drawLine(cornerColor, Offset(left + rectSize, top + rectSize - cornerRadius), Offset(left + rectSize, top + rectSize - cornerLength), strokeWidth)
        drawLine(cornerColor, Offset(left + rectSize - cornerRadius, top + rectSize), Offset(left + rectSize - cornerLength, top + rectSize), strokeWidth)
    }
}

@Composable
private fun PermissionRationaleContent(onGrantPermission: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(stringResource(R.string.camera_permission_required), textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onGrantPermission) {
            Text(stringResource(R.string.grant_permission))
        }
    }
}

@Composable
private fun PermissionDeniedContent() {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "Camera permission was denied. Please enable it in app settings.",
            textAlign = TextAlign.Center
        )
    }
}
