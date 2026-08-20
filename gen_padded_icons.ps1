Add-Type -AssemblyName System.Drawing

$src = "C:\Users\DEKSTOP\.gemini\antigravity\brain\98af5143-998f-4704-8f9a-f3e27e319247\.user_uploaded\media_1786967823877.png"
$baseDir = "D:\Stealth notes\app\src\main\res"

function ResizePng($inputPath, $outputDir, $size, $name) {
    $img = [System.Drawing.Image]::FromFile($inputPath)
    $bmp = New-Object System.Drawing.Bitmap($size, $size)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.CompositingQuality = [System.Drawing.Drawing2D.CompositingQuality]::HighQuality
    $g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
    $g.DrawImage($img, 0, 0, $size, $size)
    $g.Dispose()
    $img.Dispose()
    if (!(Test-Path $outputDir)) { New-Item -ItemType Directory -Path $outputDir | Out-Null }
    $bmp.Save([System.IO.Path]::Combine($outputDir, $name), [System.Drawing.Imaging.ImageFormat]::Png)
    $bmp.Dispose()
    Write-Host "Generated: $outputDir\$name ($size x $size)"
}

# Standard launcher icons
ResizePng $src "$baseDir\mipmap-ldpi"    36  "ic_launcher.png"
ResizePng $src "$baseDir\mipmap-mdpi"    48  "ic_launcher.png"
ResizePng $src "$baseDir\mipmap-hdpi"    72  "ic_launcher.png"
ResizePng $src "$baseDir\mipmap-xhdpi"   96  "ic_launcher.png"
ResizePng $src "$baseDir\mipmap-xxhdpi"  144 "ic_launcher.png"
ResizePng $src "$baseDir\mipmap-xxxhdpi" 192 "ic_launcher.png"

# Round launcher icons
ResizePng $src "$baseDir\mipmap-ldpi"    36  "ic_launcher_round.png"
ResizePng $src "$baseDir\mipmap-mdpi"    48  "ic_launcher_round.png"
ResizePng $src "$baseDir\mipmap-hdpi"    72  "ic_launcher_round.png"
ResizePng $src "$baseDir\mipmap-xhdpi"   96  "ic_launcher_round.png"
ResizePng $src "$baseDir\mipmap-xxhdpi"  144 "ic_launcher_round.png"
ResizePng $src "$baseDir\mipmap-xxxhdpi" 192 "ic_launcher_round.png"

# Large foreground for adaptive icon
ResizePng $src "$baseDir\mipmap-xxxhdpi" 432 "ic_launcher_foreground.png"

Write-Host "All padded icons generated successfully."
