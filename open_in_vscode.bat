@echo off
echo Opening CareRoute Project in Visual Studio Code...
start "" "%LOCALAPPDATA%\Programs\Microsoft VS Code\Code.exe" "%~dp0"
if errorlevel 1 (
    start "" code "%~dp0"
)
exit
