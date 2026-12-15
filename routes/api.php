<?php

use Illuminate\Http\Request;
use Illuminate\Support\Facades\Route;

/*
|--------------------------------------------------------------------------
| API Routes
|--------------------------------------------------------------------------
|
| Here is where you can register API routes for your application. These
| routes are loaded by the RouteServiceProvider and all of them will
| be assigned to the "api" middleware group. Make something great!
|
*/

Route::middleware('auth:sanctum')->get('/user', function (Request $request) {
    return $request->user();
});

/*
 * Info untuk aplikasi Android (Capacitor).
 * Dipakai kalau suatu saat URL server berubah: APK lama akan mmbaca ini
 * supaya bisa diarahkan ke domain baru tanpa build ulang.
 */
Route::get('/mobile-config', function () {
    return response()->json([
        'app'      => config('app.name'),
        'api_base' => rtrim(config('app.url'), '/'),
        'min_android_version' => 8,
    ]);
});

/*
 * Aplikasi Android native scanner absensi.
 * Tidak pakai sesi/cookie: setiap request wajib header X-Device-Token.
 */
Route::middleware(['device.token', 'throttle:scans'])->group(function () {
    Route::get('/scanner/ping', [\App\Http\Controllers\ScannerApiController::class, 'ping']);
    Route::post('/scan-store',   [\App\Http\Controllers\ScannerApiController::class, 'store']);
});
