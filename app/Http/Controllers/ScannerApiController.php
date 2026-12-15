<?php

namespace App\Http\Controllers;

use App\Models\Device;
use App\Services\PresenceScanService;
use Illuminate\Http\Request;

/**
 * Endpoint untuk aplikasi Android native (scanner absensi).
 *
 * Semua route di sini dilindungi middleware `device.token`, jadi tidak ada
 * sesi/cookie yang dipakai. Perangkat mengirim header X-Device-Token.
 */
class ScannerApiController extends Controller
{
    public function __construct(private PresenceScanService $scanner)
    {
    }

    /**
     * POST /api/scan-store
     * Body JSON: { "code": "EMP-123" }
     *
     * Respons sama persis dengan endpoint web (presences/scan-store) karena
     * keduanya memakai PresenceScanService.
     */
    public function store(Request $request)
    {
        $validated = $request->validate([
            'code' => 'required|string|max:255',
        ]);

        /** @var Device $device */
        $device = $request->attributes->get('device');

        $result = $this->scanner->handle($validated['code'], $device, null);

        return response()->json($result, ($result['success'] ?? false) ? 200 : 404);
    }

    /**
     * GET /api/scanner/ping
     * Dipakai aplikasi untuk validasi token saat pairing / health-check.
     */
    public function ping(Request $request)
    {
        /** @var Device $device */
        $device = $request->attributes->get('device');

        return response()->json([
            'ok'      => true,
            'device'  => [
                'id'   => $device->id,
                'name' => $device->name,
            ],
            'server_time' => now()->toIso8601String(),
        ]);
    }
}
