<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    /**
     * Perangkat scanner absensi (aplikasi Android native / kiosk).
     *
     * Token TIDAK disimpan plaintext: yang disimpan hash sha256-nya, sama seperti
     * cara Laravel menyimpan remember_token. Token plaintext hanya ditampilkan
     * sekali saat generate (lihat DeviceController::pairingPayload()).
     */
    public function up(): void
    {
        Schema::create('devices', function (Blueprint $table) {
            $table->id();
            $table->string('name');                          // "Scanner Lobi", "HP Satpam"
            $table->char('token_hash', 64)->unique();        // sha256 dari token plaintext
            $table->string('token_preview', 8)->nullable();  // 6 karakter awal, biar admin bisa bedakan perangkat
            $table->boolean('is_active')->default(true);
            $table->timestamp('last_seen_at')->nullable();
            $table->string('last_ip', 45)->nullable();
            $table->foreignId('created_by')->nullable()->constrained('users')->nullOnDelete();
            $table->timestamps();

            $table->index('is_active');
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('devices');
    }
};
