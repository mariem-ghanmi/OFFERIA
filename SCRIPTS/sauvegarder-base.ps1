# Sauvegarde complète de la base PostgreSQL (fichier .sql dans SAUVEGARDES\), via pg_dump.
. "$PSScriptRoot\config.ps1"
if (-not (Test-Path $PgDump)) { Ecrire-Erreur "pg_dump.exe introuvable ($PgBin)."; exit 1 }
New-Item -ItemType Directory -Force -Path $DossierSauv | Out-Null
$fichier = Join-Path $DossierSauv ("offeriadb_{0:yyyyMMdd_HHmmss}.sql" -f (Get-Date))
$env:PGPASSWORD = Lire-MotDePasseApp
& $PgDump -h $DbHote -p $DbPort -U $DbUtilisateur --no-owner --no-privileges --encoding=UTF8 -f $fichier $DbNom
$code = $LASTEXITCODE
Remove-Item Env:PGPASSWORD -ErrorAction SilentlyContinue
if ($code -ne 0) { Ecrire-Erreur 'Sauvegarde échouée.'; exit 1 }
Ecrire-Ok "Sauvegarde créée : $fichier"
