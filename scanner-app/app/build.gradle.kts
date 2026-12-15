plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "net.datanet.scanner"
    compileSdk = 36

    defaultConfig {
        applicationId = "net.datanet.scanner"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        // URL server bisa di-override lewat -PserverUrl=... saat build (dipakai CI).
        buildConfigField(
            "String",
            "SERVER_URL",
            "\"${project.findProperty("serverUrl") ?: "https://absen.datanet.biz.id"}\""
        )
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // Signed dengan debug keystore: cukup untuk instal manual ke kiosk.
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // Dengan built-in Kotlin (AGP 9), jvmTarget ikut compileOptions.targetCompatibility.

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    // 2026.06.01 = compose-ui 1.11.4 / material3 1.4.0 (compose 1.12+ butuh compileSdk 37 + AGP 9.2+)
    val composeBom = platform("androidx.compose:compose-bom:2026.06.01")
    implementation(composeBom)

    implementation("androidx.core:core-ktx:1.17.0")
    implementation("androidx.activity:activity-compose:1.11.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.9.4")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.4")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.4")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.material3:material3")

    // CameraX — preview + analisis frame QR
    implementation("androidx.camera:camera-core:1.5.3")
    implementation("androidx.camera:camera-camera2:1.5.3")
    implementation("androidx.camera:camera-lifecycle:1.5.3")
    implementation("androidx.camera:camera-view:1.5.3")

    // ML Kit: deteksi QR native (model dibundel di APK, tidak butuh Play Services)
    implementation("com.google.mlkit:barcode-scanning:17.3.0")

    // HTTP ke server Laravel
    implementation("com.squareup.retrofit2:retrofit:3.0.0")
    implementation("com.squareup.retrofit2:converter-gson:3.0.0")
    implementation("com.squareup.okhttp3:okhttp:5.3.2")
    implementation("com.squareup.okhttp3:logging-interceptor:5.3.2")

    // Penyimpanan token terenkripsi
    implementation("androidx.security:security-crypto:1.1.0")

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")

    testImplementation("junit:junit:4.13.2")
}
