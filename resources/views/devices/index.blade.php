@extends('layouts.app')
@section('title', 'Perangkat Absensi')
@section('content')
<div class="relative">
  <div class="pointer-events-none absolute inset-0 z-0 overflow-hidden" aria-hidden="true">
    <div class="absolute -left-16 -top-20 h-72 w-72 rounded-full bg-emerald-300/40 blur-3xl"></div>
    <div class="absolute -right-10 top-10 h-80 w-80 rounded-full bg-blue-300/30 blur-3xl"></div>
  </div>

  <div class="relative z-10">
    <section class="flex flex-wrap items-center justify-between gap-4 rounded-3xl bg-blue-600 p-5 text-white shadow-[0_18px_45px_-18px_rgba(37,99,235,.65)] md:p-6">
      <div>
        <p class="text-[11px] font-semibold uppercase tracking-[0.2em] text-white/70">Pengaturan Akses</p>
        <h1 class="mt-1 text-2xl font-extrabold tracking-tight md:text-3xl">Perangkat Absensi</h1>
        <p class="mt-1 text-xs text-white/75 md:text-sm">Perangkat Android yang boleh mengirim scan absensi ke server.</p>
      </div>
      <button type="button" onclick="document.getElementById('formTambah').classList.toggle('hidden')" class="inline-flex items-center gap-2 rounded-xl bg-white/15 px-4 py-2.5 text-sm font-semibold ring-1 ring-white/25 transition hover:bg-white/25">
        <i class="fa-solid fa-plus"></i> Tambah Perangkat
      </button>
    </section>

    @if(session('ok'))
      <div class="mt-4 rounded-2xl border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm font-semibold text-emerald-700">{{ session('ok') }}</div>
    @endif
    @if($errors->any())
      <div class="mt-4 rounded-2xl border border-rose-200 bg-rose-50 px-4 py-3 text-sm font-semibold text-rose-700">{{ $errors->first() }}</div>
    @endif

    <div id="formTambah" class="mt-4 hidden rounded-3xl bg-white/90 p-5 ring-1 ring-slate-200 shadow-[0_10px_30px_-18px_rgba(37,99,235,.45)]">
      <form method="POST" action="{{ route('devices.store') }}" class="flex flex-wrap items-end gap-3">
        @csrf
        <div class="min-w-[220px] flex-1">
          <label class="mb-1 block text-xs font-bold uppercase tracking-wide text-slate-500">Nama Perangkat</label>
          <input type="text" name="name" value="{{ old('name') }}" required maxlength="100"
                 placeholder="mis. Scanner Lobi / HP Satpam"
                 class="w-full rounded-xl border border-slate-200 bg-white px-3 py-2.5 text-sm text-slate-800 outline-none focus:border-blue-400 focus:ring-2 focus:ring-blue-100">
        </div>
        <button class="inline-flex items-center gap-2 rounded-xl bg-blue-600 px-4 py-2.5 text-sm font-bold text-white transition hover:bg-blue-700">
          <i class="fa-solid fa-qrcode"></i> Buat &amp; Tampilkan QR Pairing
        </button>
      </form>
      <p class="mt-2 text-xs text-slate-500">Setelah dibuat, akan muncul QR pairing. Scan QR itu sekali dari aplikasi Android untuk mendaftarkan perangkat.</p>
    </div>

    <div class="mt-4 overflow-hidden rounded-3xl bg-white/90 ring-1 ring-slate-200 shadow-[0_10px_30px_-18px_rgba(37,99,235,.45)]">
      <div class="overflow-x-auto">
        <table class="w-full min-w-[760px] text-left">
          <thead class="bg-slate-50 text-[11px] font-bold uppercase tracking-wide text-slate-500">
            <tr>
              <th class="px-5 py-3">Perangkat</th>
              <th class="px-4 py-3">Status</th>
              <th class="px-4 py-3">Token</th>
              <th class="px-4 py-3">Terakhir Aktif</th>
              <th class="px-5 py-3 text-right">Aksi</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-slate-100 text-sm">
            @forelse($devices as $device)
              <tr class="hover:bg-blue-50/40">
                <td class="px-5 py-4">
                  <p class="font-bold text-slate-800">{{ $device->name }}</p>
                  <p class="mt-0.5 text-xs text-slate-500">ID #{{ $device->id }} · dibuat {{ $device->created_at?->translatedFormat('d M Y') }}@if($device->creator) oleh {{ $device->creator->name }}@endif</p>
                </td>
                <td class="px-4 py-4">
                  @if($device->is_active)
                    <span class="rounded-full bg-emerald-100 px-2.5 py-1 text-[11px] font-bold text-emerald-700">Aktif</span>
                  @else
                    <span class="rounded-full bg-rose-100 px-2.5 py-1 text-[11px] font-bold text-rose-700">Nonaktif</span>
                  @endif
                </td>
                <td class="px-4 py-4 font-mono text-xs text-slate-500">
                  {{ $device->token_preview ? $device->token_preview.'••••••' : '—' }}
                </td>
                <td class="px-4 py-4 text-xs text-slate-500">
                  @if($device->last_seen_at)
                    {{ $device->last_seen_at->diffForHumans() }}
                    @if($device->last_ip)<span class="block text-slate-400">{{ $device->last_ip }}</span>@endif
                  @else
                    <span class="text-slate-400">Belum pernah</span>
                  @endif
                </td>
                <td class="px-5 py-4">
                  <div class="flex flex-wrap justify-end gap-2">
                    <a href="{{ route('devices.show', $device) }}" class="inline-flex items-center gap-1.5 rounded-xl bg-blue-50 px-3 py-2 text-xs font-bold text-blue-700 ring-1 ring-blue-100 transition hover:bg-blue-100"><i class="fa-solid fa-qrcode"></i> QR</a>
                    <form action="{{ route('devices.toggle', $device) }}" method="POST">@csrf
                      <button class="inline-flex items-center gap-1.5 rounded-xl {{ $device->is_active ? 'bg-amber-50 text-amber-700 ring-amber-100 hover:bg-amber-100' : 'bg-emerald-50 text-emerald-700 ring-emerald-100 hover:bg-emerald-100' }} px-3 py-2 text-xs font-bold ring-1 transition">
                        <i class="fa-solid {{ $device->is_active ? 'fa-ban' : 'fa-check' }}"></i> {{ $device->is_active ? 'Nonaktifkan' : 'Aktifkan' }}
                      </button>
                    </form>
                    <form action="{{ route('devices.destroy', $device) }}" method="POST" onsubmit="return confirm('Hapus perangkat {{ addslashes($device->name) }}? Aplikasi di perangkat itu tidak akan bisa scan lagi.')">@csrf @method('DELETE')
                      <button class="inline-flex items-center gap-1.5 rounded-xl bg-rose-50 px-3 py-2 text-xs font-bold text-rose-700 ring-1 ring-rose-100 transition hover:bg-rose-100"><i class="fa-solid fa-trash"></i> Hapus</button>
                    </form>
                  </div>
                </td>
              </tr>
            @empty
              <tr><td colspan="5" class="px-5 py-10 text-center text-sm text-slate-500">Belum ada perangkat. Klik "Tambah Perangkat" untuk memulai.</td></tr>
            @endforelse
          </tbody>
        </table>
      </div>
    </div>

    <div class="mt-4 rounded-3xl bg-white/70 p-5 ring-1 ring-slate-200 text-xs leading-relaxed text-slate-500">
      <p class="mb-1 font-bold text-slate-700">Cara pairing aplikasi Android</p>
      <ol class="list-decimal space-y-0.5 pl-4">
        <li>Klik <b>Tambah Perangkat</b>, isi nama, lalu buka QR pairing yang muncul.</li>
        <li>Di aplikasi Android, buka layar pairing dan scan QR tersebut.</li>
        <li>Token tersimpan di perangkat dan dikirim sebagai header <code class="rounded bg-slate-100 px-1">X-Device-Token</code> di setiap scan.</li>
      </ol>
    </div>
  </div>
</div>
@endsection
