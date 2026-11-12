$ErrorActionPreference = "Stop"
$repoRoot = Split-Path -Parent $PSScriptRoot
$exitCode = 1

$credential = Get-Credential -Message "Credenciais Basic do User Service"
$username = $credential.UserName
$password = $credential.GetNetworkCredential().Password
$credential = $null

try {
    $env:USER_SERVICE_USERNAME = $username
    $env:USER_SERVICE_PASSWORD = $password

    Push-Location (Join-Path $repoRoot "api-gateway")
    try {
        & .\mvnw.cmd test
        $exitCode = $LASTEXITCODE
    }
    finally {
        Pop-Location
    }
}
finally {
    Remove-Item Env:USER_SERVICE_USERNAME, Env:USER_SERVICE_PASSWORD `
        -ErrorAction SilentlyContinue
    $password = $null
}

exit $exitCode