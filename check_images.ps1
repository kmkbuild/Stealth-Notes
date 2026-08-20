Add-Type -AssemblyName System.Drawing
$f1 = "C:\Users\DEKSTOP\.gemini\antigravity\brain\98af5143-998f-4704-8f9a-f3e27e319247\.user_uploaded\media_1787068227950.png"
$f2 = "C:\Users\DEKSTOP\.gemini\antigravity\brain\98af5143-998f-4704-8f9a-f3e27e319247\.user_uploaded\media_1787068228027.png"
$img1 = [System.Drawing.Bitmap]::FromFile($f1)
$img2 = [System.Drawing.Bitmap]::FromFile($f2)
$c1 = $img1.GetPixel(10,10)
$c2 = $img2.GetPixel(10,10)
Write-Host "File1: $($img1.Width)x$($img1.Height), Color: R=$($c1.R) G=$($c1.G) B=$($c1.B)"
Write-Host "File2: $($img2.Width)x$($img2.Height), Color: R=$($c2.R) G=$($c2.G) B=$($c2.B)"
$img1.Dispose()
$img2.Dispose()
