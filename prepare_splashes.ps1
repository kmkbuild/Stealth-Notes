Add-Type -AssemblyName System.Drawing
$f1 = "C:\Users\DEKSTOP\.gemini\antigravity\brain\98af5143-998f-4704-8f9a-f3e27e319247\.user_uploaded\media_1787068228027.png"

$img1 = [System.Drawing.Bitmap]::FromFile($f1)
$w = $img1.Width
$h = $img1.Height

$osIcon = New-Object System.Drawing.Bitmap(288, 288)
$g = [System.Drawing.Graphics]::FromImage($osIcon)

$x = [int](($w - 288) / 2)
$y = [int](($h - 288) / 2)

$srcRect = New-Object System.Drawing.Rectangle($x, $y, 288, 288)
$destRect = New-Object System.Drawing.Rectangle(0, 0, 288, 288)
$g.DrawImage($img1, $destRect, $srcRect, [System.Drawing.GraphicsUnit]::Pixel)
$g.Dispose()

$osIcon.Save("D:\Stealth notes\app\src\main\res\drawable-nodpi\splash_os_icon_exact.png", [System.Drawing.Imaging.ImageFormat]::Png)
$osIcon.Dispose()
$img1.Dispose()
Write-Host "OS icon generated."
