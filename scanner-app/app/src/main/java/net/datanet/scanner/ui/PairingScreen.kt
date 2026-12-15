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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
 * Layar pertama saat aplikasi belum terdaftar ke server.
 *
 * Dua cara pairing:
 *  1. Scan QR pairing dari halaman admin (paling mudah) — pakai kamera.
 *  2. Tempel payload manual ("payroll://pair?id=..&token=..") kalau kamera bermasalah.
 */
@Composable
fun PairingScreen(
    vm: ScannerViewModel,
    analyzer: QrAnalyzer,
    cameraPermissionGranted: Boolean,
    onRequestCameraPermission: () -> Unit,
) {
    // Kalau kamera sedang dipakai untuk scan QR pairing, tampilkan layar kamera.
    if (vm.showPairScanner) {
        PairingScannerScreen(
            vm = vm,
            analyzer = analyzer,
            cameraPermissionGranted = cameraPermissionGranted,
            onRequestCameraPermission = onRequestCameraPermission,
        )
        return
    }

    var manualPayload by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(28.dp))
                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(28.dp))
                .padding(24.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Datanet Scanner",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = BrandBlue,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Pairing Perangkat",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF0F172A)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Scan QR pairing dari menu Perangkat Absensi di web, atau tempel payload QR di bawah.",
                    fontSize = 13.sp,
                    color = MutedText,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(20.dp))

                Button(
                    onClick = { vm.startPairScanner() },
                    enabled = !vm.pairingBusy,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                ) {
                    Text("Scan QR Pairing", fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = "atau input manual",
                    fontSize = 12.sp,
                    color = MutedText
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = manualPayload,
                    onValueChange = { manualPayload = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("payroll://pair?id=..&token=..", fontSize = 12.sp) },
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.sp),
                    singleLine = false,
                    maxLines = 3,
                    enabled = !vm.pairingBusy
                )

                Spacer(Modifier.height(10.dp))

                Button(
                    onClick = { vm.submitPairingPayload(manualPayload) },
                    enabled = manualPayload.isNotBlank() && !vm.pairingBusy,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                ) {
                    Text(
                        if (vm.pairingBusy) "Memeriksa..." else "Daftarkan Perangkat",
                        fontWeight = FontWeight.Bold
                    )
                }

                val msg = vm.pairingMessage
                if (!msg.isNullOrBlank()) {
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = msg,
                        fontSize = 13.sp,
                        color = if (msg.startsWith("Terhubung")) SuccessGreen else ErrorRed,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
