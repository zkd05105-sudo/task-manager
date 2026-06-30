@echo off
setlocal EnableExtensions EnableDelayedExpansion
title Task Manager - Backend

set "ROOT=%~dp0"
set "BACKEND_DIR=%ROOT%backend"
set "JAR_FILE=%BACKEND_DIR%\target\task-manager-1.0.0.jar"

echo.
echo ==========================================
echo  Task Manager - Backend Startup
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

if not exist "%BACKEND_DIR%\pom.xml" (
  echo [ERROR] backend\pom.xml not found.
  echo Make sure this script is in the project root directory.
  echo Make sure the ZIP has been fully extracted.
  echo Current: %ROOT%
  pause
  exit /b 1
)

call :find_java
if not defined JAVA_EXE (
  echo [ERROR] Java 17+ not found.
  echo.
  echo Fix options:
  echo  1. Install JDK 17+ and add to PATH
  echo  2. Place portable JDK at: .runtime\jdk\bin\java.exe
  echo  3. Place portable JDK at: tools\jdk\bin\java.exe
  echo  4. Place portable JDK at: jdk\bin\java.exe
  pause
  exit /b 1
)

echo [INFO] Java: %JAVA_EXE%
for %%J in ("%JAVA_EXE%") do set "JAVA_BIN=%%~dpJ"
for %%J in ("!JAVA_BIN!..") do set "JAVA_HOME=%%~fJ"
set "PATH=!JAVA_BIN!;%PATH%"

if not exist "%JAR_FILE%" (
  echo [INFO] JAR not found. Attempting auto-build...
  call :find_maven
  if not defined MVN_CMD (
    echo [ERROR] Maven not found. Cannot auto-build.
    echo.
    echo Fix options:
    echo  1. Run: cd backend ^&^& mvn clean package -DskipTests
    echo  2. Install Maven and add to PATH
    echo  3. Place portable Maven at: tools\maven\bin\mvn.cmd
    echo  4. If mvnw.cmd exists in backend\, it will be used automatically
    pause
    exit /b 1
  )
  echo [INFO] Maven: %MVN_CMD%
  pushd "%BACKEND_DIR%"
  call "%MVN_CMD%" clean package -DskipTests
  if errorlevel 1 (
    popd
    echo [ERROR] Build failed. Check error messages above.
    pause
    exit /b 1
  )
  popd
)

if not exist "%JAR_FILE%" (
  echo [ERROR] JAR still not found after build: %JAR_FILE%
  pause
  exit /b 1
)

echo.
echo [INFO] Backend will start on: http://localhost:8080
echo [INFO] H2 Console: http://localhost:8080/h2-console
echo [INFO] Default accounts: mentor/123456  intern/123456
echo.
echo Close this window to stop the backend.
echo.

pushd "%BACKEND_DIR%"
"%JAVA_EXE%" -jar "%JAR_FILE%"
set "EXIT_CODE=%ERRORLEVEL%"
popd

echo.
echo [INFO] Backend stopped (exit code: %EXIT_CODE%)
pause
exit /b %EXIT_CODE%

:find_java
set "JAVA_EXE="
for %%P in (
  "%ROOT%.runtime\jdk\bin\java.exe"
  "%ROOT%.runtime\jre\bin\java.exe"
  "%ROOT%tools\jdk\bin\java.exe"
  "%ROOT%tools\jre\bin\java.exe"
  "%ROOT%jdk\bin\java.exe"
  "%ROOT%jre\bin\java.exe"
) do (
  if exist "%%~P" (
    set "JAVA_EXE=%%~P"
    goto :eof
  )
)
for /f "delims=" %%P in ('where java.exe 2^>nul') do (
  set "JAVA_EXE=%%~P"
  goto :eof
)
for /d %%D in (
  "%USERPROFILE%\.jdks\*"
  "%ProgramFiles%\Java\jdk*"
  "%ProgramFiles%\Eclipse Adoptium\jdk*"
  "%ProgramFiles%\Microsoft\jdk*"
  "%ProgramFiles%\Amazon Corretto\jdk*"
  "%ProgramFiles%\BellSoft\LibericaJDK*"
  "%LOCALAPPDATA%\Programs\Eclipse Adoptium\jdk*"
) do (
  if exist "%%~D\bin\java.exe" (
    set "JAVA_EXE=%%~D\bin\java.exe"
    goto :eof
  )
)
goto :eof

:find_maven
set "MVN_CMD="
for %%P in (
  "%BACKEND_DIR%\mvnw.cmd"
  "%ROOT%.runtime\maven\bin\mvn.cmd"
  "%ROOT%tools\maven\bin\mvn.cmd"
  "%ROOT%maven\bin\mvn.cmd"
) do (
  if exist "%%~P" (
    set "MVN_CMD=%%~P"
    goto :eof
  )
)
for /f "delims=" %%P in ('where mvn.cmd 2^>nul') do (
  set "MVN_CMD=%%~P"
  goto :eof
)
goto :eof
