# Démarre le Front-End Angular sur http://localhost:4200 (laissez cette fenêtre ouverte).
. "$PSScriptRoot\config.ps1"
if (Port-Occupe 4200) { Ecrire-Erreur 'Le port 4200 est déjà utilisé.'; exit 1 }
if (-not (Test-Path (Join-Path $DossierFront 'node_modules'))) { Ecrire-Erreur 'Dépendances absentes : lancez d''abord .\02-installer-dependances.ps1'; exit 1 }
Ecrire-Titre 'Démarrage du Front-End'
Write-Host 'Site : http://localhost:4200'
Push-Location $DossierFront
try { & npm start } finally { Pop-Location }
