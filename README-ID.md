# WebPresenter Pro Android

Repositori ini berisi source proyek Android Studio untuk menjalankan WebPresenter Pro melalui Android WebView.

## File utama

- `app/src/main/java/id/webpresenterpro/android/MainActivity.java` — host WebView Android, pemilih file, popup, serta pengelolaan izin kamera dan mikrofon.
- `app/src/main/AndroidManifest.xml` — permission dan deklarasi aplikasi.
- `app/src/main/res/` — ikon dan tema aplikasi.
- `app/build.gradle`, `build.gradle`, `settings.gradle` — konfigurasi Android dan Gradle.
- `.github/workflows/build-android.yml` — workflow GitHub Actions untuk membuat APK debug.

## Koneksi ke WebPresenter Pro versi web

Aplikasi Android membuka website WebPresenter Pro yang aktif di `https://presenterpro.netlify.app/`. Website tetap di-host oleh Netlify, sedangkan aplikasi Android berfungsi sebagai wadah WebView native. Koneksi internet dibutuhkan untuk memuat website, Firebase, Remote, dan fitur cloud.

Repositori Android dan repositori WebPresenter Pro versi web merupakan dua proyek terpisah. Perubahan pada website akan tersedia di Android setelah Netlify menyelesaikan deployment.

## Konfigurasi build

- Application ID: `id.webpresenterpro.android`
- Minimum SDK: 22
- Compile SDK: 35
- Target SDK: 34
- Android Gradle Plugin: 8.6.1
- Gradle: 8.7
- Java: 17

## Membuat APK melalui GitHub Actions

1. Buka tab **Actions**.
2. Pilih workflow **Build Android APK**.
3. Pilih **Run workflow** dengan branch `main`.
4. Setelah proses selesai dan berhasil, buka detail run lalu unduh artifact `WebPresenterPro-Android-debug-APK`.

Hasilnya adalah APK debug untuk pengujian, bukan APK release bertanda tangan untuk Play Store.

## Build Windows

Instal Android Studio, Java 17, dan Android SDK Platform 35. Jalankan file `build-apk.bat` dari folder proyek. Script Gradle yang disertakan akan mengunduh Gradle 8.7 jika belum tersedia.

## File yang tidak disertakan

Pengaturan IDE lokal, cache Gradle, lokasi SDK khusus komputer, dan hasil build tidak dimasukkan ke repositori.

## Status

Source dan workflow GitHub Actions dimasukkan ke repositori. Build menggunakan Android SDK dan uji langsung pada perangkat masih perlu dilakukan.
