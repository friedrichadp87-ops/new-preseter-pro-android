# WebPresenter Pro Android

Project Android hasil ekstraksi dari arsip `WebPresenterPro-Android-Test.rar`.

Aplikasi ini adalah **host Android native berbasis WebView**, bukan shortcut Chrome dan bukan PWA. Source WebPresenter Pro yang dijalankan di dalam aplikasi disimpan pada:

`app/src/main/assets/www/index.html`

## Struktur utama

- `app/src/main/java/id/webpresenterpro/android/MainActivity.java` — host Android, WebView, file chooser, izin kamera/mikrofon, dan popup.
- `app/src/main/AndroidManifest.xml` — permission dan deklarasi aplikasi.
- `app/src/main/assets/www/index.html` — salinan web app yang tertanam di APK Android.
- `app/src/main/res/` — ikon dan tema aplikasi.
- `app/build.gradle`, `build.gradle`, `settings.gradle` — konfigurasi build.
- `gradle/`, `gradlew`, `gradlew.bat` — konfigurasi dan skrip Gradle Wrapper.
- `.github/workflows/build-android.yml` — workflow GitHub Actions dari arsip.

## Konfigurasi dari proyek sumber

- Android Gradle Plugin: 8.6.1
- Gradle yang ditargetkan: 8.7
- Java: 17
- compileSdk: 35
- targetSdk: 34
- minSdk: 22
- Application ID: `id.webpresenterpro.android`

Lihat [README-ID.md](README-ID.md) untuk petunjuk dan catatan uji yang disertakan bersama arsip.

## Penting: salinan web di Android

File `app/src/main/assets/www/index.html` adalah **snapshot tersendiri** yang dibundel ke aplikasi Android. Perubahan pada repositori web `new-preseter-pro` tidak otomatis masuk ke aplikasi Android. Saat fitur web diperbarui, aset Android perlu disinkronkan dan diuji sebelum APK dibangun ulang.

## Catatan ekstraksi

File sumber, konfigurasi, aset, dan workflow dipertahankan. Folder cache/build lokal (`.gradle/`, `.idea/`, `app/build/`) serta `local.properties` tidak diunggah karena bersifat sementara atau khusus komputer pembuat arsip.

Arsip sumber tidak menyertakan `gradle/wrapper/gradle-wrapper.jar`. Karena itu, skrip `gradlew` / `gradlew.bat` belum dapat dijalankan sebagai wrapper mandiri sampai file wrapper JAR dibuat ulang. Buka proyek lewat Android Studio dengan Gradle 8.7, atau buat ulang wrapper dari instalasi Gradle 8.7 menggunakan perintah:

```bash
gradle wrapper --gradle-version 8.7
```

Belum ada APK yang dipublikasikan dari commit ini; repositori ini berisi source proyek untuk dilanjutkan dan dibangun.
