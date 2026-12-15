<?php

namespace App\Http\Controllers;

use App\Helpers\BarcodeGenerator;
use App\Models\Device;
use Illuminate\Http\Request;

/**
 * Manajemen perangkat scanner absensi (khusus admin).
 *
 * Alur pairing:
 *  1. Admin klik "Tambah Perangkat" → isi nama (mis. "Scanner Lobi").
 *  2. Server generate token (disimpan hash-nya), lalu tampilkan QR pairing
 *     berisi  payroll://pair?id={id}&token={plaintext}
 *  3. Aplikasi Android scan QR itu sekali → simpan token → selesai.
 *     Plaintext token tidak bisa dilihat lagi setelah halaman ini ditutup.
 */
class DeviceController extends Controller
{
    public function index()
    {
        $devices = Device::with('creator')->latest()->get();

        return view('devices.index', compact('devices'));
    }

    /**
     * Buat perangkat baru + token, lalu tampilkan QR pairing.
     * Token plaintext dikirim ke view HANYA di respons ini (flash session).
     */
    public function store(Request $request)
    {
        $data = $request->validate([
            'name' => ['required', 'string', 'max:100'],
        ]);

        $device = Device::create([
            'name'        => $data['name'],
            'token_hash'  => '',  // diisi oleh issueToken()
            'is_active'   => true,
            'created_by'  => $request->user()->id,
        ]);

        $plainToken = $device->issueToken();

        return redirect()
            ->route('devices.show', $device)
            ->with('pairing', [
                'device_id' => $device->id,
                'name'      => $device->name,
                'token'     => $plainToken,
                'payload'   => $device->pairingPayload($plainToken),
            ]);
    }

    /**
     * Halaman detail perangkat. Kalau ada flash 'pairing' (baru dibuat),
     * tampilkan QR pairing + token plaintext.
     */
    public function show(Device $device)
    {
        $pairing = session('pairing');
        $pairing = is_array($pairing) && ($pairing['device_id'] ?? null) === $device->id ? $pairing : null;

        $qrImage = $pairing
            ? BarcodeGenerator::generateSimpleQRCode($pairing['payload'], 300)
            : null;

        return view('devices.show', compact('device', 'pairing', 'qrImage'));
    }

    /**
     * Ganti token (mis. HP hilang). QR baru ditampilkan di halaman detail.
     */
    public function regenerate(Device $device)
    {
        $plainToken = $device->issueToken();

        return redirect()
            ->route('devices.show', $device)
            ->with('pairing', [
                'device_id' => $device->id,
                'name'      => $device->name,
                'token'     => $plainToken,
                'payload'   => $device->pairingPayload($plainToken),
            ])
            ->with('ok', 'Token baru dibuat. Perangkat lama otomatis tidak bisa dipakai.');
    }

    /**
     * Aktifkan / nonaktifkan perangkat (cabut akses tanpa hapus riwayat).
     */
    public function toggle(Device $device)
    {
        $device->update(['is_active' => ! $device->is_active]);

        return back()->with('ok', $device->is_active
            ? "Perangkat {$device->name} diaktifkan."
            : "Perangkat {$device->name} dinonaktifkan.");
    }

    public function destroy(Device $device)
    {
        $device->delete();

        return redirect()->route('devices.index')->with('ok', "Perangkat {$device->name} dihapus.");
    }
}
