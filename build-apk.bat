@echo off
setlocal EnableExtensions
cd /d "%~dp0"
if not defined ANDROID_HOME if defined ANDROID_SDK_ROOT set "ANDROID_HOME=%ANDROID_SDK_ROOT%"
if not defined ANDROID_HOME if exist "%LOCALAPPDATA%\Android\Sdk" set "ANDROID_HOME=%LOCALAPPDATA%\Android\Sdk"
if not defined ANDROID_HOME (
  echo Android SDK tidak ditemukan. Instal Android Studio dan Android SDK Platform 35 terlebih dahulu.
  exit /b 1
)
if not exist "%ANDROID_HOME%\platforms\android-35\android.jar" (
  echo Android SDK Platform 35 belum terpasang: %ANDROID_HOME%\platforms\android-35
  echo Buka Android Studio ^> Tools ^> SDK Manager, lalu instal Android 15 / API 35.
  exit /b 1
)
call gradlew.bat --no-daemon assembleDebug
if errorlevel 1 (
  echo Build gagal. Periksa pesan Gradle di atas.
  exit /b 1
)
if not exist output mkdir output
copy /Y "app\build\outputs\apk\debug\app-debug.apk" "output\WebPresenterPro-debug.apk" >nul
if errorlevel 1 (
  echo APK tidak ditemukan pada folder output Gradle.
  exit /b 1
)
echo.
echo BUILD BERHASIL: %CD%\output\WebPresenterPro-debug.apk
endlocal
