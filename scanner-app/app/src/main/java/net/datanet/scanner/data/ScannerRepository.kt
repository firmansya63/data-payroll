package net.datanet.scanner.data

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/** Hasil panggilan API yang sudah dinormalkan, termasuk pesan error server. */
sealed interface ApiResult<out T> {
    data class Ok<T>(val value: T) : ApiResult<T>

    /** Server menjawab tapi kita gagal/error (4xx/5xx) — body mungkin berisi pesan. */
    data class Failed(
        val message: String,
        val errorCode: String? = null,
        val httpStatus: Int? = null
    ) : ApiResult<Nothing>

    /** Tidak ada koneksi / timeout. */
    data class Offline(val message: String) : ApiResult<Nothing>
}

/**
 * Klien HTTP tunggal untuk semua panggilan ke server Laravel.
 *
 * Header X-Device-Token disisipkan lewat interceptor, jadi kode UI tidak
 * pernah menyentuh token.
 */
class ScannerRepository(private val store: DeviceStore) {

    private class TokenInterceptor(private val store: DeviceStore) : Interceptor {
        override fun intercept(chain: Interceptor.Chain): okhttp3.Response {
            val builder = chain.request().newBuilder()
            val token = store.token
            if (token.isNotEmpty()) {
                builder.header("X-Device-Token", token)
            }
            builder.header("Accept", "application/json")
            return chain.proceed(builder.build())
        }
    }

    private val client: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(TokenInterceptor(store))
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = if (net.datanet.scanner.BuildConfig.DEBUG) {
                    HttpLoggingInterceptor.Level.BASIC
                } else {
                    HttpLoggingInterceptor.Level.NONE
                }
            }
        )
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()

    private val api: ScannerApi = Retrofit.Builder()
        .baseUrl(net.datanet.scanner.BuildConfig.SERVER_URL.trimEnd('/') + "/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ScannerApi::class.java)

    suspend fun ping(): ApiResult<PingResponse> = call { api.ping() }

    suspend fun scanStore(code: String): ApiResult<ScanResponse> = call { api.scanStore(ScanRequest(code)) }

    /**
     * Normalkan semua jenis kegagalan:
     *  - HTTP 4xx/5xx  → ApiResult.Failed dengan pesan dari body JSON server
     *  - IOException   → ApiResult.Offline ("tidak ada koneksi")
     */
    private suspend fun <T> call(block: suspend () -> T): ApiResult<T> {
        return try {
            ApiResult.Ok(block())
        } catch (e: HttpException) {
            val body = runCatching { e.response()?.errorBody()?.string() }.getOrNull().orEmpty()
            val parsed = runCatching {
                com.google.gson.Gson().fromJson(body, ApiErrorBody::class.java)
            }.getOrNull()

            ApiResult.Failed(
                message = parsed?.message
                    ?: parsed?.error
                    ?: "Server menolak permintaan (HTTP ${e.response()?.code() ?: 0}).",
                errorCode = parsed?.error,
                httpStatus = e.response()?.code()
            )
        } catch (e: java.io.IOException) {
            ApiResult.Offline("Tidak dapat menghubungi server. Periksa koneksi internet.")
        } catch (e: Exception) {
            ApiResult.Failed(e.message ?: "Terjadi kesalahan tak terduga.")
        }
    }

    private data class ApiErrorBody(
        val error: String? = null,
        val message: String? = null
    )
}
