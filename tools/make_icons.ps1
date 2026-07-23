# Converts a single source logo image into lightweight Android launcher icons
# + a TV banner, then wires them into the manifest.
#
# USAGE (from the LiveTVApp folder):
#   powershell -ExecutionPolicy Bypass -File tools\make_icons.ps1 -Src "E:\anik_tv_logo.png"
#
# Output stays small: icons max 192x192, banner 320x180, PNG-compressed.

param(
    [Parameter(Mandatory=$true)][string]$Src
)

Add-Type -AssemblyName System.Drawing
$ErrorActionPreference = "Stop"

$res = Join-Path $PSScriptRoot "..\app\src\main\res"
$res = (Resolve-Path $res).Path

function Save-Png([System.Drawing.Bitmap]$bmp, [string]$path) {
    $dir = Split-Path $path
    New-Item -ItemType Directory -Force -Path $dir | Out-Null
    $bmp.Save($path, [System.Drawing.Imaging.ImageFormat]::Png)
}

# --- load source ---
$srcImg = [System.Drawing.Image]::FromFile((Resolve-Path $Src).Path)

# --- square launcher icons per density ---
$icons = @{ "mipmap-mdpi"=48; "mipmap-hdpi"=72; "mipmap-xhdpi"=96; "mipmap-xxhdpi"=144; "mipmap-xxxhdpi"=192 }
foreach ($k in $icons.Keys) {
    $size = $icons[$k]
    $bmp = New-Object System.Drawing.Bitmap($size, $size)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $g.DrawImage($srcImg, 0, 0, $size, $size)
    $g.Dispose()
    Save-Png $bmp (Join-Path $res "$k\ic_launcher.png")
    Save-Png $bmp (Join-Path $res "$k\ic_launcher_round.png")
    $bmp.Dispose()
}

# --- TV banner 320x180: dark bg + centered logo ---
$bw = 320; $bh = 180
$banner = New-Object System.Drawing.Bitmap($bw, $bh)
$g = [System.Drawing.Graphics]::FromImage($banner)
$g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
$g.Clear([System.Drawing.Color]::FromArgb(14,15,19))
$logoH = 160; $logoW = 160
$x = [int](($bw - $logoW)/2); $y = [int](($bh - $logoH)/2)
$g.DrawImage($srcImg, $x, $y, $logoW, $logoH)
$g.Dispose()
Save-Png $banner (Join-Path $res "drawable-nodpi\app_banner.png")
$banner.Dispose()
$srcImg.Dispose()

# --- remove old vector placeholders (avoid resource name clash) ---
Remove-Item -Force (Join-Path $res "drawable\ic_launcher.xml") -ErrorAction SilentlyContinue
Remove-Item -Force (Join-Path $res "drawable\app_banner.xml") -ErrorAction SilentlyContinue

# --- point the manifest at the new PNG icon ---
$mf = Join-Path $res "..\AndroidManifest.xml"
$mf = (Resolve-Path $mf).Path
$txt = Get-Content $mf -Raw
$txt = $txt -replace '@drawable/ic_launcher','@mipmap/ic_launcher'
Set-Content -Path $mf -Value $txt -Encoding utf8

Write-Host "Done. Icons + banner generated from $Src"
