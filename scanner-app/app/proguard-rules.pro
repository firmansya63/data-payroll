# ML Kit barcode scanning: model dibundel, tapi class internal sering
# kena R8. Rule di bawah ini untuk menjaga class yang dipanggil lewat reflection
# oleh ML Kit / Gson.
-keep class com.google.mlkit.** { *; }
-keep class com.google.android.gms.internal.mlkit_vision_barcode_bundled.** { *; }
-dontwarn com.google.android.gms.**
-dontwarn com.google.mlkit.**

# Gson + DTO
-keep class net.datanet.scanner.data.** { *; }
-keepattributes Signature
-keepattributes *Annotation*

# OkHttp / Retrofit
-dontwarn okhttp3.**
-dontwarn retrofit2.**
-dontwarn okio.**
