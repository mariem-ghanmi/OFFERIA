# Télécharge les dépendances Maven (Back-End) et npm (Front-End). Nécessite Internet, une seule fois.
. "$PSScriptRoot\config.ps1"
Ecrire-Titre 'Back-End : dépendances Maven'
Push-Location $DossierBack
try { & mvn -q dependency:go-offline; if ($LASTEXITCODE -ne 0) { Ecrire-Alerte 'go-offline incomplet (ce n''est pas bloquant) ; Maven téléchargera le reste au démarrage.' } else { Ecrire-Ok 'Dépendances Maven prêtes' } } finally { Pop-Location }

Ecrire-Titre 'Front-End : dépendances npm'
Push-Location $DossierFront
try { & npm install --no-audit --no-fund; if ($LASTEXITCODE -ne 0) { Ecrire-Erreur 'npm install a échoué.'; exit 1 }; Ecrire-Ok 'Dépendances npm installées' } finally { Pop-Location }
