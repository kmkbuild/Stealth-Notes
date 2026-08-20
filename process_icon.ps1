Add-Type -AssemblyName System.Drawing
$src = "C:\Users\DEKSTOP\.gemini\antigravity\brain\98af5143-998f-4704-8f9a-f3e27e319247\.user_uploaded\media_1787040162903.png"
$img = [System.Drawing.Bitmap]::FromFile($src)
$out = New-Object System.Drawing.Bitmap($img.Width, $img.Height, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
$bg = $img.GetPixel(0,0)
for ($y=0; $y -lt $img.Height; $y++) {
    for ($x=0; $x -lt $img.Width; $x++) {
        $p = $img.GetPixel($x,$y)
        $diff = [Math]::Abs($p.R - $bg.R) + [Math]::Abs($p.G - $bg.G) + [Math]::Abs($p.B - $bg.B)
        # Using 25 as threshold to catch antialiasing fringes
        if ($diff -lt 25) {
            $out.SetPixel($x, $y, [System.Drawing.Color]::Transparent)
        } else {
            $out.SetPixel($x, $y, $p)
        }
    }
}
if (!(Test-Path "D:\Stealth notes\app\src\main\res\drawable-nodpi")) { New-Item -ItemType Directory -Path "D:\Stealth notes\app\src\main\res\drawable-nodpi" | Out-Null }
$out.Save("D:\Stealth notes\app\src\main\res\drawable-nodpi\ic_app_logo.png", [System.Drawing.Imaging.ImageFormat]::Png)

# Resize for Adaptive Foreground (432x432)
$bmpFg = New-Object System.Drawing.Bitmap(432, 432, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
$g = [System.Drawing.Graphics]::FromImage($bmpFg)
$g.Clear([System.Drawing.Color]::Transparent)
$g.CompositingQuality = [System.Drawing.Drawing2D.CompositingQuality]::HighQuality
$g.InterpolationMode  = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
$g.SmoothingMode      = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
$g.DrawImage($out, 0, 0, 432, 432)
$g.Dispose()
$bmpFg.Save("D:\Stealth notes\app\src\main\res\mipmap-xxxhdpi\ic_launcher_foreground.png", [System.Drawing.Imaging.ImageFormat]::Png)
$bmpFg.Dispose()

Write-Host "Processed image saved."
$img.Dispose()
$out.Dispose()
