param(
    [int]$Port = 5173,
    [string]$BackendUrl = "http://localhost:8080"
)

$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
$frontend = Join-Path $root "frontend"

Set-Location $frontend

if (-not (Test-Path (Join-Path $frontend "node_modules"))) {
    npm install
}

$env:VITE_DEV_PORT = "$Port"
$env:VITE_BACKEND_URL = $BackendUrl
npm run dev -- --port $Port --host 0.0.0.0
