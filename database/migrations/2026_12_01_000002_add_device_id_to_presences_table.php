<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    /**
     * Catat dari perangkat mana suatu presensi dibuat.
     * Null = dicatat manual/admin dari web.
     */
    public function up(): void
    {
        Schema::table('presences', function (Blueprint $table) {
            $table->foreignId('device_id')->nullable()->after('created_by')
                  ->constrained('devices')->nullOnDelete();
        });
    }

    public function down(): void
    {
        Schema::table('presences', function (Blueprint $table) {
            $table->dropConstrainedForeignId('device_id');
        });
    }
};
