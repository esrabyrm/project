@echo off
setlocal
cd /d "%~dp0"

rem Build first if needed
if not exist "out\App.class" (
  call "%~dp0compile.bat" || exit /b 1
)

rem UTF-8 console for Windows
chcp 65001 >nul

echo [RUN]
java -Dfile.encoding=UTF-8 -cp "out;libs\gson-2.11.0.jar" App
