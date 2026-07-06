param(
    [int]$Port = 8080
)

$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
$listener = Get-NetTCPConnection -LocalPort $Port -State Listen -ErrorAction SilentlyContinue

if ($listener) {
    Write-Error "Port $Port is already in use by PID $($listener.OwningProcess). Stop that process or choose another port."
}

$env:SERVER_PORT = "$Port"
Set-Location $root
mvn spring-boot:run
