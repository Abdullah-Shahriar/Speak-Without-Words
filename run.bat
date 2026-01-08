@echo off
REM SDISS - Quick Start Script for Windows
REM Compiles and runs the SDISS project

echo.
echo ═══════════════════════════════════════════════════════════
echo    SDISS - Silent Distress ^& Intent Signaling System
echo ═══════════════════════════════════════════════════════════
echo.

REM Check if bin directory exists, create if not
if not exist "bin" (
    echo Creating bin directory...
    mkdir bin
)

echo Compiling Java source files...
javac -d bin src/sdiss/*.java src/sdiss/model/*.java src/sdiss/parser/*.java src/sdiss/evaluator/*.java src/sdiss/ui/*.java

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ❌ Compilation failed! Please check for errors.
    pause
    exit /b 1
)

echo ✓ Compilation successful!
echo.
echo Starting SWW...
echo TIP: Select option 2 to use keyboard input (press spacebar!)
echo ───────────────────────────────────────────────────────────
echo.

java -cp bin sdiss.Main

echo.
echo ═══════════════════════════════════════════════════════════
echo    Thanks for using SWW!
echo ═══════════════════════════════════════════════════════════
pause

