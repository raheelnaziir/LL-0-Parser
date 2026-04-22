@echo off
REM ============================================================
REM  LR(0) Parser Simulator — Build & Run Script (Windows)
REM ============================================================

cd /d "%~dp0"

echo ==========================================
echo   LR(0) Parser Simulator
echo ==========================================

REM Check Java
java -version >nul 2>&1
if errorlevel 1 (
    echo ERROR: Java not found. Please install JDK 11 or later.
    echo Download from: https://adoptium.net
    pause
    exit /b 1
)

echo Java found: 
java -version 2>&1 | findstr /i "version"

REM Option 1: Run from prebuilt JAR
if exist "LR0ParserSimulator.jar" (
    echo Running from JAR...
    java -jar LR0ParserSimulator.jar
    exit /b 0
)

REM Option 2: Compile from source
echo Compiling from source...
if not exist "out" mkdir out

dir /s /b src\*.java > sources.txt
javac -d out @sources.txt
del sources.txt

if errorlevel 1 (
    echo ERROR: Compilation failed.
    pause
    exit /b 1
)

echo Compilation successful!
echo Launching application...
java -cp out lr0parser.Main
pause
