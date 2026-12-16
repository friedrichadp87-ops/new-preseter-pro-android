# WebPresenter Pro Android

Android Studio project for running WebPresenter Pro in a native Android WebView.

## Main files

- `app/src/main/java/id/webpresenterpro/android/MainActivity.java` — WebView host, file picker, popup windows, and camera/microphone permission handling.
- `app/src/main/AndroidManifest.xml` — Android permissions and app declaration.
- `app/src/main/res/` — native icon and app theme.
- `app/build.gradle`, `build.gradle`, `settings.gradle` — Android and Gradle configuration.
- `.github/workflows/build-android.yml` — GitHub Actions workflow for creating a debug APK.

## Web application connection

The app opens the live WebPresenter Pro deployment at `https://presenterpro.netlify.app/`. The web site stays hosted by Netlify; the Android app acts as a native WebView container. Internet access is required for the web app, Firebase, and remote/cloud features.

The web project and Android host project are separate repositories. Changes to the live web project are available in the Android app after Netlify deploys them.

## Build configuration

- Application ID: `id.webpresenterpro.android`
- Minimum SDK: 22
- Compile SDK: 35
- Target SDK: 34
- Android Gradle Plugin: 8.6.1
- Gradle: 8.7
- Java: 17

## Build a debug APK with GitHub Actions

1. Open the **Actions** tab.
2. Select **Build Android APK**.
3. Choose **Run workflow** on branch `main`.
4. After the run finishes successfully, open the run and download the `WebPresenterPro-Android-debug-APK` artifact.

The output is a debug APK for testing, not a signed Play Store release.

## Local Windows build

Install Android Studio, Java 17, and Android SDK Platform 35. Run `build-apk.bat` from the project directory. The included Gradle bootstrap script downloads Gradle 8.7 if it is not already cached.

## Excluded files

Machine-specific IDE settings, Gradle caches, local SDK paths, and generated build output are excluded from the repository.

## Verification

The source and GitHub Actions workflow are committed here. A real Android SDK build and physical-device test still need to be performed.
