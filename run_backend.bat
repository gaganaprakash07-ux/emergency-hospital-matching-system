@echo off
echo ===================================================
echo Starting CareRoute Backend Service (Spring Boot)
echo URL: http://localhost:8080
echo ===================================================
cd /d "%~dp0careroute-main"
call mvnw.cmd spring-boot:run
pause
