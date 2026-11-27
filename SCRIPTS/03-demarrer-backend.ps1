# Démarre le Back-End Spring Boot sur http://localhost:8081 (laissez cette fenêtre ouverte).
. "$PSScriptRoot\config.ps1"
if (Port-Occupe 8081) { Ecrire-Erreur 'Le port 8081 est déjà utilisé.'; exit 1 }
$env:OFFERIA_DB_URL      = "jdbc:postgresql://${DbHote}:${DbPort}/$DbNom"
$env:OFFERIA_DB_USER     = $DbUtilisateur
$env:OFFERIA_DB_PASSWORD = Lire-MotDePasseApp
Initialiser-Secrets
if (-not $env:OFFERIA_DEMO_DATA) { $env:OFFERIA_DEMO_DATA = 'true' }   # 'false' pour ne pas créer les comptes de démonstration
if (-not $env:OFFERIA_DEMO_ADMIN_PASSWORD) { $env:OFFERIA_DEMO_ADMIN_PASSWORD = 'Admin#Offeria2026' }   # mot de passe du compte admin de démo (modifiable)
if (-not $env:OFFERIA_DEMO_PASSWORD) { $env:OFFERIA_DEMO_PASSWORD = 'Demo#Offeria2026' }
Ecrire-Titre 'Démarrage du Back-End (le premier lancement crée les tables, comptez 1 à 2 minutes)'
Write-Host "API : http://localhost:8081   |   Swagger : http://localhost:8081/swagger-ui.html"
Push-Location $DossierBack
try { & mvn spring-boot:run } finally { Pop-Location }
