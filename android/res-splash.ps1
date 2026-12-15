# Render splash Datanet untuk semua density & orientation Android.
# Pakai System.Drawing (PowerShell) supaya tidak butuh service/node tambahan.
Add-Type -AssemblyName System.Drawing

$root  = Split-Path -Parent $PSScriptRoot
$src   = [System.Drawing.Image]::FromFile((Join-Path $root "public\icon-512.png"))
$res   = Join-Path $root "android\app\src\main\res"
$bg    = [System.Drawing.Color]::FromArgb(255, 239, 246, 255)   # #EFF6FF

# density -> (scale factor vs mdpi)
$densities = @{
  "mdpi"   = 1
  "hdpi"   = 1.5
  "xhdpi"  = 2
  "xxhdpi" = 3
  "xxxhdpi"= 4
}

# basis dimensi portrait mdpi 360x640dp
$portBaseW = 360; $portBaseH = 640

foreach ($d in $densities.Keys) {
  $f = $densities[$d]
  $pw = [int]($portBaseW * $f); $ph = [int]($portBaseH * $f)
  $lw = [int]($portBaseH * $f); $lh = [int]($portBaseW * $f)

  foreach ($orient in @(@{dir="drawable-port-$d"; w=$pw; h=$ph }, @{dir="drawable-land-$d"; w=$lw; h=$lh })) {
    $bmp = New-Object System.Drawing.Bitmap($orient.w, $orient.h)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.InterpolationMode = 'HighQualityBicubic'
    $g.SmoothingMode    = 'HighQuality'
    $g.Clear($bg)

    $logoSide = [int]([Math]::Min($orient.w, $orient.h) * 0.42)
    $x = [int](($orient.w - $logoSide) / 2)
    $y = [int](($orient.h - $logoSide) / 2)
    $g.DrawImage($src, $x, $y, $logoSide, $logoSide)
    $g.Dispose()

    $dir = Join-Path $res $orient.dir
    if (-not (Test-Path $dir)) { New-Item -ItemType Directory -Force -Path $dir | Out-Null }
    $bmp.Save((Join-Path $dir "splash.png"), [System.Drawing.Imaging.ImageFormat]::Png)
    $bmp.Dispose()
    Write-Host "  splash: $($orient.dir)  $($orient.w)x$($orient.h)"
  }
}

$src.Dispose()
Write-Host "Splash Datanet selesai dirender."
