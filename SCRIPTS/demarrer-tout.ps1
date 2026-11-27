# Ouvre deux fenêtres PowerShell : une pour le Back-End (demande le mot de passe SQL), une pour le Front-End.
. "$PSScriptRoot\config.ps1"
Start-Process powershell -ArgumentList '-NoExit', '-ExecutionPolicy', 'Bypass', '-File', (Join-Path $PSScriptRoot '03-demarrer-backend.ps1')
Start-Sleep -Seconds 3
Start-Process powershell -ArgumentList '-NoExit', '-ExecutionPolicy', 'Bypass', '-File', (Join-Path $PSScriptRoot '04-demarrer-frontend.ps1')
Ecrire-Ok 'Deux fenêtres ont été ouvertes. Saisissez le mot de passe SQL dans la fenêtre du Back-End ; quand elle affiche "Started OfferiaApplication", ouvrez http://localhost:4200'
