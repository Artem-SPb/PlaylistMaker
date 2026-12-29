<p align="center">
  <b>🇬🇧 English</b> | <a href="README.ru.md">🇷🇺 Русский</a>
</p>

<h1 align="center">🎵 Playlist Maker</h1>

<p align="center">
  <b>A modern Android music discovery, background audio preview, and playlist management app built with 100% Jetpack Compose, Clean Architecture, and MVVM.</b>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Min%20SDK-29%20(Android%2010)-3DDC84?logo=android&logoColor=white" alt="Min SDK 29" />
  <img src="https://img.shields.io/badge/Architecture-Clean%20%2B%20MVVM-007ACC" alt="Clean Architecture + MVVM" />
  <img src="https://img.shields.io/badge/DI-Koin-F88909" alt="Koin" />
  <img src="https://img.shields.io/badge/Async-Coroutines%20%26%20Flow-7F52FF" alt="Coroutines & Flow" />
  <img src="https://img.shields.io/badge/Database-Room%20(KSP)-4285F4" alt="Room KSP" />
</p>

<p align="center">
  <img src="docs/images/preview.png" alt="Playlist Maker App Preview" width="100%" />
</p>

---

## 📖 Overview

**Playlist Maker** is an Android application developed as a comprehensive portfolio project. It lets users search millions of songs via the **Apple iTunes Search API**, listen to 30-second audio previews (including background playback with a foreground notification), save favorite tracks, build and customize personal playlists with cover images, and share tracklists with friends.

The entire UI layer and navigation are built with **100% Jetpack Compose** (`Navigation Compose`, `BottomAppBar`, Material 3 `BottomSheetScaffold` & `ModalBottomSheet`, `HorizontalPager`, Coil), cleanly decoupled from **Clean Architecture** Data and Domain layers, **Kotlin Coroutines & Flow**, **Room (KSP)**, **Koin**, a **Bound + Foreground `MusicService`**, and a dynamic **`NetworkBroadcastReceiver`**.

> 💡 **Looking for the classic View / XML implementation?** The full legacy XML + Fragments + Navigation Component + Custom View (`PlaybackButtonView`) version is preserved in the [`xml_version`](../../tree/xml_version) branch.

---

## ✨ Key Features

- 🔍 **Music Search & Search History**
  - Real-time track search via the iTunes Search API with coroutine-based input **debounce** (`2000 ms`) and click debounce.
  - Persistent search history (up to 10 recent tracks) stored in `SharedPreferences` via `Gson`.
  - Dynamic **`NetworkBroadcastReceiver`** monitoring connectivity loss while on Search or Audio Player screens.
  - Explicit UI state rendering (`Loading`, `Content`, `Empty`, `Network Error` with instant retry, and `History`).

- 🎧 **Background Audio Preview Player (`MusicService`)**
  - Streams 30-second track previews via a **Bound & Foreground `MusicService`** (`android:foregroundServiceType="mediaPlayback"`) exposing reactive `StateFlow<AudioPlayerState>`.
  - Continues playback when minimized and displays a live foreground notification (`Playlist Maker` — `Artist - Track`); automatically hides the notification upon returning to the app or track completion.
  - High-resolution album artwork (`512x512`) loaded via **Coil Compose**.
  - Instant **Favorites** toggle and a `ModalBottomSheet` to add the current track to any existing or newly created playlist.

- 📚 **Media Library**
  - Organized with Compose `TabRow` and `HorizontalPager` into **Favorite Tracks** and **Playlists** (2-column `LazyVerticalGrid`).
  - Reactive updates via Room `Flow` — changes to favorites or playlists reflect immediately.

- 💿 **Full Playlist Management (CRUD & Sharing)**
  - **Create & Edit Playlists**: Reusable `PlaylistEditorContent` form with the system **Android Photo Picker** (`PickVisualMedia` — zero storage permissions required), image compression into private app storage, validation, and exit confirmation dialog (`BackHandler`).
  - **Playlist Details Screen**: `BottomSheetScaffold` (persistent tracklist sheet with long-press track removal) + `ModalBottomSheet` overflow menu, automatic total duration calculation, and localized pluralized counters.
  - **Smart Storage Cleanup**: Removing a track or deleting a playlist automatically purges orphaned track records from SQLite.
  - **Share Tracklist**: Exports a formatted, numbered tracklist with durations via the native Android Sharesheet (`Intent.ACTION_SEND`).

- 🎨 **Theme & App Settings**
  - Instant **Light / Dark mode** switching via custom `PlaylistMakerTheme` (`CompositionLocalProvider`) persisted across app restarts.
  - Share app link, contact support via email (`ACTION_SENDTO`), and open user agreement (`ACTION_VIEW`) decoupled via `ExternalNavigator`.

---

## 🏗️ Architecture & Engineering Highlights

The project follows **Clean Architecture** combined with **MVVM**, organized by feature packages:

```text
com.artspb.playlistmaker
├── di/              # Koin DI modules (Data, Repository, Interactor, ViewModel)
├── main/            # Single-Activity host (MainActivity), Navigation Compose (PlaylistMakerApp & Routes)
├── ui/
│   ├── theme/       # Custom PlaylistMakerTheme, Typography (YS Display), Day/Night Color tokens
│   └── components/  # Reusable Composables (TrackListItem, PlaceholderView, PlaylistListItem, etc.)
├── search/          # Track search (Retrofit2), history (SharedPreferences), SearchScreen
├── player/
│   ├── service/     # Bound + Foreground MusicService, AudioPlayerServiceControl, AudioPlayerState
│   └── ui/          # AudioPlayerScreen, MediaViewModel
├── medialibrary/    # Room AppDatabase, DAOs, Entities, Favorites/Playlists/Details/Create/Edit Screens
├── settings/        # Dark/Light theme switching & SettingsScreen
├── sharing/         # External intents abstraction (Sharesheet, Email, Browser)
└── util/            # Reusable utilities (SingleLiveData, NetworkBroadcastReceiver)
```

---

## 🛠️ Tech Stack

| Category | Technologies & Libraries |
| :--- | :--- |
| **Language** | Kotlin `2.0.21` |
| **UI & Navigation** | Jetpack Compose (BOM `2024.10.01`), Material 3, Navigation Compose `2.8.4`, `BottomAppBar`, `HorizontalPager`, `BottomSheetScaffold`, `ModalBottomSheet`, Coil Compose `2.7.0` |
| **Architecture** | Clean Architecture, MVVM, Single-Activity (Zero Fragments in active graph) |
| **Android Components** | Bound & Foreground `Service` (`mediaPlayback`), `BroadcastReceiver`, Android Photo Picker (`PickVisualMedia`), Edge-to-Edge |
| **Concurrency & Reactive** | Kotlin Coroutines, Kotlin `Flow` / `StateFlow`, `LiveData` (`observeAsState`), `SingleLiveData` |
| **Dependency Injection** | Koin `3.5.6` (`koin-android`, `koin-androidx-compose`) |
| **Networking & Serialization** | Retrofit `2.9.0`, Gson, Apple iTunes Search REST API |
| **Local Storage** | Room Database `2.6.1` (KSP), `SharedPreferences`, Internal Storage (`Bitmap` compression) |
| **Build Tools** | Gradle Kotlin DSL, Version Catalog (`libs.versions.toml`), KSP |

---

## 🚀 Getting Started

No API keys are required — the app uses the public Apple iTunes Search API.

1. **Clone the repository:**
   ```bash
   git clone https://github.com/Artem-SPb/PlaylistMaker.git
   cd PlaylistMaker
   ```
2. **Open in Android Studio** (JDK `17` or `21`), sync Gradle, and run `app` on an emulator or physical device (**Android 10 / API 29+**), or build from the terminal:
   ```bash
   ./gradlew assembleDebug
   ```

---

## 👤 Author

**Artem** — [@Artem-SPb](https://github.com/Artem-SPb)
