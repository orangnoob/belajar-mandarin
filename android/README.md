# Belajar Mandarin Android

Android host for the original `Mandarin.html` learning application.

## Architecture

The original website is packaged unchanged in `app/src/main/assets/index.html` and rendered locally in Android WebView. Kotlin provides Android integration for file import, export/downloads, splash screen, launcher icon, and system back navigation.

## Build

Requirements: JDK 17, Android SDK 35, Gradle 8.9.

From this directory:

```bash
gradle --no-daemon assembleDebug
gradle --no-daemon assembleRelease
```

The CI workflow installs Gradle 8.9 and builds the release APK.

## Data and compatibility

Learner progress remains in WebView localStorage under the existing `lingua_v3` key. Do not clear WebView data during upgrades. Progress export/import is still handled by the original website; the native bridge routes Blob-based CSV/JSON exports to the Android Downloads collection.

Hanzi Writer and Google Fonts remain remote dependencies, as in the website. Network access is required for those external resources. Core HTML, CSS, learning content, and application JavaScript are bundled locally.

## Release signing

CI preview APKs use the standard debug signing key, following the current KeepLife CI pattern. This is suitable for testing, not Play Store production. Before public production distribution, configure a persistent private release keystore in GitHub Actions Secrets.
