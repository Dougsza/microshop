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

function Get-HttpStatus {
    param([scriptblock] $Action)

    try {
        $response = & $Action
        return [int] $response.StatusCode
    }
    catch {
        $response = $_.Exception.Response
        if ($null -ne $response) {
            return [int] $response.StatusCode
        }

        return 0
    }
}

function Assert-HttpStatus {
    param(
        [string] $Scenario,
        [int] $Expected,
        [int] $Actual
    )

    if ($Actual -ne $Expected) {
        throw "${Scenario}: esperado HTTP $Expected, recebido HTTP $Actual."
    }

    Write-Host "${Scenario}: HTTP $Actual"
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

    $productDeadline = [DateTime]::UtcNow.AddSeconds(90)
    $productReady = $false
    $lastProductReadinessError = "nenhuma resposta HTTP 200 recebida"

    while ([DateTime]::UtcNow -lt $productDeadline) {
        try {
            $productResponse = Invoke-WebRequest `
                -Uri "$($env:GATEWAY_BASE_URL)/api/products/csrf" `
                -Method Get `
                -Headers $headers `
                -UseBasicParsing `
                -TimeoutSec 3

            if ($productResponse.StatusCode -eq 200) {
                $productReady = $true
                break
            }

            $lastProductReadinessError = "resposta HTTP $($productResponse.StatusCode)"
        }
        catch {
            $lastProductReadinessError = $_.Exception.Message
        }

        Start-Sleep -Seconds 2
    }

    if (-not $productReady) {
        throw "Product Service não ficou pronto em 90 segundos. Último erro: $lastProductReadinessError"
    }

    $productBody = @{
        name = "Gateway integration product"
        description = "Validação consolidada de segurança"
        price = 10.00
        category = "Teste"
        quantityAvailable = 1
    } | ConvertTo-Json

    $withoutAuthStatus = Get-HttpStatus {
        Invoke-WebRequest `
            -Uri "$($env:GATEWAY_BASE_URL)/api/products" `
            -Method Post `
            -ContentType "application/json" `
            -Body $productBody `
            -UseBasicParsing `
            -TimeoutSec 10
    }
    Assert-HttpStatus "Produto sem autenticação" 401 $withoutAuthStatus

    $withoutCsrfStatus = Get-HttpStatus {
        Invoke-WebRequest `
            -Uri "$($env:GATEWAY_BASE_URL)/api/products" `
            -Method Post `
            -Headers $headers `
            -ContentType "application/json" `
            -Body $productBody `
            -UseBasicParsing `
            -TimeoutSec 10
    }
    Assert-HttpStatus "Produto com Basic Auth sem CSRF" 403 $withoutCsrfStatus

    $productSession = New-Object Microsoft.PowerShell.Commands.WebRequestSession
    $productCsrfResponse = Invoke-WebRequest `
        -Uri "$($env:GATEWAY_BASE_URL)/api/products/csrf" `
        -Method Get `
        -Headers $headers `
        -WebSession $productSession `
        -UseBasicParsing `
        -TimeoutSec 10
    $productCsrf = $productCsrfResponse.Content | ConvertFrom-Json
    $productWriteHeaders = @{
        Authorization = $authHeader
        $productCsrf.headerName = $productCsrf.token
    }

    $createProductResponse = Invoke-WebRequest `
        -Uri "$($env:GATEWAY_BASE_URL)/api/products" `
        -Method Post `
        -Headers $productWriteHeaders `
        -ContentType "application/json" `
        -Body $productBody `
        -WebSession $productSession `
        -UseBasicParsing `
        -TimeoutSec 10
    Assert-HttpStatus "Produto com Basic Auth e CSRF válido" 201 ([int] $createProductResponse.StatusCode)
    $createdProduct = $createProductResponse.Content | ConvertFrom-Json

    $getProductResponse = Invoke-WebRequest `
        -Uri "$($env:GATEWAY_BASE_URL)/api/products" `
        -Method Get `
        -Headers $headers `
        -UseBasicParsing `
        -TimeoutSec 10
    Assert-HttpStatus "Lista autenticada de produtos" 200 ([int] $getProductResponse.StatusCode)

    $deleteProductResponse = Invoke-WebRequest `
        -Uri "$($env:GATEWAY_BASE_URL)/api/products/$($createdProduct.id)" `
        -Method Delete `
        -Headers $productWriteHeaders `
        -WebSession $productSession `
        -UseBasicParsing `
        -TimeoutSec 10
    Assert-HttpStatus "Delete autorizado de produto" 204 ([int] $deleteProductResponse.StatusCode)

    $userSession = New-Object Microsoft.PowerShell.Commands.WebRequestSession
    $userCsrfResponse = Invoke-WebRequest `
        -Uri "$($env:GATEWAY_BASE_URL)/api/csrf" `
        -Method Get `
        -Headers $headers `
        -WebSession $userSession `
        -UseBasicParsing `
        -TimeoutSec 10
    $userCsrf = $userCsrfResponse.Content | ConvertFrom-Json
    $email = "persistence-$([Guid]::NewGuid().ToString('N'))@example.test"
    $userBody = @{
        name = "Integration persistence test"
        email = $email
    } | ConvertTo-Json

    $createUserResponse = Invoke-WebRequest `
        -Uri "$($env:GATEWAY_BASE_URL)/api/users" `
        -Method Post `
        -Headers @{
            Authorization = $authHeader
            $userCsrf.headerName = $userCsrf.token
        } `
        -ContentType "application/json" `
        -Body $userBody `
        -WebSession $userSession `
        -UseBasicParsing `
        -TimeoutSec 10
    $createdUser = $createUserResponse.Content | ConvertFrom-Json

    if ($createUserResponse.StatusCode -ne 201 -or `
        $null -eq $createdUser.id -or `
        [long]$createdUser.id -le 0) {
        throw "Não foi possível criar o usuário para verificar persistência."
    }

    # Recria a stack para garantir que o usuário de teste persista corretamente
    & docker compose @composeArgs down --remove-orphans
    if ($LASTEXITCODE -ne 0) {
        throw "Não foi possível derrubar a stack antes do teste de persistência."
    }

    Push-Location $repoRoot

    $composeAttempted = $true
    & docker compose @composeArgs up --build --detach
    if ($LASTEXITCODE -ne 0) {
        throw "docker compose up falhou com código $LASTEXITCODE."
    }

    $deadline = [DateTime]::UtcNow.AddSeconds(90)
    $userReady = $false
    $lastUserReadinessError = "nenhuma resposta HTTP 200 recebida"

    while ([DateTime]::UtcNow -lt $deadline) {
        try {
            $response = Invoke-WebRequest `
                -Uri "$($env:GATEWAY_BASE_URL)/api/users/$($createdUser.id)" `
                -Method Get `
                -Headers $headers `
                -UseBasicParsing `
                -TimeoutSec 3

            if ($response.StatusCode -eq 200) {
                $userReady = $true
                break
            }

            $lastUserReadinessError = "resposta HTTP $($response.StatusCode)"
        }
        catch {
            $lastUserReadinessError = $_.Exception.Message
        }

        Start-Sleep -Seconds 2
    }

    if (-not $userReady) {
        throw "User Service não ficou pronto em 90 segundos. Último erro: $lastUserReadinessError"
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

    Push-Location (Join-Path $repoRoot "api-gateway")
    try {
        & .\mvnw.cmd test
        $exitCode = $LASTEXITCODE
    }
    finally {
        Pop-Location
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