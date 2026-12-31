# lingua. — Belajar Mandarin

Aplikasi belajar Mandarin dengan kurikulum HSK 1–6 dan TOCFL A–C.

## Website

Buka [Mandarin.html](Mandarin.html) untuk menggunakan versi website.

## Android

Project Kotlin Android berada di folder [android/](android/). Android app memuat HTML asli secara lokal melalui WebView; implementasi fitur website tidak ditulis ulang.

- Android host: Kotlin + WebView
- Min SDK: 23
- Compile/Target SDK: 35
- JDK: 17
- Gradle: 8.9

## Download APK

**Latest release:** [Belajar Mandarin Android — GitHub Releases](https://github.com/orangnoob/belajar-mandarin/releases/latest)

APK terbaru akan dilampirkan otomatis setelah build Android berhasil pada setiap push ke `main` yang mengubah `android/**`. Pull request menghasilkan APK sebagai Actions Artifact dan tidak menerbitkan release.

## Build lokal

Dari folder `android/`:

```bash
gradle --no-daemon assembleDebug
gradle --no-daemon assembleRelease
```

## Catatan

- Progres belajar website tetap disimpan pada WebView localStorage dengan key `lingua_v3`.
- Google Fonts dan Hanzi Writer masih memerlukan koneksi internet.
- APK CI saat ini menggunakan debug signing untuk pengujian sideload. Sebelum publikasi Play Store, siapkan release keystore privat dan simpan sebagai GitHub Actions Secrets.
- Uji perilaku audio/TTS, Hanzi Writer, impor/ekspor, dan navigasi pada perangkat Android nyata sebelum distribusi luas.
