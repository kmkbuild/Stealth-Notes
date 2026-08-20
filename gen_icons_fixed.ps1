Add-Type -AssemblyName System.Drawing

$srcPath = "C:\Users\DEKSTOP\.gemini\antigravity\brain\98af5143-998f-4704-8f9a-f3e27e319247\.user_uploaded\media_1786967823877.png"
$baseDir = "D:\Stealth notes\app\src\main\res"

# Resize PNG preserving transparency (for adaptive icon foreground)
function ResizePngTransparent($inputPath, $outputPath, $size) {
    $src = [System.Drawing.Image]::FromFile($inputPath)
    $bmp = New-Object System.Drawing.Bitmap($size, $size, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.Clear([System.Drawing.Color]::Transparent)
    $g.CompositingQuality = [System.Drawing.Drawing2D.CompositingQuality]::HighQuality
    $g.InterpolationMode  = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $g.SmoothingMode      = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
    $g.DrawImage($src, 0, 0, $size, $size)
    $g.Dispose(); $src.Dispose()
    $dir = [System.IO.Path]::GetDirectoryName($outputPath)
    if (!(Test-Path $dir)) { New-Item -ItemType Directory -Path $dir | Out-Null }
    $bmp.Save($outputPath, [System.Drawing.Imaging.ImageFormat]::Png)
    $bmp.Dispose()
    Write-Host "Transparent PNG: $outputPath ($size x $size)"
}

# Resize PNG with solid yellow background (for legacy mipmap slots — old launchers don't support transparency)
function ResizePngSolidBg($inputPath, $outputPath, $size) {
    $src = [System.Drawing.Image]::FromFile($inputPath)
    $bmp = New-Object System.Drawing.Bitmap($size, $size, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    # Fill with #FFD45A — the icon's own yellow background, so legacy icons look correct
    $yellow = [System.Drawing.Color]::FromArgb(255, 255, 212, 90)
    $g.Clear($yellow)
    $g.CompositingQuality = [System.Drawing.Drawing2D.CompositingQuality]::HighQuality
    $g.InterpolationMode  = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $g.SmoothingMode      = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
    $g.DrawImage($src, 0, 0, $size, $size)
    $g.Dispose(); $src.Dispose()
    $dir = [System.IO.Path]::GetDirectoryName($outputPath)
    if (!(Test-Path $dir)) { New-Item -ItemType Directory -Path $dir | Out-Null }
    $bmp.Save($outputPath, [System.Drawing.Imaging.ImageFormat]::Png)
    $bmp.Dispose()
    Write-Host "Solid-BG PNG: $outputPath ($size x $size)"
}

# ── Legacy mipmap PNGs (solid yellow bg, for pre-API-26 launchers) ──────────
$sizes = @(
    @{dir="mipmap-ldpi";    px=36},
    @{dir="mipmap-mdpi";    px=48},
    @{dir="mipmap-hdpi";    px=72},
    @{dir="mipmap-xhdpi";   px=96},
    @{dir="mipmap-xxhdpi";  px=144},
    @{dir="mipmap-xxxhdpi"; px=192}
)
foreach ($s in $sizes) {
    ResizePngSolidBg $srcPath "$baseDir\$($s.dir)\ic_launcher.png"       $s.px
    ResizePngSolidBg $srcPath "$baseDir\$($s.dir)\ic_launcher_round.png" $s.px
}

# ── Adaptive icon FOREGROUND — transparent bg, 432px (108dp @ xxxhdpi) ──────
# 432px = 108dp * 4x density — full-bleed foreground; safe zone is center 648/4 = ~66%
ResizePngTransparent $srcPath "$baseDir\mipmap-xxxhdpi\ic_launcher_foreground.png" 432

Write-Host "`nAll icons generated successfully."
