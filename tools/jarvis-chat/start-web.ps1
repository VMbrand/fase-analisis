param(
    [int]$Port = 8090
)

$Root = Split-Path -Parent $MyInvocation.MyCommand.Path
$WebRoot = Join-Path $Root "web"

Write-Host "Starting JARVIS Chat Web on http://localhost:$Port"
$Arguments = "-m http.server $Port -d `"$WebRoot`""
Start-Process -WindowStyle Hidden -FilePath python -ArgumentList $Arguments

Start-Sleep -Seconds 1
Write-Host "Open: http://localhost:$Port"
