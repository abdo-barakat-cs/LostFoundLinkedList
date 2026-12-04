@echo off
cd /d "%~dp0"
where mvn >nul 2>nul
if errorlevel 1 (
  echo Maven is required. Install Maven, then run this file again.
  pause
  exit /b 1
)
mvn clean package
if errorlevel 1 pause & exit /b 1
java -jar target\campus-lost-found-1.0.0.jar
pause
