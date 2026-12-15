package net.datanet.scanner.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import net.datanet.scanner.ScannerViewModel
import net.datanet.scanner.scan.QrAnalyzer
import net.datanet.scanner.ui.theme.BrandBlue
import net.datanet.scanner.ui.theme.ErrorRed
import net.datanet.scanner.ui.theme.MutedText
import net.datanet.scanner.ui.theme.SuccessGreen

/**
 * Kamera untuk scan QR pairing (payroll://pair?id=..&token=..).
 *
 * Begitu QR terbaca, payload dikirim ke ViewModel untuk divalidasi ke server
 * lewat /api/scanner/ping. Kalau valid, layar otomatis pindah ke layar scan.
 */
@Composable
fun PairingScannerScreen(
    vm: ScannerViewModel,
    cameraPermissionGranted: Boolean,
    onRequestCameraPermission: () -> Unit,
) {
    val analyzer = remember { QrAnalyzer() }

    // Buka kunci kamera setelah pemeriksaan pairing selesai (sukses atau gagal).
    androidx.compose.runtime.LaunchedEffect(vm.pairingBusy) {
        if (!vm.pairingBusy) analyzer.resume()
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {

        if (cameraPermissionGranted) {
            CameraQrPreview(
                analyzer = analyzer,
                onQrDetected = { raw ->
                    // Kunci analyzer selama pairing divalidasi.
                    analyzer.pause()
                    vm.submitPairingPayload(raw)
                }
            )
        } else {
            Column(
                modifier = Modifier.align(Alignment.Center).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Izin kamera diperlukan untuk scan QR pairing.",
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    fontSize = 14.sp
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onRequestCameraPermission,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                ) {
                    Text("Izinkan Kamera", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Overlay panduan di tengah.
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(240.dp)
                .border(2.dp, Color(0xFF94A3B8), RoundedCornerShape(24.dp))
        )

        // Info atas.
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 48.dp, start = 24.dp, end = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Scan QR Pairing",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Arahkan kamera ke QR di halaman Perangkat Absensi",
                color = MutedText,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }

        // Pesan error + tombol kembali di bawah.
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val msg = vm.pairingMessage
            if (!msg.isNullOrBlank()) {
                Text(
                    text = msg,
                    color = if (msg.startsWith("Terhubung")) SuccessGreen else ErrorRed,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                )
                if (vm.pairingBusy) {
                    Text("Memeriksa ke server...", color = Color.White, fontSize = 12.sp)
                }
            }

            Button(
                onClick = { vm.stopPairScanner() },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155))
            ) {
                Text("Kembali", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}
