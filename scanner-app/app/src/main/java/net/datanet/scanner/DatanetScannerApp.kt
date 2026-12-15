package net.datanet.scanner

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import net.datanet.scanner.scan.QrAnalyzer
import net.datanet.scanner.ui.PairingScreen
import net.datanet.scanner.ui.ScannerScreen
import net.datanet.scanner.ui.theme.DatanetScannerTheme

@Composable
fun DatanetScannerApp(
    cameraPermissionGranted: Boolean,
    onRequestCameraPermission: () -> Unit,
) {
    val context = LocalContext.current
    val vm: ScannerViewModel = viewModel(
        factory = remember {
            ScannerViewModel.factory(
                store = AppContainer.store(context),
                repository = AppContainer.repository(context)
            )
        }
    )

    // Satu analyzer untuk seluruh app: ML Kit scanner dibuat sekali, dipakai
    // bersama oleh layar pairing dan layar scan (hindari 2 BarcodeScanner).
    val analyzer = remember { QrAnalyzer() }
    DisposableEffect(analyzer) {
        onDispose { analyzer.close() }
    }

    DatanetScannerTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(Modifier.fillMaxSize()) {
                if (!vm.isPaired) {
                    PairingScreen(
                        vm = vm,
                        analyzer = analyzer,
                        cameraPermissionGranted = cameraPermissionGranted,
                        onRequestCameraPermission = onRequestCameraPermission
                    )
                } else {
                    ScannerScreen(
                        vm = vm,
                        analyzer = analyzer,
                        cameraPermissionGranted = cameraPermissionGranted,
                        onRequestCameraPermission = onRequestCameraPermission
                    )
                }
            }
        }
    }
}
