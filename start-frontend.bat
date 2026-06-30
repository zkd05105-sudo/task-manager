@echo off
setlocal EnableExtensions EnableDelayedExpansion
title Task Manager - Frontend

set "ROOT=%~dp0"
set "FRONTEND_DIR=%ROOT%frontend"

echo.
echo ==========================================
echo  Task Manager - Frontend Startup
echo ==========================================
echo.

:: Detect if running from inside a ZIP (not extracted)
echo %ROOT% | findstr /i "Temp winzip Temp\\ winzip\\ AppData" >nul
if %errorlevel%==0 (
  echo [ERROR] Please EXTRACT the ZIP file first, then run this script.
  echo         Do NOT double-click from inside the ZIP archive.
  echo.
  echo Current: %ROOT%
  pause
  exit /b 1
)

if not exist "%FRONTEND_DIR%\package.json" (
  echo [ERROR] frontend\package.json not found.
  echo Make sure this script is in the project root directory.
  echo Make sure the ZIP has been fully extracted.
  echo Current: %ROOT%
  pause
  exit /b 1
)

call :find_npm
if not defined NPM_CMD (
  echo [ERROR] Node.js / npm not found.
  echo.
  echo Fix options:
  echo  1. Install Node.js 18+ and add to PATH
  echo  2. Place portable Node at: .runtime\node\npm.cmd
  echo  3. Place portable Node at: tools\node\npm.cmd
  pause
  exit /b 1
)

echo [INFO] npm: %NPM_CMD%
for %%N in ("%NPM_CMD%") do set "NODE_BIN=%%~dpN"
set "PATH=!NODE_BIN!;%PATH%"
echo.
echo [NOTE] Please start backend first: start-backend.bat
echo        Make sure http://localhost:8080 is accessible.
echo.

pushd "%FRONTEND_DIR%"

if not exist "node_modules" (
  echo [INFO] node_modules not found. Installing dependencies...
  call "%NPM_CMD%" install
  if errorlevel 1 (
    popd
    echo [ERROR] npm install failed.
    echo.
    echo If this machine has no internet, run the following on a dev machine first:
    echo   cd frontend
    echo   npm install
    echo Then copy the node_modules folder together with the project.
    pause
    exit /b 1
  )
)

echo.
echo [INFO] Frontend will start on: http://localhost:5173
echo [INFO] Vite proxy /api -^> http://localhost:8080
echo.
echo Close this window to stop the frontend.
echo.

call "%NPM_CMD%" run dev -- --host 0.0.0.0
set "EXIT_CODE=%ERRORLEVEL%"
popd

echo.
echo [INFO] Frontend stopped (exit code: %EXIT_CODE%)
pause
exit /b %EXIT_CODE%

:find_npm
set "NPM_CMD="
for %%P in (
  "%ROOT%.runtime\node\npm.cmd"
  "%ROOT%tools\node\npm.cmd"
  "%ROOT%node\npm.cmd"
  "%ProgramFiles%\nodejs\npm.cmd"
  "%ProgramFiles(x86)%\nodejs\npm.cmd"
) do (
  if exist "%%~P" (
    set "NPM_CMD=%%~P"
    goto :eof
  )
)
for /f "delims=" %%P in ('where npm.cmd 2^>nul') do (
  set "NPM_CMD=%%~P"
  goto :eof
)
goto :eof
