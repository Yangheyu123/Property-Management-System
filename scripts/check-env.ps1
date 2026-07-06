$ErrorActionPreference = "Stop"

Write-Host "Checking Java..."
java -version

Write-Host "`nChecking Maven..."
mvn -version

Write-Host "`nChecking Node.js..."
node -v

Write-Host "`nChecking npm..."
npm -v

Write-Host "`nEnvironment check complete."
