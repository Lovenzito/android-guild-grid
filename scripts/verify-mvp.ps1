[CmdletBinding()]
param(
    [switch]$Clean
)

Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $PSScriptRoot
$gradleWrapper = Join-Path $projectRoot "gradlew.bat"
$apkPath = Join-Path $projectRoot "app\build\outputs\apk\debug\app-debug.apk"

function Write-Step {
    param(
        [Parameter(Mandatory = $true)]
        [string]$Message
    )

    Write-Host ""
    Write-Host "==> $Message" -ForegroundColor Cyan
}

function Invoke-Gradle {
    param(
        [Parameter(Mandatory = $true)]
        [string[]]$Tasks
    )

    $arguments = @(
        $Tasks
        "--no-configuration-cache"
        "-Dorg.gradle.java.home=$env:JAVA_HOME"
    )

    & $gradleWrapper @arguments

    if ($LASTEXITCODE -ne 0) {
        throw "Gradle falhou ao executar: $($Tasks -join ' ')"
    }
}

Write-Step "Validando ambiente"

if ([string]::IsNullOrWhiteSpace($env:JAVA_HOME)) {
    throw "JAVA_HOME nao esta definido. Configure a variavel antes de executar este script."
}

$javaExecutable = Join-Path $env:JAVA_HOME "bin\java.exe"

if (-not (Test-Path $javaExecutable -PathType Leaf)) {
    throw "JAVA_HOME nao aponta para um JDK valido: $env:JAVA_HOME"
}

if (-not (Test-Path $gradleWrapper -PathType Leaf)) {
    throw "gradlew.bat nao foi encontrado em: $gradleWrapper"
}

Push-Location $projectRoot

try {
    Write-Host "Projeto: $projectRoot"
    Write-Host "JDK: $env:JAVA_HOME"

    if ($Clean) {
        Write-Step "Limpando artefatos anteriores"
        Invoke-Gradle -Tasks @("clean")
    }

    Write-Step "Executando testes unitarios do build debug"
    Invoke-Gradle -Tasks @("testDebugUnitTest")

    Write-Step "Gerando APK debug"
    Invoke-Gradle -Tasks @("assembleDebug")

    Write-Step "Validando APK gerado"

    if (-not (Test-Path $apkPath -PathType Leaf)) {
        throw "O build terminou, mas o APK nao foi encontrado em: $apkPath"
    }

    $apk = Get-Item $apkPath
    $hash = Get-FileHash $apkPath -Algorithm SHA256
    $sizeMb = [Math]::Round($apk.Length / 1MB, 2)

    Write-Host ""
    Write-Host "Verificacao do MVP concluida com sucesso." -ForegroundColor Green
    Write-Host "APK: $($apk.FullName)"
    Write-Host "Tamanho: $sizeMb MB"
    Write-Host "SHA-256: $($hash.Hash)"
}
finally {
    Pop-Location
}
