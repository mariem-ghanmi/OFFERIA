# Crée la base `offeriadb` et l'utilisateur `offeria_user` dans PostgreSQL. Peut être relancé sans danger.
# Vous devrez saisir : (1) le mot de passe de l'administrateur PostgreSQL "postgres" (choisi à l'installation),
# (2) un NOUVEAU mot de passe pour offeria_user (il n'est écrit nulle part dans le projet).
. "$PSScriptRoot\config.ps1"
if (-not (Test-Path $Psql)) { Ecrire-Erreur "psql.exe introuvable ($PgBin)."; exit 1 }
if (-not (Port-Occupe ([int]$DbPort))) { Ecrire-Erreur 'Le service PostgreSQL n''est pas démarré.'; exit 1 }

$adminSec = Read-Host "Mot de passe de l'administrateur PostgreSQL 'postgres'" -AsSecureString
$env:PGPASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($adminSec))
$appPwd = Lire-MotDePasseApp
if ($appPwd.Length -lt 8) { Ecrire-Erreur 'Choisissez un mot de passe d''au moins 8 caractères.'; exit 1 }
$pwdSql = $appPwd.Replace("'", "''")

$existeRole = & $Psql -h $DbHote -p $DbPort -U postgres -d postgres -At -c "SELECT 1 FROM pg_roles WHERE rolname='$DbUtilisateur'"
if ($LASTEXITCODE -ne 0) { Ecrire-Erreur 'Connexion refusée : mot de passe postgres incorrect ?'; exit 1 }
if ($existeRole) { & $Psql -h $DbHote -p $DbPort -U postgres -d postgres -q -c "ALTER ROLE $DbUtilisateur WITH LOGIN PASSWORD '$pwdSql'" }
else { & $Psql -h $DbHote -p $DbPort -U postgres -d postgres -q -c "CREATE ROLE $DbUtilisateur WITH LOGIN PASSWORD '$pwdSql'" }

$existeBase = & $Psql -h $DbHote -p $DbPort -U postgres -d postgres -At -c "SELECT 1 FROM pg_database WHERE datname='$DbNom'"
if (-not $existeBase) { & $Psql -h $DbHote -p $DbPort -U postgres -d postgres -q -c "CREATE DATABASE $DbNom OWNER $DbUtilisateur ENCODING 'UTF8' TEMPLATE template0" }
& $Psql -h $DbHote -p $DbPort -U postgres -d $DbNom -q -c "GRANT ALL ON SCHEMA public TO $DbUtilisateur"
if ($LASTEXITCODE -ne 0) { Ecrire-Erreur 'Échec de la création.'; exit 1 }
Remove-Item Env:PGPASSWORD -ErrorAction SilentlyContinue
Ecrire-Ok "Base '$DbNom' et utilisateur '$DbUtilisateur' prêts."
Write-Host "Retenez le mot de passe choisi : vous le saisirez au démarrage du Back-End (ou définissez `$env:OFFERIA_DB_PASSWORD)."
Write-Host "Les tables sont créées automatiquement au premier démarrage du Back-End (Flyway)."
