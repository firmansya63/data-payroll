<?php

namespace App\Http\Middleware;

use App\Models\Device;
use Closure;
use Illuminate\Http\Request;
use Symfony\Component\HttpFoundation\Response;

/**
 * Autentikasi berbasis token perangkat (aplikasi Android scanner absensi).
 *
 * Header yang diharapkan:
 *   X-Device-Token: <64 karakter hex>
 *
 * Kalau valid, model Device ditaruh di $request->attributes->get('device'),
 * dan bisa diambil lewat $request->device() (lihat Request::macro di
 * AppServiceProvider) atau langsung dari attributes.
 *
 * Perangkat dicabut (is_active=false) → 401 {"error":"device_revoked"}.
 * Token tidak dikenali → 401 {"error":"invalid_device_token"}.
 */
class DeviceTokenAuth
{
    public function handle(Request $request, Closure $next): Response
    {
        $token = (string) $request->header('X-Device-Token', '');

        if ($token === '') {
            return response()->json([
                'error'   => 'device_token_missing',
                'message' => 'Header X-Device-Token wajib dikirim.',
            ], 401);
        }

        $device = Device::findByPlainToken($token);

        if (! $device) {
            // Bisa jadi token benar tapi perangkat sudah dicabut → pesan lebih jelas.
            $revoked = Device::where('token_hash', Device::hashToken($token))->first();

            if ($revoked) {
                return response()->json([
                    'error'   => 'device_revoked',
                    'message' => 'Perangkat ini sudah dinonaktifkan. Hubungi admin.',
                ], 401);
            }

            return response()->json([
                'error'   => 'invalid_device_token',
                'message' => 'Token perangkat tidak dikenali.',
            ], 401);
        }

        $request->attributes->set('device', $device);

        // Catat aktivitas perangkat tanpa menunggu query tambahan di tiap aksi.
        $device->forceFill([
            'last_seen_at' => now(),
            'last_ip'      => $request->ip(),
        ])->save();

        return $next($request);
    }
}
