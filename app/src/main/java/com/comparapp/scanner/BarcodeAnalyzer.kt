package com.comparapp.scanner

import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Analizador de imágenes de CameraX que procesa frames utilizando Google ML Kit Barcode Scanning.
 * Cumple con los requerimientos HU01 y RF01:
 * - Detecta códigos en tiempo real.
 * - Restringe el escaneo a los formatos de producto de consumo: EAN-13, EAN-8 y UPC-A.
 */
class BarcodeAnalyzer(
    private val onBarcodeDetected: (codigo: String, formato: String) -> Unit
) : ImageAnalysis.Analyzer {

    // Configuración de formatos solicitados: EAN-13, EAN-8 y UPC-A
    private val options = BarcodeScannerOptions.Builder()
        .setBarcodeFormats(
            Barcode.FORMAT_EAN_13,
            Barcode.FORMAT_EAN_8,
            Barcode.FORMAT_UPC_A
        )
        .build()

    private val scanner = BarcodeScanning.getClient(options)
    private val isDetecting = AtomicBoolean(false)

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image

        if (mediaImage != null && !isDetecting.get()) {
            val image = InputImage.fromMediaImage(
                mediaImage,
                imageProxy.imageInfo.rotationDegrees
            )

            scanner.process(image)
                .addOnSuccessListener { barcodes ->
                    val barcode = barcodes.firstOrNull { b ->
                        !b.rawValue.isNullOrBlank() && (
                            b.format == Barcode.FORMAT_EAN_13 ||
                            b.format == Barcode.FORMAT_EAN_8 ||
                            b.format == Barcode.FORMAT_UPC_A
                        )
                    }

                    if (barcode != null && isDetecting.compareAndSet(false, true)) {
                        val code = barcode.rawValue.orEmpty()
                        val formatoStr = when (barcode.format) {
                            Barcode.FORMAT_EAN_13 -> "EAN-13"
                            Barcode.FORMAT_EAN_8 -> "EAN-8"
                            Barcode.FORMAT_UPC_A -> "UPC-A"
                            else -> "Desconocido"
                        }
                        onBarcodeDetected(code, formatoStr)
                    }
                }
                .addOnFailureListener {
                    // Silenciar fallos de lectura de frames individuales para flujo continuo
                }
                .addOnCompleteListener {
                    imageProxy.close()
                }
        } else {
            imageProxy.close()
        }
    }

    /**
     * Permite reanudar la detección si se desea continuar escaneando.
     */
    fun reset() {
        isDetecting.set(false)
    }
}
