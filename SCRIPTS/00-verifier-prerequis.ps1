# Vérifie que tout est prêt : Java 21, Maven, Node.js, PostgreSQL et ports libres.
. "$PSScriptRoot\config.ps1"
$problemes = 0

Ecrire-Titre 'Java (JDK 21 ou plus récent)'
try {
    $v = (& java -version 2>&1 | Select-Object -First 1).ToString()
    if ($v -match '"(\d+)') { $maj = [int]$Matches[1] } else { $maj = 0 }
    if ($maj -ge 21) { Ecrire-Ok $v } else { Ecrire-Erreur "Java $maj détecté : installez un JDK 21 (Temurin) et vérifiez JAVA_HOME."; $problemes++ }
} catch { Ecrire-Erreur 'Java introuvable. Installez un JDK 21 (https://adoptium.net) puis rouvrez PowerShell.'; $problemes++ }

Ecrire-Titre 'Maven'
try { $m = (& mvn -v 2>&1 | Select-Object -First 1).ToString(); Ecrire-Ok $m }
catch { Ecrire-Erreur 'Maven introuvable. Installez Apache Maven 3.9+ et ajoutez son dossier bin au PATH.'; $problemes++ }

Ecrire-Titre 'Node.js et npm (Node 18.19+ / 20 / 22)'
try {
    $n = (& node -v).ToString(); $np = (& npm -v).ToString()
    if ($n -match 'v(\d+)' -and [int]$Matches[1] -ge 18) { Ecrire-Ok "Node $n, npm $np" } else { Ecrire-Erreur "Node $n trop ancien."; $problemes++ }
} catch { Ecrire-Erreur 'Node.js introuvable. Installez la version LTS depuis https://nodejs.org'; $problemes++ }

Ecrire-Titre 'PostgreSQL'
if (Test-Path $Psql) { Ecrire-Ok ((& $Psql --version) -join ' ') } else { Ecrire-Erreur "psql.exe introuvable dans $PgBin. Installez PostgreSQL (https://www.postgresql.org/download/windows/) ou définissez `$env:PG_BIN."; $problemes++ }
if (Port-Occupe ([int]$DbPort)) { Ecrire-Ok "PostgreSQL écoute sur le port $DbPort" } else { Ecrire-Alerte "Rien n'écoute sur le port $DbPort : démarrez le service PostgreSQL (services.msc → postgresql-x64-16 → Démarrer)."; $problemes++ }

Ecrire-Titre 'Ports de l''application'
foreach ($p in 8081, 4200) { if (Port-Occupe $p) { Ecrire-Alerte "Le port $p est déjà utilisé (autre application, ou OFFERIA déjà lancé)." } else { Ecrire-Ok "Port $p libre" } }

Write-Host ""
if ($problemes -eq 0) { Ecrire-Ok 'Tout est prêt. Étape suivante : .\01-creer-base.ps1' } else { Ecrire-Erreur "$problemes point(s) à corriger avant de continuer."; exit 1 }
