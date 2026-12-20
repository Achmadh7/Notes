# Architecture

Notedpad is a single-module Android app built with Kotlin and Jetpack Compose. It uses a local-first MVVM layout with manual dependency wiring in `MainActivity.kt` and no dependency injection framework.

## Layers

```mermaid
flowchart TD
    Entry["MainActivity / NotedpadWidgetProvider"] --> App["NotedpadApp (NavHost + SharedTransitionLayout)"]
    App --> Screens["Screens: Folders, NotesList, NoteEditor, PinSheet"]
    Screens --> VMs["ViewModels + pure engines"]
    VMs --> Repo["NotesRepository (StateFlow)"]
    VMs --> Lock["NoteLockManager"]
    Repo --> Storage["NoteStorage (SqliteNotesStorage / InMemoryNoteStorage)"]
    Storage --> DB["SQLite: notedpad_notes.db (v4)"]
    Screens --> Primitives["LiquidGlassSurface + IosPrimitives + IosComponents"]
    Screens --> Media["filesDir/note_media + FileProvider"]
```

## Module layout

All application code lives under `app/src/main/kotlin/com/notedpad/app/`.

| Package | Responsibility |
| --- | --- |
| `MainActivity.kt` | Creates storage, repository, and lock manager; parses launch intents; updates the home screen widget on `onStop()`. |
| `data/local` | `NoteStorage` interface, `SqliteNotesStorage` (`SQLiteOpenHelper`), and `InMemoryNoteStorage` for tests. |
| `data/model` | Serializable models (`Folder`, `SmartFolderRule`, `Note`, `NoteBlock`), `NoteBucketer`, `MathNotesEvaluator`, `NoteLinkParser`, and `SmartFolderMatcher`. |
| `data/repository` | `NotesRepository`, exposing `StateFlow` streams for folders and notes and coordinating all writes against `NoteStorage`. |
| `data/security` | `NoteLockManager` and `SharedPreferencesPasscodeStore` for passcode verification, biometric preference, and in-memory unlocked session tracking. |
| `ui/NotedpadApp.kt` | Root `SharedTransitionLayout`, `NavHost`, global overlay host, toast host, tilt-light provider, and `AppLaunchAction` routing. |
| `ui/components` | `LiquidGlassSurface.kt` (`drawBackdrop` + rotation-vector `HighlightStyle.Default` tilt light), glass primitives (`IosPrimitives.kt`), and dialog/divider components (`IosComponents.kt`). |
| `ui/folders` | Folder tree, smart-folder creation rules, and tag browser. |
| `ui/notes` | List and gallery views, sorting, search with filter droplets, multi-select actions, and Recently Deleted. |
| `ui/editor` | `NoteEditorScreen`, `NoteEditorEngine` (pure block-editing state and undo/redo history), `NoteEditorViewModel`, and rich block views (`NoteRichBlocks.kt`). |
| `ui/lock` | PIN sheet and `BiometricPrompt` helper (`BiometricUnlockHelper.kt`). |
| `ui/widget` | Native `AppWidgetProvider` (`NotedpadWidgetProvider`) displaying up to 4 pinned or recent notes. |
| `ui/theme` | Light and OLED dark (`#000000`) palettes, typography, and vector icons. |

## Data model and storage

`notedpad_notes.db` (schema version `4`) has two tables: `folders` and `notes`. Note content is stored as a JSON-encoded list of `NoteBlock` entries using `kotlinx.serialization-json`.

`NoteBlock` variants:

- `TextBlock` (`TITLE`, `HEADING`, `SUBHEADING`, `BODY`, `MONOSPACED`, `BULLET`, `NUMBERED`, inline spans, and `isCollapsed` for headings)
- `ChecklistBlock`
- `TableBlock` (2D list of cell strings, convertible to and from `|` or tab-separated text blocks)
- `ImageBlock` (points to downsampled JPEGs in `filesDir/note_media/`)
- `SketchBlock` (normalized vector strokes with pen, highlighter, eraser, line snap, and pinch zoom)
- `AudioBlock` (points to local `.m4a` voice memos in `filesDir/note_media/`)

Camera scans write temporary captures to `cacheDir/camera_scans/` through `FileProvider`, apply a contrast filter, and copy the result into `filesDir/note_media/`.

Soft-deleted notes keep a `deletedAt` timestamp and remain in Recently Deleted for 30 days.

## Navigation and entry points

`NavHost` defines four routes:

- `folders`
- `notes/{folderId}`
- `tags/{tag}`
- `editor/{noteId}`

List-to-list pushes use horizontal slide transitions with parallax and dim. Editor transitions use `SharedTransitionLayout` with `ResizeMode.scaleToBounds()` and `IosShapes.Card` overlay clipping on the editor surface so the underlying list stays visible during exit morphs.

`MainActivity` uses `launchMode="singleTop"` and translates incoming intents into `AppLaunchAction`:

- `ACTION_NEW_NOTE` (app shortcut and widget `+` button) creates a note and opens the editor.
- `ACTION_SEARCH` (app shortcut) opens All Notes.
- `ACTION_OPEN_NOTE` (widget row tap) opens the target note when it exists.
- `ACTION_SEND` (`text/plain` or `image/*`) creates a note from the shared text or copies the shared image into private storage and opens the editor.

`NotedpadWidgetProvider` reads `SqliteNotesStorage` directly when updated and broadcasts refreshes when `MainActivity.onStop()` runs.

## UI surface rendering

`LiquidGlassSurface.kt` wraps [`io.github.kyant0:backdrop:2.0.2`](https://github.com/Kyant0/AndroidLiquidGlass) (`drawBackdrop`, `drawPlainBackdrop`, `vibrancy`, `colorControls`, `blur`, `lens`, native `HighlightStyle.Default(angle)` / `HighlightStyle.Ambient`, `Shadow`, `InnerShadow`, `exportedBackdrop`, `rememberLayerBackdrop`, and `rememberCombinedBackdrop`). `NotedpadApp` drives a rotation-vector light angle via `ProvideLiquidLightAngle`, while screens export `screenBackdrop` / `rootBackdrop` / `sketchBackdrop` through `LocalLiquidBackdrop` (cleared inside `.layerBackdrop(...)` source containers to avoid recursive capture), falling back to solid tinted surfaces below Android 12 (API 31). Interactive pills support rubber-band pull (`pull`) and touch-tracking radial glow (`onDrawSurface`); `IosButtonGroup` glides a nested lens droplet across active/pressed items; `IosContextMenu` and `IosSelectDropdown` render translucent `Clear` glass (`4.5.dp` blur) with staggered `IosMenuRow` reveal; `IosToastHost` stacks up to three queued toasts; and `IosSwipeConfirmBar` plus `IosLiquidToggle` animate between frosted pills and magnifying clear droplets.

## Security and locking

Passcode checks and biometric unlocks go through `NoteLockManager`, which keeps unlocked note IDs in memory only. `MainActivity.onStop()` calls `lockManager.lockAllSessions()`, so locked notes require authentication again after backgrounding the app.

The home screen widget masks locked notes as `Locked Note` and never exposes their body text.

## Testing

Pure JVM unit tests live under `app/src/test/kotlin/com/notedpad/app/` and use `InMemoryNoteStorage` instead of Android SQLite:

- `NoteFeaturesEngineTest` (math evaluator, links, smart-folder rules)
- `NotesRepositoryTest` (folders, CRUD, soft delete, duplication)
- `NoteLockManagerTest` (passcode setup, verification, session relock)
- `NoteEditorEngineTest` (editing, undo/redo, checklist sorting, table conversion, audio metadata, sketch line snapping)

UI layouts, backdrop shaders, camera capture, audio recording, and widget rendering require manual testing on a device or emulator.
