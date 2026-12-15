<?php

namespace App\Providers;

use Illuminate\Cache\RateLimiting\Limit;
use Illuminate\Foundation\Support\Providers\RouteServiceProvider as ServiceProvider;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\RateLimiter;
use Illuminate\Support\Facades\Route;

class RouteServiceProvider extends ServiceProvider
{
    /**
     * The path to your application's "home" route.
     *
     * Typically, users are redirected here after authentication.
     *
     * @var string
     */
    public const HOME = '/';

    /**
     * Define your route model bindings, pattern filters, and other route configuration.
     */
    public function boot(): void
    {
        RateLimiter::for('api', function (Request $request) {
            // Route scanner sudah punya limiter sendiri ('scans', per perangkat).
            // Jangan dihitung dua kali, karena satu IP kantor bisa dipakai banyak perangkat.
            if ($request->is('api/scanner/*') || $request->is('api/scan-store')) {
                return Limit::none();
            }

            return Limit::perMinute(60)->by($request->user()?->id ?: $request->ip());
        });

        /*
         * Rate limit khusus scan absensi: dibatasi per PERANGKAT, bukan per IP
         * (beberapa perangkat bisa satu WiFi/IP kantor).
         * 30 scan per menit = cukup longgar untuk antrean karyawan, tetap mencegah
         * token bocor dipakai bruteforce.
         */
        RateLimiter::for('scans', function (Request $request) {
            $device = $request->attributes->get('device');
            $key = $device?->id ? 'device:'.$device->id : 'ip:'.$request->ip();

            return Limit::perMinute(30)->by($key)->response(function () {
                return response()->json([
                    'error'   => 'rate_limited',
                    'message' => 'Terlalu banyak scan dalam waktu singkat. Coba lagi sebentar.',
                ], 429);
            });
        });

        $this->routes(function () {
            Route::middleware('api')
                ->prefix('api')
                ->group(base_path('routes/api.php'));

            Route::middleware('web')
                ->group(base_path('routes/web.php'));
        });
    }
}
