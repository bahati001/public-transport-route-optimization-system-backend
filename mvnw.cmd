@echo off
setlocal EnableExtensions
set "PROJECT_DIR=%~dp0"
set "MAVEN_VERSION=3.9.11"
set "MAVEN_HOME=%PROJECT_DIR%.tools\apache-maven-%MAVEN_VERSION%"
if exist "%MAVEN_HOME%\bin\mvn.cmd" goto run_maven

echo Maven %MAVEN_VERSION% was not found. Downloading it into .tools ...
if not exist "%PROJECT_DIR%.tools" mkdir "%PROJECT_DIR%.tools"
set "MAVEN_ZIP=%TEMP%\apache-maven-%MAVEN_VERSION%-bin.zip"
powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; $zip=$env:TEMP + '\apache-maven-%MAVEN_VERSION%-bin.zip'; if (!(Test-Path $zip)) { Invoke-WebRequest -UseBasicParsing 'https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/%MAVEN_VERSION%/apache-maven-%MAVEN_VERSION%-bin.zip' -OutFile $zip }; Expand-Archive -LiteralPath $zip -DestinationPath '%PROJECT_DIR%.tools' -Force"
if errorlevel 1 (
  echo Maven download failed. Check your internet connection and try again.
  exit /b 1
)

:run_maven
call "%MAVEN_HOME%\bin\mvn.cmd" %*
exit /b %ERRORLEVEL%
