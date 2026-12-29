<p align="center">
  <a href="README.md">🇬🇧 English</a> | <b>🇷🇺 Русский</b>
</p>

<h1 align="center">🎵 Playlist Maker</h1>

<p align="center">
  <b>Современное Android-приложение для поиска музыки, фонового прослушивания превью треков и управления плейлистами на 100% Jetpack Compose, Clean Architecture и MVVM.</b>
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
  <img src="docs/images/preview.png" alt="Превью приложения Playlist Maker" width="100%" />
</p>

---

## 📖 О проекте

**Playlist Maker** — полнофункциональное Android-приложение, разработанное в качестве итогового портфолио-проекта. Приложение позволяет искать музыку через **Apple iTunes Search API**, слушать 30-секундные отрывки треков (включая фоновое воспроизведение с уведомлением в системной шторке), сохранять любимые треки в «Избранное», создавать и редактировать собственные плейлисты с обложками, а также делиться списками треков.

Весь пользовательский интерфейс и навигация полностью переведены на **Jetpack Compose** (`Navigation Compose`, `BottomAppBar`, Material 3 `BottomSheetScaffold` и `ModalBottomSheet`, `HorizontalPager`, Coil) с сохранением строгой **Clean Architecture**, **Kotlin Coroutines & Flow**, **Room (KSP)**, **Koin**, **Bound + Foreground `MusicService`** и динамического **`NetworkBroadcastReceiver`**.

> 💡 **Интересует классическая реализация на XML / View?** Полная версия на XML, фрагментах, Navigation Component и Custom View (`PlaybackButtonView`) сохранена в отдельной ветке [`xml_version`](../../tree/xml_version).

---

## ✨ Основной функционал

- 🔍 **Поиск музыки и история запросов**
  - Живой поиск треков в каталоге iTunes с автоматическим **debounce** ввода (`2000 мс`) на корутинах и защитой от двойных нажатий.
  - Сохранение истории прослушанных треков (до 10 последних композиций) в `SharedPreferences` через `Gson`.
  - Динамический **`NetworkBroadcastReceiver`**, предупреждающий о потере интернет-подключения на экранах «Поиск» и «Аудиоплеер».
  - Чёткое управление состояниями экрана (`Loading`, `Content`, `Empty`, `Error` с повторным запросом и `History`).

- 🎧 **Фоновый аудиоплеер (`MusicService`)**
  - Воспроизведение 30-секундных превью через **Bound & Foreground `MusicService`** (`android:foregroundServiceType="mediaPlayback"`) с передачей состояния через `StateFlow<AudioPlayerState>`.
  - При сворачивании приложения музыка продолжает играть, а в шторке отображается уведомление (`Playlist Maker` — `Исполнитель - Трек`), которое автоматически исчезает при возврате в приложение или окончании трека.
  - Загрузка обложек в высоком разрешении (`512x512`) через **Coil Compose**.
  - Добавление в «Избранное» и `ModalBottomSheet` для добавления трека в существующий или новый плейлист.

- 📚 **Медиатека**
  - Вкладки на базе `TabRow` и `HorizontalPager`: **«Избранные треки»** и **«Плейлисты»** (сетка в 2 колонки `LazyVerticalGrid`).
  - Реактивная подписка на БД через Room `Flow`.

- 💿 **Управление плейлистами (полный цикл CRUD и шаринг)**
  - **Создание и редактирование**: переиспользуемая Compose-форма `PlaylistEditorContent` с системным **Android Photo Picker** (`PickVisualMedia` без лишних разрешений), сжатием обложек во внутреннее хранилище, валидацией и диалогом подтверждения выхода (`BackHandler`).
  - **Экран «Плейлист»**: `BottomSheetScaffold` (нескрываемая шторка треков с удалением по долгому нажатию) + `ModalBottomSheet` для меню действий, подсчёт суммарной длительности и `plurals`.
  - **Умная очистка БД**: при удалении трека или плейлиста автоматически удаляются осиротевшие записи из таблицы треков.
  - **Шаринг плейлиста**: отправка отформатированного нумерованного списка треков через системное меню (`Intent.ACTION_SEND`).

- 🎨 **Настройки и темизация**
  - Мгновенное переключение **светлой и тёмной темы** через `PlaylistMakerTheme` (`CompositionLocalProvider`) с сохранением выбора пользователя.
  - Шаринг приложения, письмо в поддержку (`ACTION_SENDTO`) и пользовательское соглашение (`ACTION_VIEW`) через `ExternalNavigator`.

---

## 🏗️ Архитектура и структура проекта

Код разделён по фичам (`feature-by-package`) и следует принципам **Clean Architecture** + **MVVM**:

```text
com.artspb.playlistmaker
├── di/              # Модули Koin (Data, Repository, Interactor, ViewModel)
├── main/            # Единственная Activity (MainActivity), Navigation Compose (PlaylistMakerApp и Routes)
├── ui/
│   ├── theme/       # Тема PlaylistMakerTheme, типографика (YS Display), цвета Day/Night
│   └── components/  # Переиспользуемые Composable (TrackListItem, PlaceholderView, PlaylistListItem и др.)
├── search/          # Поиск треков (Retrofit2), история (SharedPreferences), SearchScreen
├── player/
│   ├── service/     # Bound + Foreground MusicService, AudioPlayerServiceControl, AudioPlayerState
│   └── ui/          # AudioPlayerScreen, MediaViewModel
├── medialibrary/    # База данных Room, DAO, Entity, экраны Избранного, Плейлистов, Деталей и Редактора
├── settings/        # Управление светлой/тёмной темой и SettingsScreen
├── sharing/         # Навигация во внешние приложения (шаринг, почта, браузер)
└── util/            # Утилиты (SingleLiveData, NetworkBroadcastReceiver)
```

---

## 🛠️ Технологический стек

| Категория | Технологии и библиотеки |
| :--- | :--- |
| **Язык** | Kotlin `2.0.21` |
| **UI и навигация** | Jetpack Compose (BOM `2024.10.01`), Material 3, Navigation Compose `2.8.4`, `BottomAppBar`, `HorizontalPager`, `BottomSheetScaffold`, `ModalBottomSheet`, Coil Compose `2.7.0` |
| **Архитектура** | Clean Architecture, MVVM, Single-Activity (без фрагментов в графе навигации) |
| **Компоненты Android** | Bound & Foreground `Service` (`mediaPlayback`), `BroadcastReceiver`, Android Photo Picker (`PickVisualMedia`), Edge-to-Edge |
| **Асинхронность и реактивность** | Kotlin Coroutines, Kotlin `Flow` / `StateFlow`, `LiveData` (`observeAsState`), `SingleLiveData` |
| **Внедрение зависимостей (DI)** | Koin `3.5.6` (`koin-android`, `koin-androidx-compose`) |
| **Сеть и сериализация** | Retrofit `2.9.0`, Gson, Apple iTunes Search REST API |
| **Хранение данных** | Room Database `2.6.1` (KSP), `SharedPreferences`, Internal Storage (сжатие `Bitmap`) |
| **Сборка** | Gradle Kotlin DSL, Version Catalog (`libs.versions.toml`), KSP |

---

## 🚀 Как запустить проект

Для работы приложения не требуются API-ключи — используется публичный Apple iTunes Search API.

1. **Клонируйте репозиторий:**
   ```bash
   git clone https://github.com/Artem-SPb/PlaylistMaker.git
   cd PlaylistMaker
   ```
2. **Откройте проект в Android Studio** (JDK `17` или `21`), синхронизируйте Gradle и запустите `app` на эмуляторе или устройстве (**Android 10 / API 29+**), либо соберите APK из терминала:
   ```bash
   ./gradlew assembleDebug
   ```

---

## 👤 Автор

**Артём** — [@Artem-SPb](https://github.com/Artem-SPb)
