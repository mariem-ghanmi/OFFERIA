# Vérifie le Back-End démarré : santé, routes publiques/privées, JWT. Usage : .\verifier-sante.ps1  (le Back-End doit tourner)
# Mot de passe admin demandé en saisie masquée (comptes de démonstration : voir README). Aucun secret n'est écrit ici.
param([string]$Base = 'http://localhost:8081')
$ErrorActionPreference = 'Continue'
function Appel($methode, $url, $corps, $jeton) {
    $h = @{}; if ($jeton) { $h['Authorization'] = "Bearer $jeton" }
    try {
        $r = Invoke-WebRequest -Method $methode -Uri $url -Headers $h -Body $corps -ContentType 'application/json' -UseBasicParsing
        return @{ Code = [int]$r.StatusCode; Corps = $r.Content }
    } catch {
        $code = if ($_.Exception.Response) { [int]$_.Exception.Response.StatusCode } else { 0 }
        $txt = ''
        if ($_.Exception.Response) { try { $txt = (New-Object IO.StreamReader($_.Exception.Response.GetResponseStream())).ReadToEnd() } catch {} }
        return @{ Code = $code; Corps = $txt }
    }
}
function Verifier($nom, $obtenu, $attendu) {
    if ($attendu -contains $obtenu) { Write-Host "[OK]    $nom -> $obtenu" -ForegroundColor Green } else { Write-Host "[ECHEC] $nom -> $obtenu (attendu : $($attendu -join ' ou '))" -ForegroundColor Red; $script:echecs++ }
}
$echecs = 0
$r = Appel 'GET' "$Base/actuator/health"; Verifier 'Santé publique /actuator/health' $r.Code @(200); Write-Host "        $($r.Corps)"
$r = Appel 'GET' "$Base/api/categories"; Verifier 'Route publique /api/categories' $r.Code @(200)
$r = Appel 'GET' "$Base/api/me"; Verifier 'Route privée sans jeton /api/me' $r.Code @(401)
$r = Appel 'GET' "$Base/actuator/info"; Verifier 'Actuator info sans jeton' $r.Code @(401)
$mail = Read-Host 'E-mail administrateur (par défaut admin@offeria.tn)'; if (-not $mail) { $mail = 'admin@offeria.tn' }
$sec = Read-Host 'Mot de passe administrateur' -AsSecureString
$mdp = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($sec))
$corps = (@{ email = $mail; password = $mdp } | ConvertTo-Json)
$r = Appel 'POST' "$Base/api/auth/login" $corps $null; Verifier 'Connexion JWT /api/auth/login' $r.Code @(200)
$jeton = $null
if ($r.Code -eq 200) { $o = $r.Corps | ConvertFrom-Json; $jeton = if ($o.accessToken) { $o.accessToken } else { $o.token } }
if ($jeton) {
    $r = Appel 'GET' "$Base/api/me" $null $jeton; Verifier 'Route privée avec jeton /api/me' $r.Code @(200)
    $r = Appel 'GET' "$Base/api/admin/dashboard" $null $jeton; Verifier 'Route admin avec jeton admin' $r.Code @(200)
    $r = Appel 'GET' "$Base/actuator/health" $null $jeton; Verifier 'Santé détaillée (admin)' $r.Code @(200); Write-Host "        $($r.Corps)"
} else { Write-Host '[INFO] Pas de jeton : tests privés ignorés.' -ForegroundColor Yellow }
if ($echecs -eq 0) { Write-Host 'Tous les contrôles ont réussi.' -ForegroundColor Green } else { Write-Host "$echecs contrôle(s) en échec." -ForegroundColor Red; exit 1 }
