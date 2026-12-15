plugins {
    id("com.android.application") version "9.1.1" apply false
    // AGP 9.x punya built-in Kotlin, plugin org.jetbrains.kotlin.android TIDAK dipakai lagi.
    // Plugin Compose Compiler tetap perlu, dan versinya menentukan versi KGP yang dipakai.
    id("org.jetbrains.kotlin.plugin.compose") version "2.2.21" apply false
}
