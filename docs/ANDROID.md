# Aplikasi Android (Capacitor) — Datanet Payroll

Aplikasi Laravel ini dibungkus jadi APK Android memakai **Capacitor 9** (WebView).
Kode PHP **tetap di server** — APK hanya jendela WebView yang memuat aplikasi dari
`https://domain-anda/`.

## Prasyarat di komputer build

| Kebutuhan | Versi | Catatan |
|---|---|---|
| JDK | 17 atau lebih baru | Set `JAVA_HOME` |
| Android SDK | platform 37 | via Android Studio / command-line tools |
| Node + npm | 18+ | `npm` di Windows pakai `npm.cmd` (PowerShell bisa blokir `npm.ps1`) |

Cek: `java -version`, `gradlew.bat --version`, `npx cap --version`.

## Alur build

```bat
:: 1. Install dependency (sekali saja)
npm.cmd install

:: 2. Arahkan ke domain produksi, ganti di capacitor.config.ts -> server.url
::    (HARUS https:// — kamera & cookie Secure butuh HTTPS)

:: 3. Sinkronisasi web + plugin ke project Android
npm.cmd run cap:sync

:: 4. Build APK debug (untuk dites)
npm.cmd run android:debug
::    hasil: android\app\build\outputs\apk\debug\app-debug.apk

:: 5. Build AAB rilis (untuk Play Store)
npm.cmd run android:release
::    hasil: android\app\build\outputs\bundle\release\app-release.aab
```

Atau lewat Android Studio: `npm.cmd run cap:open`.

## Yang sudah diatur di project Android

| Bagian | File | Isi |
|---|---|---|
| URL server, nama app, splash | `capacitor.config.ts` | `server.url`, `server.allowNavigation` |
| Izin kamera | `android/app/src/main/AndroidManifest.xml` | `CAMERA`, `INTERNET`, `uses-feature camera` |
| Izin runtime kamera + link tetap di WebView | `MainActivity.java` | `BridgeWebViewClient` override + cookie |
| Ikon launcher | `res/mipmap-*` | logo Datanet (dari `public/icon-512.png`) |
| Splash screen | `res/drawable-port-*/splash.png`, `drawable-land-*` | logo di tengah, latar `#EFF6FF` |
| Regen splash | `android/res-splash.ps1` | jalankan kalau logo berubah |

## Fitur yang perlu diperhatikan

- **Scan QR absensi** (`presences/scan`) — memakai `getUserMedia` lewat
  `html5-qrcode`. Izin kamera ditangani `BridgeWebChromeClient` bawaan Capacitor;
  **jangan** set `WebChromeClient` sendiri di `MainActivity`.
- **Cetak slip/nota** — memakai `window.print()`. WebView Android tidak
  mendukung `window.print()` penuh di semua versi; di Android modern akan
  memunculkan dialog print sistem. Kalau perlu PDF, tambahkan endpoint generate
  PDF server-side.
- **Link `target="_blank"`** (slip gaji, nota) dibuka di WebView yang sama
  (`MainActivity.handleUrl`) supaya sesi login tidak hilang saat pindah ke
  browser eksternal.
- **Tombol back** — kembali di dalam WebView dulu, baru keluar app.

## Keamanan

- APK release perlu **keystore** (`android/app/*.jks`) — jangan commit
  (sudah di-`.gitignore`).
- Simpan `keystore.properties` di luar repo.

## Setelah APK jadi

1. Install APK di perangkat.
2. Buka app → login sebagai `admin@datanet.net` / `password` (atau akun absensi).
3. Untuk scan QR: buka `/presences/scan`, izinkan kamera saat diminta.
