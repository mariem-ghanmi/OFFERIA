# Migration des DONNÉES existantes de MySQL/MariaDB (XAMPP) vers PostgreSQL. La base MySQL n'est JAMAIS modifiée (lecture seule).
#
# Prérequis : 1) PostgreSQL prêt (01-creer-base.ps1) ; 2) le Back-End a été démarré UNE FOIS pour créer les tables (Flyway),
# puis arrêté ; 3) MySQL (XAMPP) démarré avec l'ancienne base `offeriadb`. Faites d'abord une sauvegarde MySQL (mysqldump).
# ATTENTION : les tables PostgreSQL (hors historique Flyway) sont VIDÉES puis remplies avec les données MySQL (mêmes identifiants).
#
# Usage :  .\migrer-donnees-mysql-vers-postgresql.ps1
. "$PSScriptRoot\config.ps1"
$Xampp    = if ($env:XAMPP_HOME) { $env:XAMPP_HOME } else { 'C:\xampp' }
$MysqlExe = Join-Path $Xampp 'mysql\bin\mysql.exe'
if (-not (Test-Path $MysqlExe)) { Ecrire-Erreur "mysql.exe introuvable ($MysqlExe). Définissez `$env:XAMPP_HOME."; exit 1 }
if (-not (Test-Path $Psql)) { Ecrire-Erreur "psql.exe introuvable ($PgBin)."; exit 1 }
if (Port-Occupe 8081) { Ecrire-Erreur 'Arrêtez le Back-End avant la migration.'; exit 1 }

$mysqlUser = Read-Host "Utilisateur MySQL à utiliser en LECTURE (par défaut root)"; if (-not $mysqlUser) { $mysqlUser = 'root' }
$mysqlPwdSec = Read-Host "Mot de passe MySQL (laisser vide si aucun)" -AsSecureString
$mysqlPwd = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($mysqlPwdSec))
$mysqlDb  = Read-Host "Nom de la base MySQL source (par défaut offeriadb)"; if (-not $mysqlDb) { $mysqlDb = 'offeriadb' }
$mysqlBase = @('-u', $mysqlUser, '--default-character-set=utf8mb4')
if ($mysqlPwd) { $mysqlBase += "-p$mysqlPwd" }

$adminSec = Read-Host "Mot de passe de l'administrateur PostgreSQL 'postgres' (nécessaire pour charger sans ordre de clés)" -AsSecureString
$env:PGPASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($adminSec))
$env:PGCLIENTENCODING = 'UTF8'
$pg = @('-h', $DbHote, '-p', "$DbPort", '-U', 'postgres', '-d', $DbNom, '-v', 'ON_ERROR_STOP=1', '-q')

# 1) Tables source (MySQL), hors historique Flyway.
$tables = & $MysqlExe @mysqlBase -N -B -e "SELECT table_name FROM information_schema.tables WHERE table_schema='$mysqlDb' AND table_type='BASE TABLE' AND table_name NOT LIKE 'flyway%' ORDER BY table_name"
if ($LASTEXITCODE -ne 0 -or -not $tables) { Ecrire-Erreur 'Impossible de lire les tables MySQL (identifiants ? base ?).'; exit 1 }
Ecrire-Titre ("{0} tables à migrer" -f @($tables).Count)

$rep = Read-Host "Les tables PostgreSQL de '$DbNom' seront VIDÉES puis remplies. Tapez OUI pour continuer"
if ($rep -ne 'OUI') { Write-Host 'Annulé.'; exit 0 }

$tmp = Join-Path $env:TEMP 'offeria_migration'
New-Item -ItemType Directory -Force -Path $tmp | Out-Null
$liste = ($tables | ForEach-Object { $_.Trim() }) -join ', '
& $Psql @pg -c "TRUNCATE TABLE $liste RESTART IDENTITY CASCADE"
if ($LASTEXITCODE -ne 0) { Ecrire-Erreur 'TRUNCATE échoué : les tables PostgreSQL existent-elles (démarrage préalable du Back-End) ?'; exit 1 }

$rapport = @()
foreach ($t in $tables) {
    $t = $t.Trim()
    $cols = (& $MysqlExe @mysqlBase -N -B -e "SELECT GROUP_CONCAT(column_name ORDER BY ordinal_position SEPARATOR ',') FROM information_schema.columns WHERE table_schema='$mysqlDb' AND table_name='$t'").Trim()
    $fichier = Join-Path $tmp "$t.tsv"
    # Le mode batch de mysql écrit exactement le format texte de COPY (tabulations, \N pour NULL, \\ \n \t échappés).
    $argsMysql = ($mysqlBase | ForEach-Object { '"' + $_ + '"' }) -join ' '
    cmd /c "`"$MysqlExe`" $argsMysql -N -B -e `"SELECT $cols FROM ``$t```" $mysqlDb > `"$fichier`""
    if ($LASTEXITCODE -ne 0) { Ecrire-Erreur "Export de $t échoué."; exit 1 }
    # session_replication_role=replica (superuser) : charge sans dépendre de l'ordre des clés étrangères.
    $copy = "\copy $t ($cols) FROM '" + ($fichier -replace '\\', '/') + "'"
    & $Psql @pg -c "SET session_replication_role = replica;" -c $copy
    if ($LASTEXITCODE -ne 0) { Ecrire-Erreur "Chargement de $t échoué."; exit 1 }
    $nMy = (& $MysqlExe @mysqlBase -N -B -e "SELECT COUNT(*) FROM ``$t`` " $mysqlDb).Trim()
    $nPg = (& $Psql @pg -At -c "SELECT COUNT(*) FROM $t").Trim()
    $ok = if ($nMy -eq $nPg) { 'OK' } else { 'ÉCART' }
    $rapport += [pscustomobject]@{ Table = $t; MySQL = $nMy; PostgreSQL = $nPg; Etat = $ok }
}

# 2) Remise à niveau des compteurs d'identifiants.
$reset = @"
DO `$`$ DECLARE r record; BEGIN
 FOR r IN SELECT c.table_name FROM information_schema.columns c JOIN information_schema.tables t ON t.table_name=c.table_name AND t.table_schema=c.table_schema
          WHERE c.table_schema='public' AND c.column_name='id' AND c.is_identity='YES' AND t.table_type='BASE TABLE' LOOP
   EXECUTE format('SELECT setval(pg_get_serial_sequence(%L,''id''), COALESCE((SELECT MAX(id) FROM %I),0)+1, false)', r.table_name, r.table_name);
 END LOOP; END `$`$;
"@
& $Psql @pg -c $reset
if ($LASTEXITCODE -ne 0) { Ecrire-Alerte 'Remise à niveau des identifiants échouée (à faire manuellement, voir DOCUMENTATION/MIGRATION_POSTGRESQL.md).' }

$rapport | Format-Table -AutoSize
Remove-Item Env:PGPASSWORD -ErrorAction SilentlyContinue
if (@($rapport | Where-Object { $_.Etat -ne 'OK' }).Count -eq 0) { Ecrire-Ok 'Migration terminée : tous les comptages correspondent. La base MySQL n''a pas été modifiée.' }
else { Ecrire-Erreur 'Des écarts de comptage existent : ne basculez pas en production avant d''avoir compris pourquoi.'; exit 1 }
