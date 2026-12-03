
@echo off
setlocal
cd /d "%~dp0"

echo ======================================================================
echo  TEVTA Skill-to-Industry Demand Matching System
echo ======================================================================
echo.

echo [INFO] Checking and launching application...

call mvn clean compile exec:java

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [ERROR] Application failed to launch.
)

echo.
pause
endlocal
