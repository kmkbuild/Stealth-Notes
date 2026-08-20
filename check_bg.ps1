Add-Type -AssemblyName System.Drawing
$src = "C:\Users\DEKSTOP\.gemini\antigravity\brain\98af5143-998f-4704-8f9a-f3e27e319247\.user_uploaded\media_1787040162903.png"
$img = [System.Drawing.Bitmap]::FromFile($src)
$bg = $img.GetPixel(0,0)
Write-Host "Background color detected: R=$($bg.R) G=$($bg.G) B=$($bg.B)"
$img.Dispose()
