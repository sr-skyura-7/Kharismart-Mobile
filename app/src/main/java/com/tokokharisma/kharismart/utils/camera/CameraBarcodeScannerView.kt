package com.tokokharisma.kharismart.utils.camera

import android.annotation.SuppressLint
import androidx.camera.core.CameraControl
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

@Composable
fun CameraBarcodeScannerView(
    onBarcodeDetected: (String) -> Unit,
    modifier: Modifier = Modifier,
    isTorchEnabled: Boolean = false
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnBarcodeDetected by rememberUpdatedState(onBarcodeDetected)

    var cameraControl by remember { mutableStateOf<CameraControl?>(null) }
    var cameraProviderRef by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    var scannerRef by remember { mutableStateOf<BarcodeScanner?>(null) }
    val isDisposed = remember { AtomicBoolean(false) }

    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    val confirmationFilter = remember {
        BarcodeConfirmationFilter(
            requiredConsecutiveMatches = 2,
            maxFrameIntervalMs = 400L
        )
    }
    var lastScannedTime by remember { mutableLongStateOf(0L) }

    LaunchedEffect(isTorchEnabled, cameraControl) {
        try {
            cameraControl?.enableTorch(isTorchEnabled)
        } catch (_: Exception) {
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            isDisposed.set(true)
            confirmationFilter.reset()
            try {
                cameraProviderRef?.unbindAll()
            } catch (_: Exception) {
            }
            try {
                scannerRef?.close()
            } catch (_: Exception) {
            }
            cameraExecutor.shutdown()
        }
    }

    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx)
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

            cameraProviderFuture.addListener({
                if (isDisposed.get()) return@addListener

                val cameraProvider = try {
                    cameraProviderFuture.get()
                } catch (e: Exception) {
                    e.printStackTrace()
                    return@addListener
                }
                cameraProviderRef = cameraProvider

                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }

                // Retail-safe barcode formats with mandatory checksums or 2D error correction.
                // Code 39 is excluded because it lacks mandatory checksum and misreads small product text.
                val options = BarcodeScannerOptions.Builder()
                    .setBarcodeFormats(
                        Barcode.FORMAT_EAN_13,
                        Barcode.FORMAT_EAN_8,
                        Barcode.FORMAT_UPC_A,
                        Barcode.FORMAT_UPC_E,
                        Barcode.FORMAT_CODE_128,
                        Barcode.FORMAT_QR_CODE
                    )
                    .build()
                val scanner = BarcodeScanning.getClient(options)
                scannerRef = scanner

                if (isDisposed.get()) {
                    try {
                        scanner.close()
                    } catch (_: Exception) {
                    }
                    return@addListener
                }

                val imageAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()

                imageAnalysis.setAnalyzer(cameraExecutor) { imageProxy ->
                    processImageProxy(scanner, imageProxy) { candidateBarcode ->
                        val now = System.currentTimeMillis()
                        // 1500ms post-scan cooldown to prevent continuous duplicate scans
                        if (now - lastScannedTime > 1500L) {
                            // Multi-frame confirmation: require 2 consecutive matching detections within 400ms
                            if (confirmationFilter.onCandidateDetected(candidateBarcode, now)) {
                                lastScannedTime = now
                                currentOnBarcodeDetected(candidateBarcode)
                            }
                        }
                    }
                }

                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                try {
                    cameraProvider.unbindAll()
                    val camera = cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview,
                        imageAnalysis
                    )
                    cameraControl = camera.cameraControl
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }, ContextCompat.getMainExecutor(ctx))

            previewView
        },
        modifier = modifier
    )
}

@SuppressLint("UnsafeOptInUsageError")
private fun processImageProxy(
    scanner: BarcodeScanner,
    imageProxy: ImageProxy,
    onSuccess: (String) -> Unit
) {
    val mediaImage = imageProxy.image
    if (mediaImage != null) {
        val rotationDegrees = imageProxy.imageInfo.rotationDegrees
        val image = InputImage.fromMediaImage(mediaImage, rotationDegrees)

        // ML Kit applies rotation to InputImage; calculate oriented frame dimensions
        val orientedWidth = if (rotationDegrees == 90 || rotationDegrees == 270) {
            imageProxy.height
        } else {
            imageProxy.width
        }
        val orientedHeight = if (rotationDegrees == 90 || rotationDegrees == 270) {
            imageProxy.width
        } else {
            imageProxy.height
        }

        scanner.process(image)
            .addOnSuccessListener { barcodes ->
                if (barcodes.isNotEmpty()) {
                    val candidates = barcodes.map { b ->
                        ScannedBarcodeCandidate(
                            rawValue = b.rawValue,
                            format = b.format,
                            box = b.boundingBox?.let { BarcodeBox(it.left, it.top, it.right, it.bottom) }
                        )
                    }

                    val bestBarcode = BarcodeCandidateSelector.selectBestCandidate(
                        candidates = candidates,
                        imageWidth = orientedWidth,
                        imageHeight = orientedHeight
                    )

                    if (bestBarcode != null) {
                        onSuccess(bestBarcode)
                    }
                }
            }
            .addOnFailureListener {
                // Ignore single frame parsing errors
            }
            .addOnCompleteListener {
                imageProxy.close()
            }
    } else {
        imageProxy.close()
    }
}
