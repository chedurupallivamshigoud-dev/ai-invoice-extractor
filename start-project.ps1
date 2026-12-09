
# Configure Java 25
$env:JAVA_HOME = "C:\Program Files\Java\jdk-25.0.4.1"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"

# Always run from this script's project folder
Set-Location $PSScriptRoot

Write-Host "==================================" -ForegroundColor Cyan
Write-Host " Starting Invoice Verifier" -ForegroundColor Green
Write-Host "==================================" -ForegroundColor Cyan

# Check required project files
if (!(Test-Path ".\pom.xml") -or !(Test-Path ".\mvnw.cmd")) {
    Write-Host "Project files missing! Check pom.xml and mvnw.cmd." -ForegroundColor Red
    exit 1
}

Write-Host "Java version:"
java -version

# Securely request MySQL password
$securePassword = Read-Host "Enter your MySQL root password" -AsSecureString
$bstr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($securePassword)

try {
    $env:DB_PASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($bstr)

    Write-Host "`nStarting Spring Boot application..." -ForegroundColor Green
    & .\mvnw.cmd spring-boot:run

    if ($LASTEXITCODE -ne 0) {
        Write-Host "Application startup failed!" -ForegroundColor Red
    }
}
finally {
    [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($bstr)
    Remove-Item Env:DB_PASSWORD -ErrorAction SilentlyContinue
}
