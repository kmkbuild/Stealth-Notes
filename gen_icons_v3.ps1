Add-Type -AssemblyName System.Drawing

$srcPath = "C:\Users\DEKSTOP\.gemini\antigravity\brain\98af5143-998f-4704-8f9a-f3e27e319247\.user_uploaded\media_1787036803090.png"
$baseDir = "D:\Stealth notes\app\src\main\res"

# 1. Update the Splash Screen Logo (ic_app_logo.png) directly
# We just resize it to a reasonable high-res size like 512x512
$src = [System.Drawing.Image]::FromFile($srcPath)
$bmpSplash = New-Object System.Drawing.Bitmap(512, 512, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
$gSplash = [System.Drawing.Graphics]::FromImage($bmpSplash)
$gSplash.Clear([System.Drawing.Color]::Transparent)
$gSplash.CompositingQuality = [System.Drawing.Drawing2D.CompositingQuality]::HighQuality
$gSplash.InterpolationMode  = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
$gSplash.SmoothingMode      = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
$gSplash.DrawImage($src, 0, 0, 512, 512)
$gSplash.Dispose()
if (!(Test-Path "$baseDir\drawable-nodpi")) { New-Item -ItemType Directory -Path "$baseDir\drawable-nodpi" | Out-Null }
$bmpSplash.Save("$baseDir\drawable-nodpi\ic_app_logo.png", [System.Drawing.Imaging.ImageFormat]::Png)
$bmpSplash.Dispose()
Write-Host "Updated: drawable-nodpi\ic_app_logo.png (512x512)"

# 2. Resize PNG preserving transparency (for adaptive icon foreground)
function ResizePngTransparent($inputPath, $outputPath, $size) {
    $srcImg = [System.Drawing.Image]::FromFile($inputPath)
    $bmp = New-Object System.Drawing.Bitmap($size, $size, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.Clear([System.Drawing.Color]::Transparent)
    $g.CompositingQuality = [System.Drawing.Drawing2D.CompositingQuality]::HighQuality
    $g.InterpolationMode  = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $g.SmoothingMode      = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
    $g.DrawImage($srcImg, 0, 0, $size, $size)
    $g.Dispose(); $srcImg.Dispose()
    $dir = [System.IO.Path]::GetDirectoryName($outputPath)
    if (!(Test-Path $dir)) { New-Item -ItemType Directory -Path $dir | Out-Null }
    $bmp.Save($outputPath, [System.Drawing.Imaging.ImageFormat]::Png)
    $bmp.Dispose()
    Write-Host "Transparent PNG: $outputPath ($size x $size)"
}

# 3. Resize PNG with solid yellow background (for legacy mipmap slots)
function ResizePngSolidBg($inputPath, $outputPath, $size) {
    $srcImg = [System.Drawing.Image]::FromFile($inputPath)
    $bmp = New-Object System.Drawing.Bitmap($size, $size, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    # Fill with #FFD45A
    $yellow = [System.Drawing.Color]::FromArgb(255, 255, 212, 90)
    $g.Clear($yellow)
    $g.CompositingQuality = [System.Drawing.Drawing2D.CompositingQuality]::HighQuality
    $g.InterpolationMode  = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $g.SmoothingMode      = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
    $g.DrawImage($srcImg, 0, 0, $size, $size)
    $g.Dispose(); $srcImg.Dispose()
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
ResizePngTransparent $srcPath "$baseDir\mipmap-xxxhdpi\ic_launcher_foreground.png" 432

$src.Dispose()
Write-Host "`nAll icons generated successfully with the new asset."
