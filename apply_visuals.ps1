Add-Type -AssemblyName System.Drawing

$logoPath = "D:\Stealth notes\app\src\main\res\drawable-nodpi\ic_app_logo.png"
if (!(Test-Path $logoPath)) {
    Write-Host "Error: $logoPath not found!"
    exit
}

$baseDir = "D:\Stealth notes\app\src\main\res"

function ResizeAndPadPng($inputPath, $outputPath, $canvasSize, $logoSize, $bgColor) {
    $src = [System.Drawing.Image]::FromFile($inputPath)
    $bmp = New-Object System.Drawing.Bitmap($canvasSize, $canvasSize, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    
    if ($bgColor -ne $null) {
        $g.Clear($bgColor)
    } else {
        $g.Clear([System.Drawing.Color]::Transparent)
    }
    
    $g.CompositingQuality = [System.Drawing.Drawing2D.CompositingQuality]::HighQuality
    $g.InterpolationMode  = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $g.SmoothingMode      = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
    
    $offset = ($canvasSize - $logoSize) / 2
    $g.DrawImage($src, $offset, $offset, $logoSize, $logoSize)
    
    $g.Dispose(); $src.Dispose()
    $dir = [System.IO.Path]::GetDirectoryName($outputPath)
    if (!(Test-Path $dir)) { New-Item -ItemType Directory -Path $dir | Out-Null }
    $bmp.Save($outputPath, [System.Drawing.Imaging.ImageFormat]::Png)
    $bmp.Dispose()
    Write-Host "Generated: $outputPath ($canvasSize x $canvasSize with logo $logoSize)"
}

# 1. Adaptive Icon Foreground
# Canvas: 432x432. Safe zone: 288x288. Logo size: 240x240 (leaves breathing space).
ResizeAndPadPng $logoPath "$baseDir\mipmap-xxxhdpi\ic_launcher_foreground.png" 432 240 $null

# 2. Legacy Icons (solid background, scaled down)
$yellow = [System.Drawing.Color]::FromArgb(255, 255, 212, 90)
$sizes = @(
    @{dir="mipmap-ldpi";    px=36},
    @{dir="mipmap-mdpi";    px=48},
    @{dir="mipmap-hdpi";    px=72},
    @{dir="mipmap-xhdpi";   px=96},
    @{dir="mipmap-xxhdpi";  px=144},
    @{dir="mipmap-xxxhdpi"; px=192}
)
foreach ($s in $sizes) {
    # Logo size is roughly 80% of canvas
    $lSize = [Math]::Round($s.px * 0.8)
    ResizeAndPadPng $logoPath "$baseDir\$($s.dir)\ic_launcher.png" $s.px $lSize $yellow
    ResizeAndPadPng $logoPath "$baseDir\$($s.dir)\ic_launcher_round.png" $s.px $lSize $yellow
}

# 3. Splash Screen Logo
# Canvas: 288x288. Target logo size: 150x150 (approx 15-20% smaller than previous 192x192).
ResizeAndPadPng $logoPath "$baseDir\drawable-nodpi\splash_os_icon_exact.png" 288 150 $null

Write-Host "Visuals applied successfully."
