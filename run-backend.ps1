$envFile = Join-Path $PSScriptRoot '.env'
if (Test-Path -LiteralPath $envFile) {
  Get-Content -LiteralPath $envFile | ForEach-Object {
    if ($_ -match '^\s*([^#=\s]+)\s*=\s*(.*)\s*$') {
      [Environment]::SetEnvironmentVariable($Matches[1], $Matches[2], 'Process')
    }
  }
}

Push-Location (Join-Path $PSScriptRoot 'backend')
try {
  & .\mvnw.cmd spring-boot:run
  exit $LASTEXITCODE
}
finally {
  Pop-Location
}
