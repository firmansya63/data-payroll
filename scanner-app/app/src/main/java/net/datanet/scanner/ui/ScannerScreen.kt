package net.datanet.scanner.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import net.datanet.scanner.ScanUiState
import net.datanet.scanner.ScannerViewModel
import net.datanet.scanner.scan.QrAnalyzer
import net.datanet.scanner.ui.theme.BrandBlue
import net.datanet.scanner.ui.theme.ErrorRed
import net.datanet.scanner.ui.theme.MutedText
import net.datanet.scanner.ui.theme.SuccessGreen
import net.datanet.scanner.ui.theme.WarningAmber

/**
 * Layar utama: kamera full-screen + hasil scan dalam kartu.
 *
 * Hasil scan ditampilkan 3 detik lalu hilang otomatis (sama seperti
 * presences/scan di web), kemudian siap scan berikutnya.
 */
@Composable
fun ScannerScreen(
    vm: ScannerViewModel,
    analyzer: QrAnalyzer,
    cameraPermissionGranted: Boolean,
    onRequestCameraPermission: () -> Unit,
) {
    // Auto-reset hasil setelah 3 detik.
    LaunchedEffect(vm.scanState) {
        val state = vm.scanState
        if (state is ScanUiState.Result || state is ScanUiState.Error) {
            delay(3000)
            vm.resetScan()
        }
    }

    // Kunci analyzer saat hasil sedang dikirim/ditampilkan.
    LaunchedEffect(vm.scanState) {
        when (vm.scanState) {
            ScanUiState.Idle, ScanUiState.Scanning -> analyzer.resume()
            is ScanUiState.Sending -> analyzer.pause()
            is ScanUiState.Result -> analyzer.pause()
            is ScanUiState.Error -> analyzer.pause()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {

        if (cameraPermissionGranted) {
            CameraQrPreview(
                analyzer = analyzer,
                onQrDetected = { code -> vm.onQrDetected(code) }
            )
        } else {
            Column(
                modifier = Modifier.align(Alignment.Center).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Izin kamera diperlukan untuk scan QR absensi.",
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

        // Bingkai panduan.
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(260.dp)
                .border(3.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(24.dp))
        )

        // Header atas: nama perangkat + status koneksi.
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(top = 40.dp, start = 20.dp, end = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Scanner Absensi",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = vm.deviceName.ifBlank { "Perangkat" },
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 12.sp
            )
            Spacer(Modifier.height(2.dp))
            val statusText = when (vm.lastSeenOnline) {
                true -> "● Terhubung"
                false -> "○ Offline"
                null -> ""
            }
            if (statusText.isNotEmpty()) {
                Text(
                    text = statusText,
                    color = if (vm.lastSeenOnline == true) Color(0xFF34D399) else Color(0xFFFBBF24),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Kartu hasil di bawah.
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            when (val state = vm.scanState) {
                ScanUiState.Idle -> {
                    Button(
                        onClick = { vm.unpair() },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155).copy(alpha = 0.85f))
                    ) {
                        Text("Putuskan Perangkat", color = Color.White, fontSize = 13.sp)
                    }
                }

                is ScanUiState.Sending -> {
                    ResultCard(
                        bg = Color(0xFF1E293B).copy(alpha = 0.9f),
                        border = Color(0xFF334155),
                        title = "Memproses...",
                        message = "Mengirim data ke server",
                        titleColor = Color.White,
                        messageColor = Color.White.copy(alpha = 0.75f)
                    )
                }

                ScanUiState.Scanning -> {
                    Text(
                        text = "Arahkan kamera ke QR karyawan",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }

                is ScanUiState.Result -> {
                    val r = state.response
                    when {
                        !r.success -> ResultCard(
                            bg = Color(0xFFFEF2F2),
                            border = ErrorRed,
                            title = "Gagal",
                            message = r.message,
                            titleColor = ErrorRed,
                            messageColor = ErrorRed
                        )
                        r.already -> ResultCard(
                            bg = Color(0xFFFFFBEB),
                            border = WarningAmber,
                            title = r.employee?.nama ?: "Sudah Absen",
                            message = r.message,
                            titleColor = WarningAmber,
                            messageColor = Color(0xFF92400E)
                        )
                        else -> ResultCard(
                            bg = Color(0xFFECFDF5),
                            border = SuccessGreen,
                            title = r.employee?.nama ?: "Berhasil",
                            message = r.message,
                            titleColor = SuccessGreen,
                            messageColor = Color(0xFF065F46),
                            time = r.time
                        )
                    }
                }

                is ScanUiState.Error -> {
                    ResultCard(
                        bg = Color(0xFFFEF2F2),
                        border = ErrorRed,
                        title = if (state.code == null) "Koneksi Gagal" else "Gagal",
                        message = state.message,
                        titleColor = ErrorRed,
                        messageColor = ErrorRed
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultCard(
    bg: Color,
    border: Color,
    title: String,
    message: String,
    titleColor: Color,
    messageColor: Color,
    time: String? = null,
) {
    Row(
        modifier = Modifier
            .widthIn(max = 480.dp)
            .fillMaxWidth()
            .background(bg, RoundedCornerShape(20.dp))
            .border(1.dp, border, RoundedCornerShape(20.dp))
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = title,
                color = titleColor,
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = message,
                color = messageColor,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
            if (time != null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = time,
                    color = messageColor.copy(alpha = 0.7f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
