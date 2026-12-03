@echo off
setlocal
cd /d "%~dp0"

echo ======================================================================
echo  Building TEVTA Skill-to-Industry Demand Matching System
echo ======================================================================
echo.

if exist ".tools\apache-maven-3.9.6\bin\mvn.cmd" (
    echo [INFO] Building with embedded Maven...
    call ".tools\apache-maven-3.9.6\bin\mvn.cmd" clean compile package -DskipTests
    goto :end
)

where mvn >nul 2>nul
if %ERRORLEVEL% EQU 0 (
    echo [INFO] Building with system Maven...
    call mvn clean compile package -DskipTests
    goto :end
)

echo [INFO] Maven not detected in PATH. Compiling directly with javac...
if not exist "target\classes" mkdir "target\classes"
javac -d "target\classes" -cp "lib\sqlite-jdbc-3.45.1.0.jar" src\main\java\*.java src\main\java\database\*.java src\main\java\model\*.java src\main\java\repository\*.java src\main\java\repository\sqlite\*.java src\main\java\strategy\*.java src\main\java\factory\*.java src\main\java\observer\*.java src\main\java\service\*.java src\main\java\ui\*.java

:end
echo.
echo [INFO] Build completed successfully.
endlocal
