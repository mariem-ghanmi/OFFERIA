# Sauvegarde les images/documents téléversés (BACKEND\uploads) dans une archive .zip.
. "$PSScriptRoot\config.ps1"
$src = Join-Path $DossierBack 'uploads'
if (-not (Test-Path $src)) { Ecrire-Alerte "Aucun dossier 'uploads' pour l'instant : rien à sauvegarder."; exit 0 }
New-Item -ItemType Directory -Force -Path $DossierSauv | Out-Null
$zip = Join-Path $DossierSauv ("uploads_{0:yyyyMMdd_HHmmss}.zip" -f (Get-Date))
Compress-Archive -Path (Join-Path $src '*') -DestinationPath $zip
Ecrire-Ok "Archive créée : $zip"
