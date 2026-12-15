<?php

namespace App\Services;

use App\Models\Device;
use App\Models\Employee;
use App\Models\Presence;

/**
 * Satu-satunya tempat logika "scan QR → catat presensi".
 *
 * Dipakai oleh:
 *  - PresenceController::scanStore()  → kiosk lewat halaman web (sesi login)
 *  - ScannerApiController::store()    → aplikasi Android native (device token)
 *
 * Keduanya mengembalikan array hasil yang sama, sehingga perilaku di web dan
 * di aplikasi native dijamin identik (termasuk pesan "sudah absen").
 */
class PresenceScanService
{
    /**
     * @return array{success:bool,already?:bool,message:string,employee?:array,presence?:array,time?:string}
     */
    public function handle(string $rawCode, ?Device $device = null, ?int $createdBy = null): array
    {
        $code = trim($rawCode);

        $employee = $this->findEmployee($code);

        if (! $employee) {
            return [
                'success' => false,
                'message' => 'Karyawan tidak ditemukan atau tidak aktif untuk kode: '.$code,
            ];
        }

        $today = now()->toDateString();
        $presence = Presence::where('employee_id', $employee->id)
            ->whereDate('tanggal', $today)
            ->first();

        if ($presence) {
            return [
                'success'  => true,
                'already'  => true,
                'message'  => "{$employee->nama} sudah tercatat absen ({$presence->status}) hari ini pada jam "
                              .$presence->created_at->format('H:i').' WIB',
                'employee' => $this->employeePayload($employee),
                'presence' => $this->presencePayload($presence),
            ];
        }

        $presence = Presence::create([
            'employee_id' => $employee->id,
            'tanggal'     => $today,
            'status'      => 'hadir',
            'created_by'  => $createdBy,
            'device_id'   => $device?->id,
        ]);

        // Tandai kapan perangkat terakhir dipakai, untuk audit di halaman Perangkat.
        if ($device) {
            $device->forceFill(['last_seen_at' => now()])->save();
        }

        return [
            'success'  => true,
            'already'  => false,
            'message'  => "Berhasil! {$employee->nama} ({$employee->jabatan}) tercatat HADIR hari ini.",
            'employee' => $this->employeePayload($employee),
            'presence' => $this->presencePayload($presence),
            'time'     => now()->format('H:i:s'),
        ];
    }

    /**
     * Cari karyawan dari kode yang hasil skan.
     *
     * Format yang diterima:
     *  - "EMP-123"  → QRR di kartu karyawan (BarcodeGenerator::generateSimpleQRCode('EMP-{id}'))
     *  - "123"     → ID karyawan langsung
     *  - "nama"    → pencarian nama (kiosk, untuk testing/manual)
     */
    private function findEmployee(string $code): ?Employee
    {
        if (str_starts_with($code, 'EMP-')) {
            $id = str_replace('EMP-', '', $code);

            return Employee::where('is_active', true)->find($id);
        }

        return Employee::where('is_active', true)
            ->where(function ($q) use ($code) {
                $q->where('id', $code)->orWhere('nama', 'like', "%{$code}%");
            })
            ->first();
    }

    private function employeePayload(Employee $employee): array
    {
        return [
            'id'      => $employee->id,
            'nama'    => $employee->nama,
            'jabatan' => $employee->jabatan,
        ];
    }

    private function presencePayload(Presence $presence): array
    {
        return [
            'id'         => $presence->id,
            'employee_id'=> $presence->employee_id,
            'tanggal'    => $presence->tanggal?->format('Y-m-d'),
            'status'     => $presence->status,
            'device_id'  => $presence->device_id,
            'created_by' => $presence->created_by,
            'created_at' => $presence->created_at?->toDateTimeString(),
        ];
    }
}
