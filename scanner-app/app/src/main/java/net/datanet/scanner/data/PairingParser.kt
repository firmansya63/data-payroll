package net.datanet.scanner.data

/**
 * Parser payload QR pairing.
 *
 * Format dari server (Device::pairingPayload):
 *   payroll://pair?id={id}&token={plaintext}
 *
 * Juga menerima format yang lebih longgar, mis. kalau QR pernah di-generate
 * dengan prefix lain — yang penting ada `id` dan `token` di query string.
 */
object PairingParser {

    data class Pairing(val deviceId: Long, val token: String)

    private const val SCHEME = "payroll"
    private const val HOST = "pair"

    fun parse(raw: String): Pairing? {
        val text = raw.trim()
        if (text.isEmpty()) return null

        // Cepat tolak QR karyawan (EMP-xxx) — jangan sampai dianggap pairing.
        if (text.startsWith("EMP-", ignoreCase = true)) return null

        val query = when {
            text.startsWith("$SCHEME://$HOST") -> text.substringAfter("?", "")
            text.startsWith("$SCHEME://") -> text.substringAfter("?", "")
            // Toleransi: "id=..&token=.." tanpa scheme
            text.contains("token=") && text.contains("id=") -> text
            else -> return null
        }

        val params = query.split("&")
            .mapNotNull { part ->
                val idx = part.indexOf("=")
                if (idx <= 0) null
                else part.substring(0, idx) to part.substring(idx + 1)
            }
            .toMap()

        val id = params["id"]?.toLongOrNull() ?: return null
        val token = params["token"]?.takeIf { it.length >= 20 } ?: return null

        return Pairing(deviceId = id, token = token)
    }
}
