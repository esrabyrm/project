@echo off
setlocal
rem === Always run from this folder ===
cd /d "%~dp0"

rem Create build folder if missing
if not exist "out" mkdir out

echo [COMPILING] src\App.java -> out\
javac -encoding UTF-8 -cp "libs\gson-2.11.0.jar" -d out src\App.java
if errorlevel 1 (
  echo [BUILD FAILED]
  exit /b 1
)
echo [BUILD OK]
exit /b 0
