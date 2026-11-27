@echo off
echo ===================================================
echo Starting CareRoute AI Matching Engine (FastAPI)
echo URL: http://localhost:8000
echo ===================================================
cd /d "%~dp0ai-service"
if exist venv\Scripts\activate.bat (
    call venv\Scripts\activate.bat
)
python -m uvicorn main:app --host 0.0.0.0 --port 8000 --reload
pause
