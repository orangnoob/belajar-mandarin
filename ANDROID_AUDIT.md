# Android Port Audit — Belajar Mandarin

Date: 2026-12-31
Source: `Mandarin.html` on `main`
Reference project: `orangnoob/keeplife-android`

## Source inventory

- The repository currently contains one application source file: `Mandarin.html` (264,489 characters at audit time).
- HTML, CSS, application JavaScript, learning data, and UI are bundled in that single document.
- External runtime dependencies:
  - Hanzi Writer 3.5 from jsDelivr.
  - Google Fonts: DM Sans, Manrope, Noto Sans SC, Noto Serif SC.
- The page uses browser storage for learner state and progress.
- No Service Worker or IndexedDB implementation was found.
- Audio features use browser audio APIs and speech synthesis.
- A file input is used for importing progress; export actions include CSV and progress export.
- The interface includes home/dashboard, HSK/TOCFL learning content, vocabulary, flashcards, practice, timed exams, review/statistics, tone practice, and Hanzi stroke-order/drawing tools.

## Android compatibility requirements

The Android app will package the original HTML as a local WebView asset rather than reimplementing its UI. This preserves the source as the single feature implementation.

The native WebView host must support:
- JavaScript and DOM storage (including localStorage).
- Internet access for the existing font and Hanzi Writer dependencies.
- Browser audio and speech synthesis.
- HTML file selection for progress import.
- Download/export flows for CSV and progress files.
- Android back navigation without unexpectedly exiting an active lesson or exam.
- State persistence across activity recreation and app restarts.

## Risks requiring device validation

1. Blob/object-URL exports may not be handled by the standard WebView download listener; export behavior must be tested and a native bridge added if required.
2. Speech synthesis and Web Audio behavior depends on the installed Android System WebView and device TTS engine.
3. Hanzi Writer requires network access for its script and stroke data unless those assets are later bundled locally.
4. Browser localStorage is persistent but is not a substitute for a user-controlled backup.
5. File chooser, download, and Android back behavior need real-device tests.

## Preservation rule

Do not delete or rewrite `Mandarin.html` during the port. The Android asset must be an exact copy of the source file. Any Android-specific compatibility work belongs in the native host or a separate, explicitly documented adapter.

## Android implementation plan

- Create a standalone Gradle Kotlin project under `android/`.
- Package the original source at `android/app/src/main/assets/index.html`.
- Host it in a configured Android WebView.
- Add app identity, adaptive launcher icon, splash-screen theme, and manifest configuration.
- Add CI that runs for changes under `android/**` and the workflow file.
- Build APKs on CI and publish a versioned GitHub Release with the APK attached after successful pushes to `main`.
- Keep pull-request builds as validation artifacts; do not publish releases from pull requests.

## Reference conventions

Use JDK 17, Gradle 8.9, GitHub Actions checkout/setup-java/setup-gradle conventions, APK verification, SHA-256 output, and GitHub Releases distribution modeled after `orangnoob/keeplife-android`.
