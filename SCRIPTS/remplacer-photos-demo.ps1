# Remplace les illustrations de démonstration par VOS photos réelles.
# Usage : .\remplacer-photos-demo.ps1 -Dossier "C:\MesPhotos"
# Le dossier doit contenir des images nommées comme dans DOCUMENTATION\PHOTOS_DEMO_CORRESPONDANCE.csv (ex. demo-p01.jpg, demo-s03.jpg...)
# ou .png / .jpeg avec le même nom de base. Chaque image est convertie en JPEG 1200 px max et copiée dans :
#   - BACKEND\uploads\public           (effet immédiat, sans redémarrer)
#   - BACKEND\src\main\resources\demo\images (pour une future base neuve)
param([Parameter(Mandatory = $true)][string]$Dossier)
Add-Type -AssemblyName System.Drawing
$racine = Split-Path $PSScriptRoot -Parent
$cibles = @((Join-Path $racine 'BACKEND\uploads\public'), (Join-Path $racine 'BACKEND\src\main\resources\demo\images'))
foreach ($c in $cibles) { if (-not (Test-Path $c)) { New-Item -ItemType Directory -Path $c | Out-Null } }
$codec = [System.Drawing.Imaging.ImageCodecInfo]::GetImageEncoders() | Where-Object { $_.MimeType -eq 'image/jpeg' }
$params = New-Object System.Drawing.Imaging.EncoderParameters(1)
$params.Param[0] = New-Object System.Drawing.Imaging.EncoderParameter([System.Drawing.Imaging.Encoder]::Quality, 85L)
$n = 0
Get-ChildItem -Path $Dossier -File | Where-Object { $_.Extension -match '^\.(jpg|jpeg|png)$' -and $_.BaseName -like 'demo-*' } | ForEach-Object {
    $src = [System.Drawing.Image]::FromFile($_.FullName)
    try {
        $ratio = [Math]::Min(1.0, 1200.0 / [Math]::Max($src.Width, $src.Height))
        $w = [int]($src.Width * $ratio); $h = [int]($src.Height * $ratio)
        $bmp = New-Object System.Drawing.Bitmap($w, $h)
        $g = [System.Drawing.Graphics]::FromImage($bmp)
        $g.InterpolationMode = 'HighQualityBicubic'; $g.DrawImage($src, 0, 0, $w, $h); $g.Dispose()
        foreach ($c in $cibles) { $bmp.Save((Join-Path $c ($_.BaseName + '.jpg')), $codec, $params) }
        $bmp.Dispose(); $n++
    } finally { $src.Dispose() }
}
Write-Host "$n photo(s) remplacée(s). Rechargez la page (Ctrl+F5) pour les voir." -ForegroundColor Green
