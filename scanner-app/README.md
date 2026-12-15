# Datanet Scanner — aplikasi Android absensi (native)

Aplikasi Kecil khusus **scan QR absensi**. Bukan WebView: kamera pakai
CameraX + ML Kit, jadi kamera muncul cepat dan deteksi QR stabil.

## Alur

```
Pairing (sekali)
  Admin buka web → Pengaturan → Perangkat Absensi → Tambah Perangkat
  → QR pairing tampil → scan dari aplikasi ini
  → token disimpan di EncryptedSharedPreferences

Scan (setiap hari)
  Buka app → arahkan ke QR karyawan (EMP-12)
  → POST /api/scan-store  header: X-Device-Token
  → kartu hasil muncul 3 detik → siap scan lagi
```

## Build lewat GitHub Actions

Repo ini di-build di CI (`.github/workflows/build-scanner.yml`):

- Push ke `main` yang mengenai `scanner-app/**` → build debug + release, lalu
  APK otomatis diunggah ke **GitHub Release `scanner-latest`** (diperbarui
  setiap build, nama file stabil: `datanet-scanner-release.apk` /
  `datanet-scanner-debug.apk`).
- Manual: **Actions → Build Scanner APK → Run workflow**
  - `server_url` (default `https://absen.datanet.biz.id`)
  - `release_tag` (mis. `v1.0.0`) → release ber-tag berisi APK.
- Artifact juga tersedia di tab **Actions → run terakhir → Artifacts**.

Update di perangkat kiosk: unduh `datanet-scanner-release.apk` dari
**Releases → Datanet Scanner (scanner-latest)**, lalu install.

APK release di-sign dengan debug keystore (cukup untuk kiosk internal /
instal manual). Kalau nanti mau Play Store, tambahkan keystore rilis lewat
GitHub Secrets.

## Build lokal (opsional)

Butuh JDK 17 + Android SDK:

```bash
cd scanner-app
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk

# ganti URL server saat build:
./gradlew assembleDebug -PserverUrl=https://absen.datanet.biz.id
```

## Struktur

```
app/src/main/java/net/datanet/scanner/
  MainActivity.kt          entry point: minta izin kamera, pasang Compose
  DatanetScannerApp.kt     pilih layar: pairing vs scan
  ScannerViewModel.kt      state pairing + state scan, panggil repository
  AppContainer.kt          service locator sederhana
  data/
    ApiModels.kt           DTO: ScanRequest/ScanResponse/PingResponse
    ScannerApi.kt          interface Retrofit (api/scanner/ping, api/scan-store)
    ApiResult.kt (di ScannerRepository)  Ok / Failed / Offline
    ScannerRepository.kt   OkHttp + X-Device-Token interceptor + error mapping
    DeviceStore.kt         EncryptedSharedPreferences: id + token
    PairingParser.kt       parse payroll://pair?id=..&token=..
  scan/QrAnalyzer.kt       CameraX ImageAnalysis → ML Kit (QR only)
  ui/
    PairingScreen.kt       layar pairing: tombol scan + input manual
    PairingScannerScreen.kt kamera khusus scan QR pairing
    ScannerScreen.kt       kamera scan + kartu hasil (3 detik)
    CameraQrPreview.kt     PreviewView + ImageAnalysis (KEEP_ONLY_LATEST)
    theme/Theme.kt         warna brand
```

## Endpoint server yang dipakai

| Method | Path | Header | Fungsi |
|---|---|---|---|
| GET | `/api/scanner/ping` | `X-Device-Token` | validasi token, ambil nama perangkat |
| POST | `/api/scan-store` | `X-Device-Token` | body `{"code":"EMP-12"}` |

Kedua endpoint di Laravel dilindungi middleware `device.token`
(`app/Http/Middleware/DeviceTokenAuth.php`), rate limit 30 scan/menit per
perangkat, dan respons scan identik dengan halaman web `presences/scan`.

## Kalau token dicabut di web

Perangkat dinonaktifkan (`Nonaktifkan` di halaman Perangkat Absensi) → aplikasi
menerima `401 device_revoked` → otomatis kembali ke layar pairing.
Tekan **Putuskan Perangkat** di layar scan untuk unpair manual.
