# Architecture

Notedpad is a single-module Android app built with Kotlin and Jetpack Compose. It uses a local-first MVVM layout with manual dependency wiring in `MainActivity.kt` and no dependency injection framework.

## Layers

```mermaid
flowchart TD
    Entry["MainActivity / NotedpadWidgetProvider"] --> App["NotedpadApp (NavHost + SharedTransitionLayout)"]
    App --> Screens["Screens: Folders, NotesList, NoteEditor, PinDialog"]
    Screens --> VMs["ViewModels + pure engines"]
    VMs --> Repo["NotesRepository (StateFlow)"]
    VMs --> Lock["NoteLockManager"]
    Repo --> Storage["NoteStorage (SqliteNotesStorage / InMemoryNoteStorage)"]
    Storage --> DB["SQLite: notedpad_notes.db (v5)"]
    Screens --> Primitives["UiUiTheme + UiUiMotion + UiUiSurface + UiUiControls + UiUiOverlays"]
    Screens --> Media["filesDir/note_media + cacheDir/(camera_scans, exports) + FileProvider"]
```

## Module layout

All application code lives under `app/src/main/kotlin/com/notedpad/app/`.

| Package | Responsibility |
| --- | --- |
| `MainActivity.kt` | Creates storage, repository, lock manager, and `AppPreferences`; parses launch intents; updates the home screen widget on `onStop()`. |
| `data/local` | `NoteStorage`, `SqliteNotesStorage` (`SQLiteOpenHelper`), `InMemoryNoteStorage` for tests, and `AppPreferences`. |
| `data/model` | Serializable models (`Folder`, `SmartFolderRule`, `Note`, `NoteBlock`), `NoteBucketer`, `MathNotesEvaluator`, `NoteLinkParser`, `WebLinkParser`, and `SmartFolderMatcher`. |
| `data/repository` | `NotesRepository`, exposing `StateFlow` streams for folders and notes, attachment indexing, and serialized writes against `NoteStorage`. |
| `data/security` | `NoteLockManager` and `SharedPreferencesPasscodeStore` for passcode verification, biometric preference, and in-memory unlocked session tracking. |
| `ui/NotedpadApp.kt` | Root `SharedTransitionLayout`, `NavHost`, global overlay host, toast host, and `AppLaunchAction` routing. |
| `ui/components` | `UiUiSurface.kt` (`GlassMaterialProvider` recipes, `uiUiScrollEdgeEffect` pocket mask, `rememberUiUiAmbientBackdrop`), `UiUiControls.kt`, and `UiUiOverlays.kt`. |
| `ui/folders` | Folder tree, manual folder reordering, Attachment Browser, Notes Settings, smart-folder creation rules, Recent Notes, and tag browser. |
| `ui/notes` | List and gallery views, sorting, optional date grouping, search with filter droplets, multi-select actions, and Recently Deleted. |
| `ui/editor` | `NoteEditorScreen`, `NoteEditorEngine`, `NoteEditorViewModel`, `NoteExporter` (multi-page PDF export and `PrintManager`), and rich block views (`NoteRichBlocks.kt`). |
| `ui/lock` | PIN sheet (`PinDialog`) and `BiometricPrompt` helper (`BiometricUnlockHelper.kt`). |
| `ui/widget` | Native `AppWidgetProvider` (`NotedpadWidgetProvider`) displaying up to 4 pinned or recent notes. |
| `ui/theme` | `UiUiTheme.kt` (`UiUi` `SystemColors` + `#E0A500`/`#FFD60A` primary, `UiUiShapes`, `UiUiMetrics`, `UiUiTypography`), `UiUiMotion.kt` (`Spring::fromResponse`, `wellSpring`, `liquidLensSpring`, `flexSpring`), and `NotesIcons`. |

## Data model and storage

`notedpad_notes.db` (schema version `5`) has two tables: `folders` and `notes`. Note content is stored as a JSON-encoded list of `NoteBlock` entries using `kotlinx.serialization-json`.

`NoteBlock` variants:

- `TextBlock` (`TITLE`, `HEADING`, `SUBHEADING`, `BODY`, `MONOSPACED`, `BULLET`, `DASHED`, `NUMBERED`, `QUOTE`, `indentLevel`, inline spans, and `isCollapsed`)
- `ChecklistBlock` (`indentLevel` + `isChecked`)
- `TableBlock` (2D list of cell strings, convertible to and from `|` or tab-separated text blocks)
- `ImageBlock` (downsampled JPEGs in `filesDir/note_media/`)
- `SketchBlock` (normalized vector strokes with pen, highlighter, eraser, line snap, and pinch zoom)
- `AudioBlock` (local `.m4a` voice memos in `filesDir/note_media/` plus editable `transcript`)

Camera scans write temporary captures to `cacheDir/camera_scans/` through `FileProvider`, support `Document` / `B&W` / `Original` enhancement and rotation in `ScanPreviewDialog`, copy results into `filesDir/note_media/`, and delete temporary captures afterward.

Soft-deleted notes keep a `deletedAt` timestamp and remain in Recently Deleted for 30 days.

## Navigation and entry points

`NavHost` defines four routes:

- `folders`
- `notes/{folderId}?openSearch={openSearch}`
- `tags/{tag}`
- `editor/{noteId}`

`MainActivity` uses `launchMode="singleTop"` and translates incoming intents into `AppLaunchAction` (`NewNote`, `OpenSearch`, `OpenNote`, `ShareText`, `ShareImage`).

`NotedpadWidgetProvider` reads `SqliteNotesStorage` directly when updated and broadcasts refreshes when `MainActivity.onStop()` runs.

## UI surface rendering

`UiUiTheme` and `UiUiMotion` adapt [`ktiays/UiUi`](https://github.com/ktiays/UiUi)'s visual system (`SystemColors`, `GlassMaterialProvider` luminance clamping, `LiquidLensView` switches, segmented controls, sliders, `ScrollEdgeEffectView` top/bottom gradient pockets, and `FlexInteraction` GPU `Animatable` scale/press physics) using [`io.github.kyant0:backdrop:2.0.2`](https://github.com/Kyant0/AndroidLiquidGlass) and `Kyant0/Shapes` (`RoundedRectangle` and `Capsule` `RoundedRectangularShape` geometry) as the offscreen Android layer rasterizer. Top bars keep `40dp` glass controls (`Clear` renders lightweight translucent rim), floating bottom docks keep `48dp` with one primary gold CTA per screen, and the app preserves its light (`#F2F2F7` / `#E0A500`) and OLED dark (`#000000` / `#FFD60A`) colors. Below Android 12 (API 31), glass surfaces fall back to solid tinted borders.

## Security and locking

Passcode checks and biometric unlocks go through `NoteLockManager`, which keeps unlocked note IDs in memory only. `MainActivity.onStop()` calls `lockManager.lockAllSessions()`, so locked notes require authentication again after backgrounding the app.

The home screen widget masks locked notes as `Locked Note` and never exposes their body text.

## Testing

Pure JVM unit tests live under `app/src/test/kotlin/com/notedpad/app/` and use `InMemoryNoteStorage` instead of Android SQLite:

- `NoteFeaturesEngineTest` (math evaluator, links, web URLs, smart-folder rules, date bucketing)
- `NotesRepositoryTest` (folders, manual reorder, attachments, CRUD, soft delete, duplication)
- `NoteLockManagerTest` (passcode setup, verification, session relock)
- `NoteEditorEngineTest` (editing, dashed/quote lists, indentation, find & replace, checklist tools, table conversion, audio metadata, sketch line snapping)

UI layouts, backdrop shaders, camera capture, audio recording, PDF/print output, and widget rendering require manual testing on a device or emulator.
