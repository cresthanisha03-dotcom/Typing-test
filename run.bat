@echo off
setlocal

set "PROJECT_ROOT=%~dp0Typingtest"

if not exist "%PROJECT_ROOT%" (
    echo Project folder not found at "%PROJECT_ROOT%"
    exit /b 1
)

powershell -ExecutionPolicy Bypass -File "%PROJECT_ROOT%\run.ps1"
exit /b %errorlevel%
