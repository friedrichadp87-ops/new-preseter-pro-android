#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
if [[ -z "$SDK" || ! -f "$SDK/platforms/android-35/android.jar" ]]; then
  echo "Android SDK Platform 35 tidak ditemukan. Instal melalui Android Studio SDK Manager."
  exit 1
fi
./gradlew --no-daemon assembleDebug
mkdir -p output
cp app/build/outputs/apk/debug/app-debug.apk output/WebPresenterPro-debug.apk
echo "APK: $(pwd)/output/WebPresenterPro-debug.apk"
