@echo off
echo Cleaning and rebuilding Typing Test app...
rd /s /q Typingtest\bin >nul 2>&1
mkdir Typingtest\bin
echo Compiling...
Typingtest\run.bat
echo Done! Check for JavaFX window or alerts.
pause

