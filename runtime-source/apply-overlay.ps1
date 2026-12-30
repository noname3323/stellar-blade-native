$ErrorActionPreference = 'Stop'
$repoRoot = Split-Path -Parent $PSScriptRoot
$runtimeRoot = Join-Path $repoRoot 'runtime'
$overlayRoot = Join-Path $PSScriptRoot 'overlay'

if (-not (Test-Path -LiteralPath (Join-Path $runtimeRoot '.git'))) {
    throw 'Initialize the runtime submodule first: git submodule update --init --recursive'
}

Get-ChildItem -LiteralPath $overlayRoot -Recurse -File | ForEach-Object {
    $relative = [IO.Path]::GetRelativePath($overlayRoot, $_.FullName)
    $destination = Join-Path $runtimeRoot $relative
    New-Item -ItemType Directory -Force -Path (Split-Path -Parent $destination) | Out-Null
    Copy-Item -LiteralPath $_.FullName -Destination $destination -Force
}
Write-Host 'Native source overlay applied to the pinned runtime checkout.'
