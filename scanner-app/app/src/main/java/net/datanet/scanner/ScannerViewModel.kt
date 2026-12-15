package net.datanet.scanner

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import net.datanet.scanner.data.ApiResult
import net.datanet.scanner.data.DeviceStore
import net.datanet.scanner.data.PairingParser
import net.datanet.scanner.data.ScanResponse
import net.datanet.scanner.data.ScannerRepository

/** Status layar scan, menentukan kartu hasil yang ditampilkan. */
sealed interface ScanUiState {
    data object Idle : ScanUiState
    data object Scanning : ScanUiState
    data class Sending(val code: String) : ScanUiState
    data class Result(val response: ScanResponse) : ScanUiState
    data class Error(val message: String, val code: String? = null) : ScanUiState
}

class ScannerViewModel(
    private val store: DeviceStore,
    private val repository: ScannerRepository
) : ViewModel() {

    var isPaired by mutableStateOf(store.isPaired)
        private set

    var deviceName by mutableStateOf(store.deviceName)
        private set

    var pairingMessage by mutableStateOf<String?>(null)
        private set

    var pairingBusy by mutableStateOf(false)
        private set

    /** true = layar pairing menampilkan kamera untuk scan QR pairing. */
    var showPairScanner by mutableStateOf(false)
        private set

    var scanState by mutableStateOf<ScanUiState>(ScanUiState.Idle)
        private set

    var lastSeenOnline by mutableStateOf<Boolean?>(null)
        private set

    // ---------- Pairing ----------

    /** Dipanggil dari hasil scan QR pairing (atau input manual payload). */
    fun submitPairingPayload(raw: String) {
        val pairing = PairingParser.parse(raw)
        if (pairing == null) {
            pairingMessage = "QR tidak dikenali sebagai QR pairing perangkat."
            return
        }
        pairingBusy = true
        pairingMessage = null

        // Simpan dulu, lalu validasi ke server lewat /ping.
        store.save(pairing.deviceId, "", pairing.token)

        viewModelScope.launch {
            when (val res = repository.ping()) {
                is ApiResult.Ok -> {
                    val name = res.value.device?.name.orEmpty().ifEmpty { "Perangkat" }
                    store.save(pairing.deviceId, name, pairing.token)
                    deviceName = name
                    pairingMessage = "Terhubung ke server sebagai \"$name\"."
                    pairingBusy = false
                    isPaired = true
                }
                is ApiResult.Failed -> {
                    store.clear()
                    pairingBusy = false
                    pairingMessage = res.message
                }
                is ApiResult.Offline -> {
                    store.clear()
                    pairingBusy = false
                    pairingMessage = res.message
                }
            }
        }
    }

    fun startPairScanner() {
        pairingMessage = null
        showPairScanner = true
    }

    fun stopPairScanner() {
        showPairScanner = false
    }

    fun cancelPairing() {
        pairingMessage = null
        pairingBusy = false
        showPairScanner = false
    }

    fun unpair() {
        store.clear()
        isPaired = false
        deviceName = ""
        scanState = ScanUiState.Idle
        pairingMessage = null
    }

    // ---------- Scan ----------

    /** Dipanggil setiap kali QR terbaca kamera. */
    fun onQrDetected(code: String) {
        if (scanState is ScanUiState.Sending) return
        if (scanState is ScanUiState.Result) return

        scanState = ScanUiState.Sending(code)
        viewModelScope.launch {
            when (val res = repository.scanStore(code)) {
                is ApiResult.Ok -> {
                    lastSeenOnline = true
                    scanState = ScanUiState.Result(res.value)
                }
                is ApiResult.Failed -> {
                    lastSeenOnline = true
                    if (res.errorCode == "device_revoked" || res.errorCode == "invalid_device_token") {
                        // Token tidak berlaku lagi → paksa pairing ulang.
                        unpair()
                        pairingMessage = res.message
                    } else {
                        scanState = ScanUiState.Error(res.message, res.errorCode)
                    }
                }
                is ApiResult.Offline -> {
                    lastSeenOnline = false
                    scanState = ScanUiState.Error(res.message)
                }
            }
        }
    }

    /** Bersihkan hasil scan, siap scan lagi. */
    fun resetScan() {
        scanState = ScanUiState.Idle
    }

    companion object {
        fun factory(store: DeviceStore, repository: ScannerRepository) =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    ScannerViewModel(store, repository) as T
            }
    }
}
