@extends('layouts.app')
@section('title', 'Perangkat - '.$device->name)
@section('content')
<div class="relative min-h-[70vh] flex flex-col items-center justify-center py-6">
    <div class="pointer-events-none absolute inset-0 z-0 overflow-hidden" aria-hidden="true">
        <div class="absolute -left-16 -top-20 h-72 w-72 rounded-full bg-blue-300/40 blur-3xl"></div>
        <div class="absolute -right-10 top-10 h-80 w-80 rounded-full bg-emerald-300/30 blur-3xl"></div>
    </div>

    <div class="relative z-10 w-full max-w-lg">
        <div class="mb-4 flex items-center justify-between gap-3">
            <div>
                <p class="text-[11px] font-bold uppercase tracking-[0.18em] text-slate-400">Perangkat Absensi</p>
                <h1 class="text-2xl font-extrabold tracking-tight text-slate-900">{{ $device->name }}</h1>
            </div>
            <span class="rounded-full {{ $device->is_active ? 'bg-emerald-100 text-emerald-700' : 'bg-rose-100 text-rose-700' }} px-3 py-1 text-[11px] font-bold">
                {{ $device->is_active ? 'Aktif' : 'Nonaktif' }}
            </span>
        </div>

        @if(session('ok'))
            <div class="mb-4 rounded-2xl border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm font-semibold text-emerald-700">{{ session('ok') }}</div>
        @endif

        @if($pairing)
            <div class="rounded-3xl bg-white p-6 shadow-2xl ring-1 ring-slate-200 text-center">
                <p class="text-xs font-bold uppercase tracking-wider text-blue-600">QR Pairing Perangkat</p>
                <p class="mt-1 text-xs text-slate-500">Scan QR ini <b>satu kali</b> dari aplikasi Android. QR ini tidak ditampilkan lagi setelah halaman ditutup.</p>

                <div class="my-5 flex justify-center rounded-2xl bg-slate-50 p-4 ring-1 ring-slate-100">
                    <img src="{{ $qrImage }}" alt="QR Pairing {{ $device->name }}" class="w-52 h-52 rounded-xl">
                </div>

                <details class="text-left">
                    <summary class="cursor-pointer text-xs font-semibold text-slate-500 hover:text-slate-700">Input manual (kalau kamera bermasalah)</summary>
                    <div class="mt-2 rounded-xl bg-slate-50 p-3 ring-1 ring-slate-100">
                        <p class="text-[11px] font-bold uppercase tracking-wide text-slate-400">Token</p>
                        <code class="mt-1 block break-all text-[11px] leading-relaxed text-slate-700">{{ $pairing['token'] }}</code>
                        <p class="mt-2 text-[11px] font-bold uppercase tracking-wide text-slate-400">Payload QR</p>
                        <code class="mt-1 block break-all text-[11px] leading-relaxed text-slate-700">{{ $pairing['payload'] }}</code>
                    </div>
                </details>
            </div>
        @else
            <div class="rounded-3xl bg-white p-6 shadow-2xl ring-1 ring-slate-200">
                <p class="text-sm text-slate-600">
                    Token perangkat ini sudah disimpan di sistem dan <b>tidak dapat ditampilkan lagi</b> demi keamanan.
                </p>
                <p class="mt-2 text-xs text-slate-500">
                    Kalau HP perangkat hilang atau mau daftar ulang, klik <b>Ganti Token</b> di bawah —
                    perangkat lama otomatis tidak bisa scan lagi, lalu QR baru akan muncul.
                </p>
                <div class="mt-4 grid gap-2 text-xs">
                    <div class="flex items-center justify-between rounded-xl bg-slate-50 px-3 py-2 ring-1 ring-slate-100">
                        <span class="font-semibold text-slate-500">ID Perangkat</span>
                        <span class="font-mono text-slate-700">#{{ $device->id }}</span>
                    </div>
                    <div class="flex items-center justify-between rounded-xl bg-slate-50 px-3 py-2 ring-1 ring-slate-100">
                        <span class="font-semibold text-slate-500">Preview Token</span>
                        <span class="font-mono text-slate-700">{{ $device->token_preview ? $device->token_preview.'••••••' : '—' }}</span>
                    </div>
                    <div class="flex items-center justify-between rounded-xl bg-slate-50 px-3 py-2 ring-1 ring-slate-100">
                        <span class="font-semibold text-slate-500">Terakhir Aktif</span>
                        <span class="text-slate-700">{{ $device->last_seen_at?->diffForHumans() ?? 'Belum pernah' }}</span>
                    </div>
                </div>
            </div>
        @endif

        <div class="mt-6 grid gap-3 sm:grid-cols-2">
            <a href="{{ route('devices.index') }}" class="flex items-center justify-center gap-2 rounded-xl bg-slate-100 px-4 py-3 text-sm font-semibold text-slate-600 transition hover:bg-slate-200">
                <i class="fa-solid fa-arrow-left"></i> Kembali
            </a>
            <form action="{{ route('devices.regenerate', $device) }}" method="POST"
                  onsubmit="return confirm('Ganti token perangkat {{ addslashes($device->name) }}? Perangkat lama harus pairing ulang.')">
                @csrf
                <button class="flex w-full items-center justify-center gap-2 rounded-xl bg-blue-600 px-4 py-3 text-sm font-bold text-white shadow-lg shadow-blue-600/20 transition hover:bg-blue-700">
                    <i class="fa-solid fa-rotate"></i> Ganti Token
                </button>
            </form>
        </div>
    </div>
</div>
@endsection
