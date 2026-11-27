# Génère la version de production du Front-End (dossier FRONTEND\dist).
. "$PSScriptRoot\config.ps1"
Push-Location $DossierFront
try { & npm run build; if ($LASTEXITCODE -ne 0) { Ecrire-Erreur 'Build échoué.'; exit 1 }; Ecrire-Ok 'Build terminé : FRONTEND\dist\offeria' } finally { Pop-Location }
