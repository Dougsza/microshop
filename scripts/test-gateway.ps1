$ErrorActionPreference = "Stop"

$repoRoot = Split-Path -Parent $PSScriptRoot
$composeFile = Join-Path $repoRoot "compose.integration.yaml"
$projectName = "microshop-integration-" + [Guid]::NewGuid().ToString("N")
$volumeName = "${projectName}_integration_mysql_data"
$composeArgs = @("-f", $composeFile, "-p", $projectName)

$environmentNames = @(
    "GATEWAY_BASE_URL",
    "USER_SERVICE_USERNAME",
    "USER_SERVICE_PASSWORD",
    "MYSQL_DATABASE",
    "MYSQL_USER",
    "MYSQL_PASSWORD",
    "MYSQL_ROOT_PASSWORD"
)
$previousEnvironment = @{}
foreach ($name in $environmentNames) {
    $previousEnvironment[$name] =
        [Environment]::GetEnvironmentVariable($name, "Process")
}

function New-RandomHex {
    $bytes = New-Object byte[] 32
    $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
    try {
        $rng.GetBytes($bytes)
    }
    finally {
        $rng.Dispose()
    }

    return [BitConverter]::ToString($bytes).Replace("-", "").ToLowerInvariant()
}

$exitCode = 1
$composeAttempted = $false
$locationPushed = $false

try {
    $env:GATEWAY_BASE_URL = "http://127.0.0.1:8082"

    # Credenciais aleatórias, separadas das credenciais de desenvolvimento.
    $env:USER_SERVICE_USERNAME = "integration_user"
    $env:USER_SERVICE_PASSWORD = New-RandomHex
    $env:MYSQL_DATABASE = "microshop_integration"
    $env:MYSQL_USER = "integration_user"
    $env:MYSQL_PASSWORD = New-RandomHex
    $env:MYSQL_ROOT_PASSWORD = New-RandomHex

    Push-Location $repoRoot
    $locationPushed = $true

    $composeAttempted = $true
    & docker compose @composeArgs up --build --detach
    if ($LASTEXITCODE -ne 0) {
        throw "docker compose up falhou com código $LASTEXITCODE."
    }

    $authBytes = [Text.Encoding]::UTF8.GetBytes(
        "$($env:USER_SERVICE_USERNAME):$($env:USER_SERVICE_PASSWORD)")
    $authHeader = "Basic " + [Convert]::ToBase64String($authBytes)
    $headers = @{ Authorization = $authHeader }

    $deadline = [DateTime]::UtcNow.AddSeconds(90)
    $gatewayReady = $false
    $lastReadinessError = "nenhuma resposta HTTP 200 recebida"

    while ([DateTime]::UtcNow -lt $deadline) {
        try {
            $response = Invoke-WebRequest `
                -Uri "$($env:GATEWAY_BASE_URL)/api/csrf" `
                -Method Get `
                -Headers $headers `
                -UseBasicParsing `
                -TimeoutSec 3

            if ($response.StatusCode -eq 200) {
                $gatewayReady = $true
                break
            }

            $lastReadinessError = "resposta HTTP $($response.StatusCode)"
        }
        catch {
            $lastReadinessError = $_.Exception.Message
        }

        Start-Sleep -Seconds 2
    }

    if (-not $gatewayReady) {
        throw "Gateway/User Service não ficou pronto em 90 segundos. Último erro: $lastReadinessError"
    }

    Push-Location (Join-Path $repoRoot "api-gateway")
    try {
        & .\mvnw.cmd test
        $exitCode = $LASTEXITCODE
    }
    finally {
        Pop-Location
    }

    if ($exitCode -eq 0) {
        $session = New-Object Microsoft.PowerShell.Commands.WebRequestSession
        $csrfResponse = Invoke-WebRequest `
            -Uri "$($env:GATEWAY_BASE_URL)/api/csrf" `
            -Method Get `
            -Headers $headers `
            -WebSession $session `
            -UseBasicParsing `
            -TimeoutSec 10
        $csrf = $csrfResponse.Content | ConvertFrom-Json
        $email = "persistence-$([Guid]::NewGuid().ToString('N'))@example.test"
        $body = @{
            name = "Integration persistence test"
            email = $email
        } | ConvertTo-Json

        $createResponse = Invoke-WebRequest `
            -Uri "$($env:GATEWAY_BASE_URL)/api/users" `
            -Method Post `
            -Headers @{
                Authorization = $authHeader
                $csrf.headerName = $csrf.token
            } `
            -ContentType "application/json" `
            -Body $body `
            -WebSession $session `
            -UseBasicParsing `
            -TimeoutSec 10
        $createdUser = $createResponse.Content | ConvertFrom-Json
        if ($createResponse.StatusCode -ne 201 -or `
            $null -eq $createdUser.id -or `
            [long]$createdUser.id -le 0) {
            throw "Não foi possível criar o usuário para verificar persistência."
        }

        & docker compose @composeArgs down --remove-orphans
        if ($LASTEXITCODE -ne 0) {
            throw "Não foi possível parar a stack antes do teste de persistência."
        }

        & docker compose @composeArgs up --detach
        if ($LASTEXITCODE -ne 0) {
            throw "Não foi possível recriar a stack para o teste de persistência."
        }

        $deadline = [DateTime]::UtcNow.AddSeconds(90)
        $gatewayReady = $false
        $lastReadinessError = "nenhuma resposta HTTP 200 recebida"

        while ([DateTime]::UtcNow -lt $deadline) {
            try {
                $response = Invoke-WebRequest `
                    -Uri "$($env:GATEWAY_BASE_URL)/api/csrf" `
                    -Method Get `
                    -Headers $headers `
                    -UseBasicParsing `
                    -TimeoutSec 3

                if ($response.StatusCode -eq 200) {
                    $gatewayReady = $true
                    break
                }

                $lastReadinessError = "resposta HTTP $($response.StatusCode)"
            }
            catch {
                $lastReadinessError = $_.Exception.Message
            }

            Start-Sleep -Seconds 2
        }

        if (-not $gatewayReady) {
            throw "Gateway/User Service não ficou pronto após recriar a stack. Último erro: $lastReadinessError"
        }

        $persistedResponse = Invoke-WebRequest `
            -Uri "$($env:GATEWAY_BASE_URL)/api/users/$($createdUser.id)" `
            -Method Get `
            -Headers $headers `
            -UseBasicParsing `
            -TimeoutSec 10
        $persistedUser = $persistedResponse.Content | ConvertFrom-Json

        if ($persistedResponse.StatusCode -ne 200 -or $persistedUser.email -ne $email) {
            throw "O usuário de teste não foi encontrado no banco após recriar a stack."
        }

        Write-Host "Persistence confirmed: the user remained available after recreating the containers."
    }
}
catch {
    Write-Error -Message $_.Exception.Message -ErrorAction Continue
    $exitCode = 1
}
finally {
    if ($composeAttempted) {
        try {
            & docker compose @composeArgs down --remove-orphans
            $downExitCode = $LASTEXITCODE

            if ($downExitCode -ne 0) {
                Write-Warning "A stack de integração não pôde ser parada (código $downExitCode); o volume não será removido."
                if ($exitCode -eq 0) {
                    $exitCode = 1
                }
            }
            else {
                $existingVolumes = @(& docker volume ls --quiet)
                $volumeListExitCode = $LASTEXITCODE

                if ($volumeListExitCode -ne 0) {
                    Write-Warning "Não foi possível verificar o volume de integração."
                    if ($exitCode -eq 0) {
                        $exitCode = 1
                    }
                }
                elseif ($existingVolumes -contains $volumeName) {
                    & docker volume rm $volumeName
                    if ($LASTEXITCODE -ne 0) {
                        Write-Warning "Não foi possível remover o volume exclusivo de integração: $volumeName"
                        if ($exitCode -eq 0) {
                            $exitCode = 1
                        }
                    }
                }
            }
        }
        catch {
            Write-Warning "Falha durante a limpeza da stack de integração: $($_.Exception.Message)"
            if ($exitCode -eq 0) {
                $exitCode = 1
            }
        }
    }

    foreach ($name in $environmentNames) {
        $previousValue = $previousEnvironment[$name]
        if ($null -eq $previousValue) {
            Remove-Item "Env:$name" -ErrorAction SilentlyContinue
        }
        else {
            Set-Item "Env:$name" -Value $previousValue
        }
    }

    if ($locationPushed) {
        Pop-Location
    }
}

exit $exitCode