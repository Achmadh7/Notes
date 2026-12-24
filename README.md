# Notes

[![Kotlin](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Compose%20BOM-2026.12.00-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Android](https://img.shields.io/badge/Android-API%2026--37-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)

Offline Android notes app written in Kotlin and Jetpack Compose. Its UI system adapts [`ktiays/UiUi`](https://github.com/ktiays/UiUi) (`SystemColors`, `GlassMaterialProvider`, `LiquidLensView`, `ScrollEdgeEffect`, `SwitchModernVisualElement`, and `FlexInteraction`) over [backdrop](https://github.com/Kyant0/AndroidLiquidGlass)'s offscreen layer capture, keeping the light gray (`#F2F2F7`), OLED black (`#000000`), and gold (`#E0A500` / `#FFD60A`) palette.

## Features

- Nested folders, manual folder reordering in Edit mode, rule-based smart folders (tags, pinned, locked, checklists, attachments), and a tag browser.
- Block-based editor with collapsible headings, body and monospaced text, bulleted, dashed, and numbered lists, block quotes, up to 4 indentation levels, checklists (with Uncheck All, Delete Checked, and auto-sort), `[[note links]]`, inline math evaluation, and clickable web links.
- Tables (add or remove rows and columns, convert between tables and `|` or tab-separated text), photo attachments, and paper styles (`Blank`, `Lines`, `Grid`).
- Inline sketches with pen, highlighter, eraser, custom color picker, undo and redo across strokes and erases, straight-line snapping, and pinch zoom up to 3x.
- Voice memos (`RECORD_AUDIO`, stored locally as `.m4a`) with live amplitude bars, optional live transcription via Android `SpeechRecognizer`, and editable transcripts.
- Camera document capture through the system camera and `FileProvider`, with a preview dialog supporting `Document`, `B&W`, and `Original` filter modes plus 90-degree rotation (no OCR yet).
- Find and replace inside notes, multi-page A4 PDF export (`PdfDocument` + `FileProvider`), system print (`PrintManager`), Markdown sharing, and `Show in Folder` from the editor.
- Recent Notes cards and an Attachment Browser (`All`, `Photos`, `Sketches`, `Audio`) that hides items inside locked notes until unlocked.
- App Settings dialog for default sort order, default paper style, auto-sorting checked items, date grouping, and clearing the passcode.
- Android share target (`ACTION_SEND` for plain text and images), launcher shortcuts (`New Note` and `Search`), and a resizable home screen widget showing up to 4 pinned or recent notes.
- Passcode and biometric note lock (`USE_BIOMETRIC`). Locked notes re-lock when the app moves to the background, five failed PIN guesses trigger a 30-second cooldown, and `android:allowBackup="false"` keeps notes and lock preferences out of Android backups.
- Recently Deleted keeps removed notes for 30 days, with a slide-to-confirm empty trash bar and undo toasts. Unreferenced photo, audio, camera scan, and PDF export files are cleaned up on permanent delete, trash empty, or expiry.
- Search with filter droplets (`All`, `Pinned`, `Checklists`) that appear when the field is empty and collapse while typing.
- List and gallery views sorted by date edited, date created, or title, with optional date bucket grouping.
- Pure [`ktiays/UiUi`](https://github.com/ktiays/UiUi) controls and surfaces: `63x28dp` pill switches (`37x24dp` opaque white knob lifting into `LiquidLens` glass on press or drag), `LiquidLens` segmented controls and sliders with `Animatable` GPU physics, `40dp` top bar pills, `48dp` floating bottom docks, and gradient `ScrollEdgeEffect` pockets under top and bottom bars.
- Light (`#F2F2F7` canvas, `#FFFFFF` cards), OLED dark (`#000000` canvas, `#1C1C1E` cards), gold (`#E0A500` / `#FFD60A`) accent, and system reduced-motion support.

## Stack

| Layer | Choice |
| --- | --- |
| Language | Kotlin `2.5.0` (JVM 17) |
| UI | Jetpack Compose (BOM `2026.12.00`) |
| Android | AGP `9.5.3`, `compileSdk 37.2`, `minSdk 26`, `targetSdk 37` |
| Theme & Glass | Pure [`ktiays/UiUi`](https://github.com/ktiays/UiUi) design & physics over [`io.github.kyant0:backdrop:2.0.2`](https://github.com/Kyant0/AndroidLiquidGlass) + `Kyant0/Shapes` |
| Architecture | Single-module MVVM (`ViewModel`, `StateFlow`, Navigation Compose `2.9.5`) |
| Storage | Local SQLite (v5), `SharedPreferences`, `kotlinx.serialization-json 1.11.0` |
| Tests | JUnit `4.13.2`, `kotlinx-coroutines-test 1.10.2` |

## Structure

```text
app/src/main/kotlin/com/notedpad/app/
├── MainActivity.kt
├── data/
│   ├── local/        # SQLite database and app preferences
│   ├── model/        # Notes, folders, blocks, smart-folder rules, math and link parsers
│   ├── repository/   # NotesRepository, attachment index, and search filters
│   └── security/   # NoteLockManager and passcode storage
└── ui/
    ├── NotedpadApp.kt
    ├── components/   # UiUiSurface (GlassMaterialProvider + ScrollEdgeEffect), UiUiControls, UiUiOverlays, date formatting
    ├── editor/       # Editor screen, formatting sheet, PDF/print exporter, audio/sketch/scan/table blocks, find and replace bar
    ├── folders/      # Folders screen, attachment browser, settings dialog, smart-folder dialog, tag browser
    ├── lock/         # PIN and biometric unlock sheets
    ├── notes/        # Notes list/gallery, batch selection, trash
    ├── theme/        # UiUiTheme (SystemColors + gold primary + Kyant G2 shapes), UiUiMotion (UiUi springs), vector icons
    └── widget/       # Home screen AppWidgetProvider
```

See [docs/architecture.md](docs/architecture.md) for how state, storage writes, and navigation fit together.

## Build and test

Requires JDK 17 and Android SDK 37.2.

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

On Windows, `build_debug.bat` and `build_release.bat` wrap the debug and release Gradle tasks. Release builds enable R8 code and resource shrinking with rules in `app/proguard-rules.pro`.

Unit tests under `app/src/test/kotlin/com/notedpad/app/` cover the editor engine, repository persistence, note locking, smart-folder rules, and math and link helpers.

## Credits

- Created by [Achmadh7](https://github.com/Achmadh7/Notes).
- Visual system, `SystemColors`, `GlassMaterialProvider` recipes (`Regular`, `Clear`, `LiquidLens`, `Frosted`, `Tinted`), `63x28dp` switch proportions, `ScrollEdgeEffect` pocket mask, `FlexInteraction`, and `Spring::fromResponse` physics come from [UiUi](https://github.com/ktiays/UiUi) by [ktiays](https://github.com/ktiays).
- Underlying Android offscreen backdrop capture, AGSL `RuntimeShader` refraction, GPU `layerBlock` press/drag physics, and G2 continuous shapes use [AndroidLiquidGlass (`backdrop`)](https://github.com/Kyant0/AndroidLiquidGlass) and [Shapes](https://github.com/Kyant0/Shapes) by [Kyant0](https://github.com/Kyant0).
- Built with [Kotlin](https://kotlinlang.org/), [Jetpack Compose](https://developer.android.com/compose), AndroidX (`core-ktx`, `activity-compose`, `lifecycle`, `navigation-compose`), [kotlinx.serialization](https://github.com/Kotlin/kotlinx.serialization), and [kotlinx.coroutines](https://github.com/Kotlin/kotlinx.coroutines), and tested with [JUnit 4](https://junit.org/junit4/).
