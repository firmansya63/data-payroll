package net.datanet.scanner.data

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ScannerApi {

    /** GET /api/scanner/ping — validasi token + health check. */
    @GET("api/scanner/ping")
    suspend fun ping(): PingResponse

    /** POST /api/scan-store — kirim kode karyawan hasil scan QR. */
    @POST("api/scan-store")
    suspend fun scanStore(@Body request: ScanRequest): ScanResponse
}
