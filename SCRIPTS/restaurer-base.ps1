# Restaure une sauvegarde .sql : .\restaurer-base.ps1 -Fichier "..\SAUVEGARDES\offeriadb_2026....sql"
# ATTENTION : remplace le contenu actuel de la base. Arrêtez le Back-End avant.
param([Parameter(Mandatory = $true)][string]$Fichier)
. "$PSScriptRoot\config.ps1"
if (-not (Test-Path $Fichier)) { Ecrire-Erreur "Fichier introuvable : $Fichier"; exit 1 }
if (Port-Occupe 8081) { Ecrire-Erreur 'Arrêtez d''abord le Back-End (port 8081 occupé).'; exit 1 }
$rep = Read-Host "Cela ECRASE le schéma public de '$DbNom'. Tapez OUI pour continuer"
if ($rep -ne 'OUI') { Write-Host 'Annulé.'; exit 0 }
$env:PGPASSWORD = Lire-MotDePasseApp
& $Psql -h $DbHote -p $DbPort -U $DbUtilisateur -d $DbNom -q -v ON_ERROR_STOP=1 -c "DROP SCHEMA public CASCADE; CREATE SCHEMA public;"
& $Psql -h $DbHote -p $DbPort -U $DbUtilisateur -d $DbNom -q -v ON_ERROR_STOP=1 -f $Fichier
$code = $LASTEXITCODE
Remove-Item Env:PGPASSWORD -ErrorAction SilentlyContinue
if ($code -ne 0) { Ecrire-Erreur 'Restauration échouée.'; exit 1 }
Ecrire-Ok 'Base restaurée.'
