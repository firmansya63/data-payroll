<!DOCTYPE html>
<html lang="id">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Cetak {{ $notas->count() }} Nota per Halaman</title>
<script src="https://cdn.tailwindcss.com"></script>
<link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600;700&display=swap" rel="stylesheet">
<style>
  *{font-family:Inter,sans-serif}
  @page{size:A4 portrait; margin:8mm}
  @media print{
    .no-print{display:none!important}
    .nota-sheet{box-shadow:none!important;border:none!important}
    .nota-card{page-break-inside:avoid}
  }
  *{-webkit-print-color-adjust:exact;print-color-adjust:exact}
</style>
</head>
<body class="bg-slate-100 p-2 md:p-3">
<div class="no-print mx-auto mb-3 flex max-w-[720px] flex-wrap items-center gap-2 rounded-2xl bg-white/80 p-2 ring-1 ring-white/70 shadow-[0_10px_30px_-18px_rgba(37,99,235,.45)] backdrop-blur-xl">
  <button onclick="window.print()" class="inline-flex min-w-[140px] flex-1 items-center justify-center rounded-xl bg-blue-600 px-4 py-2.5 text-sm font-semibold text-white shadow-lg shadow-blue-600/25 transition hover:brightness-110">Cetak ({{ $notas->count() }} nota)</button>
  <a href="{{ route('manual-notas.index') }}" class="rounded-xl bg-white px-4 py-2.5 text-sm font-semibold text-slate-600 ring-1 ring-slate-200 transition hover:bg-slate-50">Kembali</a>
</div>

{{-- Satu halaman A4, berisi hingga 3 nota bertumpuk --}}
<div class="nota-sheet max-w-[720px] mx-auto bg-white p-3 shadow border print:p-0">
  @foreach($notas as $idx => $nota)
  <div class="nota-card {{ $idx > 0 ? 'mt-3 pt-3 border-t-2 border-dashed border-slate-300' : '' }}">
    {{-- Header --}}
    <div class="flex items-center gap-2 border-b border-slate-800 pb-2">
      <img src="{{ ($company ?? null) ? $company->logoUrl() : asset('logo.png') }}" alt="{{ ($company->name ?? 'Datanet') }}" class="h-9 w-9 object-contain shrink-0">
      <div class="leading-tight min-w-0">
        <div class="font-bold text-sm tracking-tight text-[#1b2d4a]">{{ strtoupper($company->name ?? 'DATANET') }}</div>
        @if(!empty($company->address))<div class="text-[9px] text-slate-500">{{ $company->address }}</div>@endif
        @if(!empty($company->phone))<div class="text-[9px] text-slate-500">{{ $company->phone }}</div>@endif
      </div>
      <div class="ml-auto text-right shrink-0">
        <div class="text-[9px] font-bold tracking-widest text-slate-600">NOTA</div>
        <div class="font-mono text-[10px] font-bold">{{ $nota->no_nota }}</div>
      </div>
    </div>

    {{-- Info & pelanggan --}}
    <div class="flex justify-between text-[10px] gap-2 mt-2">
      <div class="space-y-0.5">
        <div><span class="text-slate-400">Tanggal:</span> <b>{{ $nota->tanggal->translatedFormat('d M Y') }}</b></div>
        @if($nota->jatuh_tempo)<div><span class="text-slate-400">Tempo:</span> <b class="{{ $nota->is_overdue ? 'text-red-600' : '' }}">{{ $nota->jatuh_tempo->translatedFormat('d M Y') }}</b></div>@endif
        @if($nota->metode_bayar)<div><span class="text-slate-400">Bayar:</span> <b class="capitalize">{{ $nota->metode_bayar }}</b></div>@endif
      </div>
      <div class="text-right">
        <div class="text-[9px] text-slate-400 uppercase font-semibold">Pelanggan</div>
        <div class="font-bold text-[11px] text-[#1b2d4a]">{{ $nota->pelanggan_nama }}</div>
        @if($nota->pelanggan_hp)<div class="text-[9px] text-slate-500">HP: {{ $nota->pelanggan_hp }}</div>@endif
        @if($nota->pelanggan_alamat)<div class="text-[9px] text-slate-500 leading-tight">{{ $nota->pelanggan_alamat }}</div>@endif
      </div>
    </div>

    {{-- Tabel item ringkas --}}
    <table class="w-full mt-2 text-[10px] leading-tight border-collapse">
      <thead>
        <tr class="border-y border-slate-300 text-slate-500">
          <th class="py-1 pr-1 text-left font-semibold">Uraian</th>
          <th class="py-1 px-1 text-center font-semibold w-8">Qty</th>
          <th class="py-1 px-1 text-right font-semibold w-20">Harga</th>
          <th class="py-1 pl-1 text-right font-semibold w-20">Subtotal</th>
        </tr>
      </thead>
      <tbody>
        @foreach($nota->items as $it)
        <tr class="border-b border-slate-100">
          <td class="py-0.5 pr-1">{{ $it->nama }}<span class="text-slate-400"> {{ $it->satuan }}</span>@if($it->diskon_item>0) <span class="text-red-500">(-{{ number_format($it->diskon_item,0,',','.') }})</span>@endif</td>
          <td class="py-0.5 px-1 text-center tabular-nums">{{ rtrim(rtrim(number_format($it->qty,2,',','.'),'0'),',') }}</td>
          <td class="py-0.5 px-1 text-right tabular-nums whitespace-nowrap">{{ number_format($it->harga_satuan,0,',','.') }}</td>
          <td class="py-0.5 pl-1 text-right tabular-nums whitespace-nowrap">{{ number_format($it->subtotal,0,',','.') }}</td>
        </tr>
        @endforeach
      </tbody>
    </table>

    {{-- Ringkasan total & status --}}
    <div class="flex items-start justify-between mt-2 gap-2">
      <div class="text-[9px] space-y-0.5">
        @if($nota->diskon_tipe && $nota->diskon_nilai>0)
        <div class="flex justify-between gap-3"><span class="text-slate-400">Diskon</span><span class="text-red-600">-{{ number_format($nota->diskon_tipe=='persen' ? $nota->subtotal*$nota->diskon_nilai/100 : $nota->diskon_nilai,0,',','.') }}</span></div>
        @endif
        @if($nota->biaya_lain>0)
        <div class="flex justify-between gap-3"><span class="text-slate-400">{{ $nota->biaya_lain_label ?: 'Biaya Lain' }}</span><span>+{{ number_format($nota->biaya_lain,0,',','.') }}</span></div>
        @endif
        @if($nota->status=='dp')
        <div class="flex justify-between gap-3"><span class="text-slate-400">DP</span><span class="text-amber-600">-{{ number_format($nota->dp_nominal,0,',','.') }}</span></div>
        @endif
      </div>
      <div class="text-right">
        @if($nota->status=='lunas')
          <div class="inline-block bg-emerald-600 text-white font-bold text-[9px] px-2 py-0.5 rounded tracking-widest">LUNAS</div>
        @elseif($nota->status=='dp')
          <div class="inline-block bg-amber-500 text-white font-bold text-[9px] px-2 py-0.5 rounded tracking-widest">DP</div>
        @else
          <div class="inline-block bg-red-600 text-white font-bold text-[9px] px-2 py-0.5 rounded tracking-widest">BELUM LUNAS</div>
        @endif
        <div class="mt-1 text-[10px] text-slate-400">Total</div>
        <div class="font-bold text-base text-[#1b2d4a] tabular-nums">Rp {{ number_format($nota->total,0,',','.') }}</div>
        @if($nota->sisa_tagihan>0)<div class="text-[9px] text-red-600 font-semibold">Sisa: Rp {{ number_format($nota->sisa_tagihan,0,',','.') }}</div>@endif
      </div>
    </div>

    {{-- Tanda tangan --}}
    <div class="flex justify-between mt-3 text-[9px] text-slate-500">
      <div class="text-center w-32"><div class="mb-6">Penerima</div><div class="border-t pt-0.5 px-2">{{ $nota->pelanggan_nama }}</div></div>
      <div class="text-center w-32"><div class="mb-6">{{ ($company->pimpinan_jabatan ?? 'Admin') }}</div><div class="border-t pt-0.5 px-2">{{ ($company->pimpinan_nama ?? $company->name ?? 'Datanet') }}</div></div>
    </div>
  </div>
  @endforeach
</div>
<script>window.onload=()=>setTimeout(()=>window.print(),400)</script>
</body>
</html>
