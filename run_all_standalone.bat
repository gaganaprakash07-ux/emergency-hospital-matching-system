@echo off
echo ===================================================
echo Launching CareRoute (Fail-Proof Standalone Mode)
echo Perfect for Teacher Demos & Offline Testing
echo ===================================================
set "PATH=%LOCALAPPDATA%\Programs\node;%PATH%"

start "CareRoute AI Service (:8000)" cmd /k "cd /d ""%~dp0ai-service"" && if exist venv\Scripts\activate.bat (call venv\Scripts\activate.bat) && python -m uvicorn main:app --host 0.0.0.0 --port 8000 --reload"
timeout /t 3 /nobreak >nul
start "CareRoute Backend (:8080)" cmd /k "cd /d ""%~dp0careroute-main"" && call mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=h2"
timeout /t 5 /nobreak >nul
start "CareRoute Frontend (:5173)" cmd /k "set ""PATH=%LOCALAPPDATA%\Programs\node;%%PATH%%"" && cd /d ""%~dp0frontend"" && call npm run dev"
echo ===================================================
echo All services launched in Standalone Demo Mode!
echo Open http://localhost:5173 in your browser.
echo ===================================================
