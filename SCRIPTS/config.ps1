# Configuration partagée par tous les scripts OFFERIA (PostgreSQL). Aucun mot de passe n'est écrit dans ce fichier.
$ErrorActionPreference = 'Stop'
$Racine       = Split-Path -Parent $PSScriptRoot
$DossierBack  = Join-Path $Racine 'BACKEND'
$DossierFront = Join-Path $Racine 'FRONTEND'
$DossierSauv  = Join-Path $Racine 'SAUVEGARDES'

# PostgreSQL : dossier "bin" de l'installation (adaptez la version si besoin : 14, 15, 16, 17...).
$PgBin = if ($env:PG_BIN) { $env:PG_BIN } else {
    $c = Get-ChildItem 'C:\Program Files\PostgreSQL' -Directory -ErrorAction SilentlyContinue | Sort-Object { [int]($_.Name -replace '\D','0') } -Descending | Select-Object -First 1
    if ($c) { Join-Path $c.FullName 'bin' } else { 'C:\Program Files\PostgreSQL\16\bin' } }
$Psql     = Join-Path $PgBin 'psql.exe'
$PgDump   = Join-Path $PgBin 'pg_dump.exe'
$PgIsReady= Join-Path $PgBin 'pg_isready.exe'

$DbNom         = 'offeriadb'
$DbUtilisateur = 'offeria_user'
$DbHote        = 'localhost'
$DbPort        = if ($env:OFFERIA_DB_PORT) { $env:OFFERIA_DB_PORT } else { 5432 }

function Lire-MotDePasseApp {
    # Mot de passe de offeria_user : variable d'environnement OFFERIA_DB_PASSWORD, sinon saisie masquée.
    if ($env:OFFERIA_DB_PASSWORD) { return $env:OFFERIA_DB_PASSWORD }
    $s = Read-Host "Mot de passe de l'utilisateur SQL '$DbUtilisateur' (celui choisi à l'étape 01)" -AsSecureString
    return [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($s))
}
function Ecrire-Titre($t) { Write-Host ""; Write-Host "=== $t ===" -ForegroundColor Cyan }
function Ecrire-Ok($t)    { Write-Host "[OK]    $t" -ForegroundColor Green }
function Ecrire-Alerte($t){ Write-Host "[ATTENTION] $t" -ForegroundColor Yellow }
function Ecrire-Erreur($t){ Write-Host "[ERREUR] $t" -ForegroundColor Red }
function Port-Occupe([int]$p) { return [bool](Get-NetTCPConnection -State Listen -LocalPort $p -ErrorAction SilentlyContinue) }

function Initialiser-Secrets {
    # Génère (une seule fois) des secrets aléatoires et les garde dans SCRIPTS\.secrets-local.json (ne jamais partager ce fichier).
    # Ils doivent rester identiques d'un lancement à l'autre : la clé de chiffrement protège les secrets 2FA déjà enregistrés.
    if ($env:OFFERIA_JWT_SECRET -and $env:OFFERIA_CRYPTO_KEY) { return }
    $f = Join-Path $PSScriptRoot '.secrets-local.json'
    if (-not (Test-Path $f)) {
        $rng = [Security.Cryptography.RandomNumberGenerator]::Create()
        $a = New-Object byte[] 48; $rng.GetBytes($a)
        $b = New-Object byte[] 32; $rng.GetBytes($b)
        @{ jwt = [Convert]::ToBase64String($a); crypto = [Convert]::ToBase64String($b) } | ConvertTo-Json | Set-Content -Path $f -Encoding UTF8
        Ecrire-Ok "Secrets locaux générés dans $f (à conserver, ne pas partager)."
    }
    $s = Get-Content $f -Raw | ConvertFrom-Json
    if (-not $env:OFFERIA_JWT_SECRET)  { $env:OFFERIA_JWT_SECRET  = $s.jwt }
    if (-not $env:OFFERIA_CRYPTO_KEY)  { $env:OFFERIA_CRYPTO_KEY  = $s.crypto }
}
