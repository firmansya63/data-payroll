package net.datanet.scanner.data

import com.google.gson.annotations.SerializedName

/**
 * DTO untuk endpoint /api/scan-store.
 *
 * Bentuk respons mengikuti PresenceScanService di Laravel — jangan diubah
 * tanpa mengubah sisi server.
 */
data class ScanRequest(
    val code: String
)

data class ScanResponse(
    val success: Boolean = false,
    val already: Boolean = false,
    val message: String = "",
    val employee: EmployeeDto? = null,
    val presence: PresenceDto? = null,
    val time: String? = null,
    // Diisi kalau server menolak (401/429) — lihat ApiError.
    val error: String? = null
)

data class EmployeeDto(
    val id: Long = 0,
    val nama: String = "",
    val jabatan: String = ""
)

data class PresenceDto(
    val id: Long = 0,
    @SerializedName("employee_id") val employeeId: Long = 0,
    val tanggal: String? = null,
    val status: String = "",
    @SerializedName("device_id") val deviceId: Long? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

/** Respons GET /api/scanner/ping */
data class PingResponse(
    val ok: Boolean = false,
    val device: DeviceDto? = null,
    @SerializedName("server_time") val serverTime: String? = null
)

data class DeviceDto(
    val id: Long = 0,
    val name: String = ""
)
