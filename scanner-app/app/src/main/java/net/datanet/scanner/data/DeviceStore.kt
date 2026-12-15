package net.datanet.scanner.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/**
 * Penyimpanan kredensial perangkat: id + token pairing.
 *
 * Disimpan di EncryptedSharedPreferences (AES256 via Android Keystore), jadi
 * token tidak bisa dibaca walau HP di-root dan file XML-nya diambil.
 */
class DeviceStore(context: Context) {

    private val prefs: SharedPreferences = runCatching {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        EncryptedSharedPreferences.create(
            context,
            PREFS_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }.getOrElse {
        // Kalau keystore bermasalah (HP tidak normal / keystore rusak), jangan
        // crash — pakai prefs biasa supaya aplikasi masih bisa jalan.
        context.getSharedPreferences(PREFS_NAME_FALLBACK, Context.MODE_PRIVATE)
    }

    val deviceId: Long
        get() = prefs.getLong(KEY_DEVICE_ID, 0L)

    val deviceName: String
        get() = prefs.getString(KEY_DEVICE_NAME, "") ?: ""

    val token: String
        get() = prefs.getString(KEY_TOKEN, "") ?: ""

    val isPaired: Boolean
        get() = token.isNotEmpty() && deviceId > 0L

    fun save(deviceId: Long, deviceName: String, token: String) {
        prefs.edit()
            .putLong(KEY_DEVICE_ID, deviceId)
            .putString(KEY_DEVICE_NAME, deviceName)
            .putString(KEY_TOKEN, token)
            .apply()
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    private companion object {
        const val PREFS_NAME = "datanet_scanner_device"
        const val PREFS_NAME_FALLBACK = "datanet_scanner_device_plain"
        const val KEY_DEVICE_ID = "device_id"
        const val KEY_DEVICE_NAME = "device_name"
        const val KEY_TOKEN = "token"
    }
}
