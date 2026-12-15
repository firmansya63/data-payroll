<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;

/**
 * Perangkat scanner absensi (aplikasi Android native).
 *
 * Token plaintext hanya ada di memori saat generate; DB menyimpan sha256-nya.
 * Untuk mencocokkan token dari request: Device::findByPlainToken($token).
 */
class Device extends Model
{
    use HasFactory;

    protected $fillable = ['name', 'token_hash', 'token_preview', 'is_active', 'last_seen_at', 'last_ip', 'created_by'];

    protected $hidden = ['token_hash'];

    protected $casts = [
        'is_active'    => 'boolean',
        'last_seen_at' => 'datetime',
    ];

    public function presences()
    {
        return $this->hasMany(Presence::class);
    }

    public function creator()
    {
        return $this->belongsTo(User::class, 'created_by');
    }

    public function scopeActive($query)
    {
        return $query->where('is_active', true);
    }

    public static function hashToken(string $plain): string
    {
        return hash('sha256', $plain);
    }

    /**
     * Cari perangkat aktif dari token plaintext. Null kalau tidak ketemu/nonaktif.
     */
    public static function findByPlainToken(string $plain): ?self
    {
        if (strlen($plain) < 20) {
            return null;
        }

        return static::query()
            ->where('token_hash', static::hashToken($plain))
            ->where('is_active', true)
            ->first();
    }

    /**
     * Generate token baru (plaintext) untuk perangkat ini, simpan hash-nya.
     * Mengembalikan plaintext — ini satu-satunya saat token bisa dibaca.
     */
    public function issueToken(): string
    {
        $plain = bin2hex(random_bytes(32)); // 64 karakter hex

        $this->forceFill([
            'token_hash'    => static::hashToken($plain),
            'token_preview' => substr($plain, 0, 6),
        ])->save();

        return $plain;
    }

    /**
     * Payload QR untuk pairing di aplikasi Android:
     *   payroll://pair?id={id}&token={plaintext}
     */
    public function pairingPayload(string $plainToken): string
    {
        return 'payroll://pair?'.http_build_query([
            'id'    => $this->id,
            'token' => $plainToken,
        ]);
    }

    public function scopeLastSeenLabel($query)
    {
        return $query;
    }
}
