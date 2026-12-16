@echo off
setlocal EnableExtensions
set "GRADLE_VERSION=8.7"
set "GRADLE_BASE=%USERPROFILE%\.gradle\webpresenter-wrapper"
set "GRADLE_HOME_LOCAL=%GRADLE_BASE%\gradle-%GRADLE_VERSION%"
set "GRADLE_EXE=%GRADLE_HOME_LOCAL%\bin\gradle.bat"
if not exist "%GRADLE_EXE%" (
  echo Menyiapkan Gradle %GRADLE_VERSION%...
  if not exist "%GRADLE_BASE%" mkdir "%GRADLE_BASE%"
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; $zip=Join-Path $env:TEMP 'gradle-%GRADLE_VERSION%-bin.zip'; Invoke-WebRequest -Uri 'https://services.gradle.org/distributions/gradle-%GRADLE_VERSION%-bin.zip' -OutFile $zip; Expand-Archive -Path $zip -DestinationPath '%GRADLE_BASE%' -Force"
  if errorlevel 1 exit /b 1
)
call "%GRADLE_EXE%" %*
exit /b %errorlevel%
