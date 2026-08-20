Add-Type -AssemblyName System.Drawing
$logoPath = "D:\Stealth notes\app\src\main\res\drawable-nodpi\ic_app_logo.png"
$logo = [System.Drawing.Image]::FromFile($logoPath)

# OS Splash icon needs a 288x288 canvas, safe zone is 192x192
$bmp = New-Object System.Drawing.Bitmap(288, 288, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
$g = [System.Drawing.Graphics]::FromImage($bmp)
$g.Clear([System.Drawing.Color]::Transparent)
$g.CompositingQuality = [System.Drawing.Drawing2D.CompositingQuality]::HighQuality
$g.InterpolationMode  = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
$g.SmoothingMode      = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias

# We want the logo to be 192x192 in the center
# (288 - 192) / 2 = 48
$g.DrawImage($logo, 48, 48, 192, 192)
$g.Dispose()

$bmp.Save("D:\Stealth notes\app\src\main\res\drawable-nodpi\splash_os_icon.png", [System.Drawing.Imaging.ImageFormat]::Png)
$bmp.Dispose()
$logo.Dispose()
Write-Host "Created splash_os_icon.png"
