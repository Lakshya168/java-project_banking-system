@echo off
setlocal

set "PROJECT_DIR=%~dp0"
cd /d "%PROJECT_DIR%"

set "WAR_NAME=java-bank-system.war"
set "WAR_PATH=target\%WAR_NAME%"

if not exist "pom.xml" (
  echo [ERROR] pom.xml not found in %CD%
  exit /b 1
)

where mvn >nul 2>&1
if errorlevel 1 (
  echo [ERROR] Maven is not installed or not in PATH.
  echo Install Maven, then run this script again.
  exit /b 1
)

if "%CATALINA_HOME%"=="" (
  for /d %%D in ("C:\apache-tomcat*") do (
    if exist "%%~fD\bin\catalina.bat" (
      set "CATALINA_HOME=%%~fD"
      goto :tomcat_found
    )
  )
)

:tomcat_found
if "%CATALINA_HOME%"=="" (
  echo [ERROR] Tomcat not found.
  echo Set CATALINA_HOME and re-run. Example:
  echo   set CATALINA_HOME=C:\apache-tomcat-10.1.30
  exit /b 1
)

if not exist "%CATALINA_HOME%\bin\catalina.bat" (
  echo [ERROR] Invalid CATALINA_HOME: %CATALINA_HOME%
  echo Missing file: %CATALINA_HOME%\bin\catalina.bat
  exit /b 1
)

echo [1/3] Building WAR with Maven...
call mvn clean package
if errorlevel 1 (
  echo [ERROR] Maven build failed.
  exit /b 1
)

if not exist "%WAR_PATH%" (
  echo [ERROR] WAR not found after build: %WAR_PATH%
  exit /b 1
)

echo [2/3] Deploying %WAR_NAME% to Tomcat webapps...
copy /Y "%WAR_PATH%" "%CATALINA_HOME%\webapps\%WAR_NAME%" >nul
if errorlevel 1 (
  echo [ERROR] Failed to copy WAR to %CATALINA_HOME%\webapps
  exit /b 1
)

echo [3/3] Starting Tomcat...
call "%CATALINA_HOME%\bin\catalina.bat" start
if errorlevel 1 (
  echo [ERROR] Failed to start Tomcat.
  exit /b 1
)

echo.
echo Done. Open:
echo   http://localhost:8080/java-bank-system/

endlocal
