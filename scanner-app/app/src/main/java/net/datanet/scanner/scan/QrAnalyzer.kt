package net.datanet.scanner.scan

import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage

/**
 * Analyzer CameraX → ML Kit.
 *
 * Hanya QR yang di-decode, dan callback dipanggil di main thread (analyzer
 * di-set dengan main executor oleh pemanggil). `pause()` dipakai saat hasil
 * scan sedang dikirim ke server supaya frame berikutnya tidak ikut diproses.
 */
class QrAnalyzer : ImageAnalysis.Analyzer {

    /** Di-set dari UI; dipanggil setiap QR terbaca. */
    @Volatile
    var onQrDetected: ((String) -> Unit)? = null

    private val scanner = BarcodeScanning.getClient(
        BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build()
    )

    @Volatile
    private var paused = false

    fun pause() { paused = true }

    fun resume() { paused = false }

    fun close() {
        runCatching { scanner.close() }
    }

    @androidx.annotation.OptIn(androidx.camera.core.ExperimentalGetImage::class)
    override fun analyze(image: ImageProxy) {
        if (paused) {
            image.close()
            return
        }

        val mediaImage = image.image
        if (mediaImage == null) {
            image.close()
            return
        }

        val input = InputImage.fromMediaImage(mediaImage, image.imageInfo.rotationDegrees)

        scanner.process(input)
            .addOnSuccessListener { barcodes ->
                val raw = barcodes.firstNotNullOfOrNull { it.rawValue }
                if (raw != null && !paused) {
                    onQrDetected?.invoke(raw)
                }
            }
            .addOnCompleteListener { image.close() }
    }
}
