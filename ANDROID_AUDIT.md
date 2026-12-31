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

## Detailed feature inventory from the original HTML

The original navigation contains seven primary sections:

1. **Beranda** — learner greeting/profile, daily learning time and goal, mastered vocabulary, completed units, practice accuracy, next lesson, quick actions, and focus timer.
2. **Jalur Belajar** — progressive HSK 1–6 curriculum; lesson vocabulary, grammar patterns, dialogue playback/role-play, and unit quizzes. Unit progression is gated by lesson completion.
3. **Kosakata** — vocabulary search across Hanzi, Pinyin, and Indonesian meaning; sorting; HSK/custom filters; new/learning/mastered status filters; hide-Pinyin mode; saved filter views; custom vocabulary CRUD; bulk selection/actions; CSV export; and flashcards.
4. **Latihan** — six modes: Hanzi-to-meaning, meaning-to-Hanzi, Pinyin/tone, listening, dictation, and sentence building. Supports HSK levels, custom words, question-count selection, feedback, hearts/combos, XP, and spaced review.
5. **Mock Test** — HSK 1–6 and TOCFL A–C; timed tests; listening with limited replay; question navigation; mark-for-review; writing/sentence-order sections where applicable; scoring, answer explanations, and test history.
6. **Pinyin & Nada** — four tones plus neutral tone, tone quiz, syllable/inital/final exploration, pronunciation playback, handwriting pad with grid/guide/undo/clear, and Hanzi Writer stroke-order animation and quiz.
7. **Statistik** — learning time, XP, streak, daily goal, mastered words, accuracy, 7-day activity chart, 84-day activity heatmap, skill-level accuracy, achievements, and exam history.

Other existing interactions include learner-name editing, global sound toggle, speech rate setting, keyboard shortcuts, dialogs/drawers, progress JSON export/import, and full progress reset. These remain in the original HTML asset and are not replaced by native screens.

## Android host implementation coverage

- WebView DOM storage is enabled so the existing `lingua_v3` localStorage record is retained.
- The original progress import input is connected to Android's document picker.
- The original CSV and JSON Blob downloads are intercepted and saved into Android Downloads through a narrow JavaScript bridge.
- External website navigation is opened outside the WebView so the native JavaScript bridge is not exposed to arbitrary remote pages.
- WebView pauses/resumes with the Activity lifecycle.
- System back closes an open modal/drawer, returns to the home section, or exits the app.

The build proves that the Android package compiles. It does not replace the remaining real-device functional checks listed under risks.
