# Notedpad

[![Kotlin](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Compose%20BOM-2026.12.00-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Android](https://img.shields.io/badge/Android-API%2026--37-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)

Android note-taking app written in Kotlin and Jetpack Compose, modeled after Apple Notes with translucent glass controls and spring motion.

## Features

- Nested folders, rule-based smart folders (tags, pinned, locked, checklists, attachments), and a tag browser.
- Block-based editor with checklists, tables (add/remove rows and columns, convert between tables and `|` or tab-separated text), photo attachments, voice memos (`RECORD_AUDIO`, stored locally as `.m4a`), paper styles (`Blank`, `Lines`, `Grid`), in-note search, and undo/redo.
- Inline sketches with pen, highlighter, eraser, custom color picker, undo/redo across strokes and erases, straight-line snapping, and pinch zoom up to 3x.
- Camera document capture through the system camera and `FileProvider`, with a contrast filter applied when saving (no OCR yet).
- Android share target (`ACTION_SEND` for plain text and images), launcher shortcuts (`New Note` and `Search`), and a resizable home screen widget showing up to 4 pinned or recent notes.
- Passcode and biometric note lock (`USE_BIOMETRIC`). Locked notes re-lock when the app moves to the background, five failed PIN guesses trigger a 30-second cooldown, and `android:allowBackup="false"` keeps notes and lock preferences out of Android backups.
- Recently Deleted keeps removed notes for 30 days, with a slide-to-confirm empty trash bar and undo toasts. Unreferenced photo and audio files are removed on permanent delete, empty trash, and expired startup cleanup.
- Search with filter droplets (`All`, `Pinned`, `Checklists`) that appear when the search field is empty and collapse while typing.
- List and gallery views sorted by date edited, date created, or title.
- Light, OLED dark (`#000000`), and system reduced-motion support.

## Stack

| Layer | Choice |
| --- | --- |
| Language | Kotlin `2.5.0` (JVM 17) |
| UI | Jetpack Compose (BOM `2026.12.00`) |
| Android | AGP `9.5.3`, `compileSdk 37.1`, `minSdk 26`, `targetSdk 37` |
| Glass and motion | `io.github.kyant0:backdrop:2.0.1`, AGSL rim shader (API 33+) |
| Architecture | Single-module MVVM (`ViewModel`, `StateFlow`, Navigation Compose `2.9.5`) |
| Storage | Local SQLite, `kotlinx.serialization-json 1.11.0` |
| Tests | JUnit `4.13.2`, `kotlinx-coroutines-test 1.10.2` |

## Structure

```text
app/src/main/kotlin/com/notedpad/app/
├── MainActivity.kt
├── data/
│   ├── local/        # SQLite database
│   ├── model/        # Notes, folders, blocks, smart-folder rules
│   ├── repository/   # NotesRepository and search filters
│   └── security/     # NoteLockManager and passcode storage
└── ui/
    ├── NotedpadApp.kt
    ├── components/   # Glass primitives, specular rim, launch transition, dialogs
    ├── editor/       # Editor screen, formatting sheet, audio/sketch/table blocks, find bar
    ├── folders/      # Folders screen, smart-folder dialog, tag browser
    ├── lock/         # PIN and biometric unlock sheets
    ├── notes/        # Notes list/gallery, batch selection, trash
    ├── theme/        # Theme colors, typography, vector icons
    └── widget/       # Home screen AppWidgetProvider
```

See [docs/architecture.md](docs/architecture.md) for how state, storage writes, and navigation fit together.

## Glass rendering and compatibility

Floating controls use `kyant0:backdrop:2.0.1` for blur and refraction on Android 12+ (API 31+). On Android 13+ (API 33+), an AGSL rim shader shifts the edge highlight as you tilt the device, pausing when the app stops or reduced motion is on. Older Android versions fall back to a static gradient rim and higher surface opacity.

## Build and test

Requires JDK 17 and Android SDK 37.1.

```bash
git clone https://github.com/Achmadh7/Notes.git
cd Notes

# Linux / macOS
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest

# Windows (PowerShell)
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest
```

Two helper scripts sit at the repo root for Windows: `build_debug.bat` and `build_release.bat`. Release builds turn on R8 code and resource shrinking with rules in `app/proguard-rules.pro`.

Unit tests cover note features, repository persistence, note locking, and the editor engine under `app/src/test/kotlin/com/notedpad/app/`.

## Credits

- Backdrop blur and refraction: [AndroidLiquidGlass / `kyant0:backdrop`](https://github.com/Kyant0/AndroidLiquidGlass)
- SDF ambient specular shader math adapted (MIT) from [styropyr0/PrismalAGSL](https://github.com/styropyr0/PrismalAGSL)
- Device-tilt light listener adapted (Apache-2.0) from [suqi8/coui](https://github.com/suqi8/coui)
- Interaction patterns referenced from Apple Liquid Glass (WWDC25) and [liquidglass.onemorethink.dev](https://liquidglass.onemorethink.dev)
