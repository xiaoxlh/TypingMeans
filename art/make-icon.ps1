# Rasterises art/icon.svg into res/drawable-nodpi/ic_launcher.png
# Requires Microsoft Edge (headless) on Windows; no other tooling needed.
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing

$art  = $PSScriptRoot
$proj = Split-Path $art -Parent
$tmp  = Join-Path $env:TEMP 'typingmeans-icon'

New-Item -ItemType Directory -Force -Path $tmp | Out-Null

# --- 1. render the SVG at 1024px on a transparent canvas -------------------
$svg = [System.IO.File]::ReadAllText("$art\icon.svg", [System.Text.Encoding]::UTF8)
$svg = $svg -replace 'width="125\.82470703125"', 'width="1024"'
$svg = $svg -replace 'height="126\.01544189453125"', 'height="1024"'
[System.IO.File]::WriteAllText("$tmp\icon.svg", $svg, (New-Object System.Text.UTF8Encoding($false)))

$edge = 'C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe'
if (-not (Test-Path $edge)) { throw "Edge not found: $edge" }

$uri = ([System.Uri]"$tmp\icon.svg").AbsoluteUri
& $edge --headless=new --disable-gpu --hide-scrollbars --no-first-run `
    --default-background-color=00000000 --window-size=1024,1024 `
    --user-data-dir="$tmp\profile" --screenshot="$tmp\icon.png" $uri 2>$null | Out-Null
if (-not (Test-Path "$tmp\icon.png")) { throw 'render failed' }

# --- 2. alpha bounding box -------------------------------------------------
$bmp = [System.Drawing.Bitmap]::FromFile("$tmp\icon.png")
$w = $bmp.Width; $h = $bmp.Height
$rect = New-Object System.Drawing.Rectangle(0, 0, $w, $h)
$data = $bmp.LockBits($rect, [System.Drawing.Imaging.ImageLockMode]::ReadOnly,
                      [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
$bytes = New-Object byte[] ($data.Stride * $h)
[System.Runtime.InteropServices.Marshal]::Copy($data.Scan0, $bytes, 0, $bytes.Length)
$bmp.UnlockBits($data)

$minX = $w; $maxX = -1; $minY = $h; $maxY = -1
for ($y = 0; $y -lt $h; $y++) {
    $row = $y * $data.Stride
    for ($x = 0; $x -lt $w; $x++) {
        if ($bytes[$row + $x * 4 + 3] -gt 8) {
            if ($x -lt $minX) { $minX = $x }
            if ($x -gt $maxX) { $maxX = $x }
            if ($y -lt $minY) { $minY = $y }
            if ($y -gt $maxY) { $maxY = $y }
        }
    }
}

$cw = $maxX - $minX + 1
$ch = $maxY - $minY + 1
$side = [Math]::Max($cw, $ch)
$pad = [int]($side * 0.02)
Write-Output "content ${cw}x${ch} -> 512px with ${pad}px padding"

# --- 3. square canvas ------------------------------------------------------
$out = New-Object System.Drawing.Bitmap(512, 512, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
$g = [System.Drawing.Graphics]::FromImage($out)
$g.Clear([System.Drawing.Color]::Transparent)
$g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
$g.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
$g.CompositingQuality = [System.Drawing.Drawing2D.CompositingQuality]::HighQuality

$drawSide = 512 - 2 * $pad
$scale = $drawSide / [double]$side
$dstW = [single]($cw * $scale)
$dstH = [single]($ch * $scale)
$dst = [System.Drawing.RectangleF]::new(
    [single]($pad + ($drawSide - $dstW) / 2),
    [single]($pad + ($drawSide - $dstH) / 2),
    $dstW, $dstH)

$srcRect = New-Object System.Drawing.Rectangle($minX, $minY, $cw, $ch)
$g.DrawImage($bmp, $dst, $srcRect, [System.Drawing.GraphicsUnit]::Pixel)
$g.Dispose()
$bmp.Dispose()

$target = Join-Path $proj 'res\drawable-nodpi\ic_launcher.png'
$out.Save($target, [System.Drawing.Imaging.ImageFormat]::Png)
$out.Dispose()
Write-Output "saved: $target"
