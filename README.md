# Notedpad

[![Kotlin](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Compose%20BOM-2026.12.00-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Android](https://img.shields.io/badge/Android-minSdk%2026%20%7C%20targetSdk%2037-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Backdrop](https://img.shields.io/badge/kyant0%3Abackdrop-2.0.1-111111)](https://github.com/Kyant0/AndroidLiquidGlass)

A native Android note-taking application inspired by Apple Notes, built with **Kotlin**, **Jetpack Compose**, and a calibrated **Liquid Glass** interface featuring real-time backdrop refraction, SDF ambient specular highlights, subtle device-tilt lighting, and critically damped iOS-style motion physics.

---

## Key Features

- **Folders & Smart Folders** — Organize notes into nested folders, dynamic rule-based smart folders (tags, pinned, locked, checklists, attachments), and tag browsing chips.
- **Rich Block Editor** — Compose notes with checklists, tables, photo attachments, inline sketches with a dedicated drawing overlay, paper styles (`Blank`, `Lines`, `Grid`), inline find, and full **Undo / Redo** history.
- **Note Lock** — Protect sensitive notes with a passcode and biometric authentication (`USE_BIOMETRIC`). Sessions automatically re-lock when the app moves to the background.
- **Recently Deleted** — Soft-deleted notes remain recoverable for 30 days with a **Slide to Empty Trash** confirmation control and compact undo toasts.
- **Instant Search with Layer Droplets** — Filter across `All`, `Pinned`, and `Checklists` via animated layer droplets that bud from the search pill when idle and melt back as you type, plus tap-outside and back-gesture dismissal.
- **List & Gallery Views** — Switch seamlessly between compact grouped lists and visual gallery cards with multiple sort orders (`Date Edited`, `Date Created`, `Title`).
- **Liquid Glass UI & Motion** — Real-time refracting pills and menus, neck-morphing dropdowns, scroll-edge fade masks, compact top HUD toast notifications, rubber-band button pull with proximity meniscus bridging, and critically damped spring transitions.
- **Light, Dark & Reduced Motion Support** — Tuned for pure OLED dark (`#000000`) and light surfaces with clean fallbacks when system animations are reduced or on Android versions below API 33.

---

## Tech Stack

| Layer | Technology / Version |
| --- | --- |
| Language | Kotlin `2.5.0` (JVM 17) |
| UI Toolkit | Jetpack Compose (BOM `2026.12.00`) |
| Android Build | AGP `9.5.3`, `compileSdk 37.1`, `minSdk 26`, `targetSdk 37` |
| Glass Engine | `io.github.kyant0:backdrop:2.0.1` + API 33+ AGSL specular rim |
| Architecture | Single-module MVVM (`ViewModel` + `StateFlow` + `Navigation Compose 2.9.5`) |
| Storage | Local SQLite (`SqliteNotesStorage`) + `kotlinx.serialization-json 1.11.0` |
| Async | `kotlinx.coroutines-android 1.10.2` |
| Testing | JUnit `4.13.2`, `kotlinx-coroutines-test 1.10.2` |

---

## Project Structure

```text
app/src/main/kotlin/com/notedpad/app/
├── MainActivity.kt
├── data/
│   ├── local/          # SQLite persistence layer
│   ├── model/          # Notes, folders, rich blocks, smart-folder rules
│   ├── repository/     # NotesRepository & SearchFilter
│   └── security/       # NoteLockManager & passcode store
└── ui/
    ├── NotedpadApp.kt  # Root Navigation, tilt-light provider, & toast host
    ├── components/     # Liquid Glass primitives, AGSL specular rim, launch transition, dialogs
    ├── editor/         # Rich block editor, formatting sheet, sketch overlay, find bar
    ├── folders/        # Folders list, smart-folder creator, tag browser
    ├── lock/           # Biometric & PIN unlock UI
    ├── notes/          # Notes list/gallery, selection batch actions, trash flow
    └── theme/          # Colors, typography, and custom vector icons
```

---

## Liquid Glass & Motion Highlights

- **Single backdrop engine (`kyant0:backdrop:2.0.1`):** All floating controls share one lightweight rendering pipeline while keeping `minSdk = 26`. (Upgrading to `2.0.2` currently requires `compileSdk 37.2`, which is not yet targeted here.)
- **API 33+ AGSL Specular Rim (`GlassSpecular.kt`):** Smooth SDF gradient dot-product lighting (`0.65.dp` stroke) driven by a single hoisted, lifecycle-aware `TYPE_GAME_ROTATION_VECTOR` tilt sensor (`SENSOR_DELAY_UI`, quantized to avoid unnecessary redraws). Automatically falls back to a diagonal `Brush.linearGradient` on API 26–32 and pauses when the app stops or reduced motion is enabled.
- **Critically Damped Springs:** Non-momentum UI transitions use `spring(dampingRatio = 1.0f, stiffness = 360f)` matching Apple's default no-overshoot feel, while momentum interactions (button pull, anchored menu settle) preserve gentle tactile bounce.
- **Cold-Launch Transition (`IosLaunchTransition.kt`):** Expands the initial screen cleanly out of a rounded card (`0.86× → 1.0×`, `36.dp → 0.dp`) with no blocking splash delay.

### Acknowledgements

- Backdrop blur and lens refraction powered by [AndroidLiquidGlass / `kyant0:backdrop`](https://github.com/Kyant0/AndroidLiquidGlass).
- SDF ambient specular shader math adapted (MIT) from [styropyr0/PrismalAGSL](https://github.com/styropyr0/PrismalAGSL).
- Lifecycle-aware device-tilt light concept adapted (Apache-2.0) from [suqi8/coui](https://github.com/suqi8/coui).
- Interaction and component mechanics inspired by Apple iOS Liquid Glass (WWDC25) and [liquidglass.onemorethink.dev](https://liquidglass.onemorethink.dev).

---

## Getting Started

### Prerequisites

- **JDK 17** (Android Studio's bundled JBR works out of the box)
- **Android SDK** with `compileSdk 37.1` installed
- Android device or emulator running **Android 8.0 (API 26)** or newer *(API 31+ recommended for `RenderEffect` blur; API 33+ for AGSL specular rim)*

### Build & Run

```powershell
# Clone the repository
git clone https://github.com/Achmadh7/Notes.git
cd Notes

# Build debug APK
.\gradlew.bat :app:assembleDebug

# Run unit tests
.\gradlew.bat :app:testDebugUnitTest
```

On Windows, convenience scripts are also included:
- `build_debug.bat` — builds the debug APK
- `build_release.bat` — builds release artifacts (`APK` / `AAB`)

---

## Testing

Unit tests live under `app/src/test/kotlin/com/notedpad/app/`:

- `data/model/NoteFeaturesEngineTest.kt`
- `data/repository/NotesRepositoryTest.kt`
- `data/security/NoteLockManagerTest.kt`
- `ui/editor/NoteEditorEngineTest.kt`

Run all unit tests with:

```powershell
.\gradlew.bat :app:testDebugUnitTest --console=plain
```

---

## Release Signing & Security Notes

Never commit signing keys, passwords, or machine-specific configuration files. The `.gitignore` excludes `release.jks`, `keystore.properties`, `local.properties`, `release/`, `.vscode/`, build outputs, and common secret patterns.

To sign a release build locally:

1. Copy `keystore.properties.example` to `keystore.properties`.
2. Fill in your local keystore path, alias, and passwords.
3. Run `build_release.bat` or `.\gradlew.bat :app:assembleRelease`.
   *(If `keystore.properties` is absent, release builds automatically fall back to the debug signing config.)*
