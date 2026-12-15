package net.datanet.scanner

import android.content.Context
import net.datanet.scanner.data.DeviceStore
import net.datanet.scanner.data.ScannerRepository

/**
 * Service locator sederhana. Tidak pakai DI framework supaya APK tetap kecil
 * dan build cepat.
 */
object AppContainer {
    @Volatile private var store: DeviceStore? = null
    @Volatile private var repository: ScannerRepository? = null

    fun store(context: Context): DeviceStore {
        return store ?: synchronized(this) {
            store ?: DeviceStore(context.applicationContext).also { store = it }
        }
    }

    fun repository(context: Context): ScannerRepository {
        return repository ?: synchronized(this) {
            repository ?: ScannerRepository(store(context)).also { repository = it }
        }
    }
}
