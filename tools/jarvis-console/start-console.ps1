param(
    [int]$Port = 8091
)

$Root = Split-Path -Parent $MyInvocation.MyCommand.Path
$Arguments = "-m http.server $Port -d `"$Root`""

Write-Host "Starting JARVIS Console on http://localhost:$Port"
Start-Process -WindowStyle Hidden -FilePath python -ArgumentList $Arguments

Start-Sleep -Seconds 1
Write-Host "Open: http://localhost:$Port"
