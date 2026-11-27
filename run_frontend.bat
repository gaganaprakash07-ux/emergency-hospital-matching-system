@echo off
echo ===================================================
echo Starting CareRoute Frontend (React / Vite)
echo URL: http://localhost:5173
echo ===================================================
set "PATH=%LOCALAPPDATA%\Programs\node;%PATH%"
cd /d "%~dp0frontend"
call npm run dev
pause
