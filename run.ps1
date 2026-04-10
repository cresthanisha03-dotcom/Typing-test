$projectRoot = Join-Path $PSScriptRoot "Typingtest"

if (-not (Test-Path $projectRoot)) {
    throw "Project folder not found at $projectRoot"
}

powershell -ExecutionPolicy Bypass -File (Join-Path $projectRoot "run.ps1")
