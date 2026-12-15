import type { CapacitorConfig } from '@capacitor/cli';

const config: CapacitorConfig = {
  appId: 'net.datanet.payroll',
  appName: 'Datanet Payroll',
  /**
   * Capacitor 9 mewajibkan webDir ada. Karena app ini server-side rendering
   * (tanpa bundle JS), webDir hanya berisi halaman shell kosong.
   * WebView tetap memuat aplikasi dari `server.url` di bawah.
   */
  webDir: 'public/app-shell',
  /**
   * App ini adalah aplikasi Laravel (server-side rendering), jadi tidak ada
   * bundle JS lokal. WebView memuat langsung dari server HTTPS.
   *
   * GANTI url di bawah dengan domain produksi Anda sebelum `cap sync`.
   * Harus https:// — kamera (scan QR absensi) & cookie Secure butuh HTTPS.
   */
  server: {
    url: 'https://absen.datanet.biz.id',
    cleartext: false,
    androidScheme: 'https',
    allowNavigation: ['absen.datanet.biz.id'],
  },
  android: {
    allowMixedContent: false,
    captureInput: true,
    webContentsDebuggingEnabled: false,
    backgroundColor: '#EFF6FF',
  },
  plugins: {
    SplashScreen: {
      launchShowDuration: 600,
      backgroundColor: '#EFF6FF',
      androidScaleType: 'CENTER_CROP',
      showSpinner: false,
    },
    StatusBar: {
      style: 'DARK',
      backgroundColor: '#2563EB',
    },
  },
};

export default config;
