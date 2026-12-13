# CineVerse for Android TV

A native Android TV application for discovering movies and TV shows, managing local viewer profiles, and playing video, built with Kotlin and Jetpack Compose for TV. Movie and TV metadata comes from [The Movie Database (TMDB)](https://www.themoviedb.org/). Video plays in a native Media3 ExoPlayer, with **no WebView anywhere in the app**. The app is dark-only and designed for a remote control (D-pad).

> This product uses the TMDB API but is not endorsed or certified by TMDB.

## Screenshots

| Splash | Profile selection | Create profile |
|---|---|---|
| ![Splash](docs/screenshots/01-splash.png) | ![Profile selection](docs/screenshots/02-profile-select.png) | ![Create profile](docs/screenshots/03-create-profile.png) |

| Home | Home rows | Movie details |
|---|---|---|
| ![Home](docs/screenshots/04-home.png) | ![Home rows](docs/screenshots/05-home-rows.png) | ![Movie details](docs/screenshots/06-movie-details.png) |

| TV details (seasons and episodes) | Search | Search filters |
|---|---|---|
| ![TV details](docs/screenshots/07-tv-details.png) | ![Search](docs/screenshots/08-search.png) | ![Search filters](docs/screenshots/09-search-filters.png) |

| Player | Audio track menu | My List |
|---|---|---|
| ![Player](docs/screenshots/10-player.png) | ![Audio menu](docs/screenshots/11-player-audio-menu.png) | ![My List](docs/screenshots/12-my-list.png) |

| Error state with Retry |
|---|
| ![Error state](docs/screenshots/13-error-state.png) |

## Key features

**Branding and profiles**
- Animated splash screen: a ring draws itself around the CineVerse play mark, then the wordmark and tagline fade in.
- Local profiles with no account or sign-in (name and avatar colour), stored on the device.
- The profile selection screen is shown on **every launch**; the chosen profile is deliberately not remembered.
- Each profile has its own **My List**, **Continue Watching** and **Recommendations**. Deleting a profile removes its data.

**Home**
- Auto-rotating featured banner with Play and More info.
- Rows: Continue Watching, My List, Trending Today, Trending This Week, Recommended for You, Latest Movies, Popular Movies, Popular TV Shows, Ongoing Shows, Airing Today, Upcoming Movies, Top Rated Movies, Top Rated TV Shows, Browse by Genre.
- Every row loads independently: a loading skeleton, an inline error with Retry, or it is hidden when empty. If nothing can load (for example no internet), a full error panel with Retry is shown.

**Discovery**
- Search with a 400 ms debounce, plus filters for type (movies, TV), genre, release year and minimum rating.
- Movie and TV details: synopsis, rating, year, runtime, genres, cast, similar titles; for TV shows, season selection and episode lists.

**Native playback**
- Media3 ExoPlayer plays the reference MP4 `https://samplelib.com/mp4/sample-30s.mp4`.
- Controls: play/pause, seek (10 s steps), seek bar with time, fullscreen (immersive) with a fit/fill toggle, buffering spinner, audio track menu, and an error state with Retry.
- **Resume**: playback position is saved per profile (and per episode for TV) every 3 seconds and on exit, and restored on the next play. Titles that are 95% or more watched leave Continue Watching.

**Android TV experience**
- D-pad navigation with visible focus (items scale and get a white outline), landscape only, TV-sized typography.
- Dark theme only. There is no light theme and no day/night switching.

## Technology stack

| Area | Technology |
|---|---|
| Language | Kotlin 2.2.10 |
| UI | Jetpack Compose with Compose for TV (`androidx.tv:tv-material` 1.0.0-alpha07) |
| Architecture | MVVM with a repository layer, unidirectional state via `StateFlow` |
| Navigation | Navigation Compose 2.9.0 |
| Networking | Retrofit 3.0.0, OkHttp 4.12.0, Moshi 1.15.2 (KSP code generation) |
| Local storage | Room 2.8.4 (SQLite) |
| Dependency injection | Hilt 2.59.2 |
| Images | Coil 3.3.0 |
| Video | Media3 ExoPlayer 1.9.0 |
| Async | Kotlin Coroutines 1.10.2 and Flow |
| Build | Gradle 9.6.0 (Kotlin DSL, version catalog), Android Gradle Plugin 9.5.3, KSP 2.3.4 |
| SDK | minSdk 26, targetSdk and compileSdk 37 |

## Architecture

```
Screen (Compose) -> ViewModel -> Repository -> TmdbApi  (Retrofit, internet)
                                           \-> DAO      (Room, on-device)
```

- **Domain models** (`MediaItem`, `MediaDetails`, ...) are plain Kotlin classes used by the UI.
- **DTOs** mirror TMDB's JSON; mappers convert them into domain models and fill defaults for missing fields.
- **`UiState`** (`Loading`, `Success`, `Error`, `Empty`) wraps every load, so each screen handles all four cases.
- **`safeCall`** turns exceptions (no internet, SSL or clock problems, 401, 404, 429, 5xx) into readable `UiState.Error` messages.
- **`ActiveProfile`** holds the profile chosen on the profile screen. All per-profile ViewModels follow it.

### TMDB endpoints used

| Feature | Endpoint |
|---|---|
| Trending Today / This Week | `/trending/all/day`, `/trending/all/week` |
| Latest Movies | `/movie/now_playing` |
| Popular Movies / TV | `/movie/popular`, `/tv/popular` |
| Ongoing Shows / Airing Today | `/tv/on_the_air`, `/tv/airing_today` |
| Upcoming Movies | `/movie/upcoming` |
| Top Rated | `/movie/top_rated`, `/tv/top_rated` |
| Genres | `/genre/movie/list`, `/genre/tv/list` |
| Search | `/search/multi` |
| Filters | `/discover/movie`, `/discover/tv` |
| Details, cast, recommendations | `/movie/{id}` and `/tv/{id}` with `append_to_response=credits,recommendations` |
| Episodes | `/tv/{id}/season/{n}` |
| Per-profile recommendations | `/movie/{id}/recommendations`, `/tv/{id}/recommendations`, seeded from the profile's My List and recent viewing |

### Database (Room)

| Table | Purpose | Key columns |
|---|---|---|
| `profiles` | Local profiles | `id`, `name`, `avatarIndex`, `createdAt` |
| `watchlist` | My List, per profile | `profileId`, `tmdbId`, `mediaType`, title and image paths, `addedAt` |
| `progress` | Resume and Continue Watching, per profile | `profileId`, `tmdbId`, `mediaType`, `season`, `episode`, `positionMs`, `durationMs`, `updatedAt` |

`watchlist` and `progress` rows are removed automatically when their profile is deleted (`ON DELETE CASCADE`).

## Project structure

```
CineVerse_Android_TV/
├── app/src/main/java/com/cineverse/tv/
│   ├── CineVerseApp.kt          Hilt application class
│   ├── MainActivity.kt          Single activity hosting the navigation graph
│   ├── data/
│   │   ├── remote/              TmdbApi and DTOs
│   │   ├── local/               Room database, DAOs, entities
│   │   ├── mapper/              DTO to domain mapping
│   │   └── repository/          Media, Profile, Watchlist, Progress repositories
│   ├── di/                      Hilt modules (network, database)
│   ├── domain/model/            Domain models and UiState
│   ├── ui/
│   │   ├── theme/               Dark-only theme and brand colours
│   │   ├── components/          Focusable cards, buttons, rows, spinner
│   │   ├── navigation/          Routes and NavGraph
│   │   ├── splash/  profile/  home/  details/  search/  mylist/  player/
│   └── util/                    Image URL helper, safeCall, player config
├── docs/screenshots/            README images
├── gradle/libs.versions.toml    Version catalog
├── local.properties.example     Template for the TMDB key
└── README.md
```

## Prerequisites

- Latest stable **Android Studio** (Android Gradle Plugin 9.5.3 needs a recent version) with the Android SDK installed.
- A **TMDB account and API key** (free).
- An **Android TV emulator** (Device Manager, then Create Device, then TV, then Television (1080p)) or an Android TV / Fire TV device with developer options and ADB debugging enabled.
- Internet access on the device or emulator. If the emulator's date and time are wrong, HTTPS requests fail, so cold boot it if you see "Secure connection failed".
- **JDK:** Gradle is configured (`gradle/gradle-daemon-jvm.properties`) to use JDK 25 and downloads it automatically on the first sync, so internet access is needed the first time.

## TMDB API key setup (for developers)

1. Create an account at <https://www.themoviedb.org/> and open **Settings, then API**.
2. Request a developer key and copy the **API Key (v3 auth)**, the short one, not the long Read Access Token.
3. In the project root, copy `local.properties.example` to `local.properties` (Android Studio creates this file when you open the project) and add:

   ```
   TMDB_API_KEY=your_key_here
   ```

   No quotes and no spaces around `=`.
4. Sync Gradle and build. Gradle reads the key from `local.properties` and embeds it in `BuildConfig.TMDB_API_KEY`.

`local.properties` is listed in `.gitignore` and is never committed. **End users never enter a key**: it is compiled into the APK, so an installed build works out of the box. (The key is read-only, but it can be extracted from an APK, so use a dedicated key for distribution.)

## Build and install

**From Android Studio**
1. Clone the repository and open the folder in Android Studio.
2. Add your key as described above and let Gradle sync.
3. Choose the TV emulator or your device in the device list and press **Run**.

**From the command line**
```bash
git clone https://github.com/Shashwat200503/CineVerse_Android_TV.git
cd CineVerse_Android_TV
cp local.properties.example local.properties     # then edit it and add your key
./gradlew assembleDebug                          # Windows: .\gradlew assembleDebug
```
The APK is created at `app/build/outputs/apk/debug/app-debug.apk`.

**Install on a device** (ADB over USB or network):
```bash
adb connect <tv-ip-address>:5555      # network devices only
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

A prebuilt APK is attached to the project's GitHub Releases page.

## Remote control

| Screen | Keys |
|---|---|
| Everywhere | Arrow keys move focus, OK/Enter selects, Back goes back |
| Player | Left/Right seek 10 s, OK play/pause, Up audio tracks, Down fit/fill, Back exit |
| Search and profile name | Type with an on-screen keyboard (or a physical keyboard on the emulator) |

## Verification status

Everything below was tested on the **Android TV (1080p) emulator**, driven with a PC keyboard in place of a remote.

| Area | Result |
|---|---|
| Build (`assembleDebug`) | Verified |
| Splash animation, then profile screen on every launch | Verified |
| Create, select and delete profiles | Verified |
| Profile separation (My List, Continue Watching) | Verified |
| Home banner and rows load from TMDB | Verified |
| Details for movies and TV (cast, seasons, episodes, recommendations) | Verified |
| Add and remove My List | Verified |
| Search, filters and Home genre shortcut | Verified |
| Native playback of the sample MP4 (play, pause, seek, fit/fill) | Verified |
| Resume and Continue Watching | Verified |
| Offline behaviour (error panels, player retry) | Verified |
| Landscape, dark theme, no WebView | Verified (code search for `WebView`, `lightColorScheme` and `isSystemInDarkTheme` finds nothing) |

## Known limitations and unverified features

- **One video for every title.** TMDB provides metadata only, not video streams, so every title plays the sample file `sample-30s.mp4`, as the brief specifies.
- **Audio track selection is implemented but only partly verifiable.** The menu lists the audio tracks found in the media through Media3 track selection. The sample MP4 normally has a single audio track, so switching between several tracks could not be tested. In that case the menu says only one track is available.
- **Not tested on physical hardware.** There was no Android TV or Fire TV device available, so a real remote, real TV performance and HDMI behaviour are unverified.
- **Genre filter and text search.** TMDB's search endpoint cannot filter by genre, so the genre filter applies only when the search box is empty. Type, year and rating filters work with text search.
- **Recommendations depend on activity.** The "Recommended for You" row is built from a profile's My List and recent viewing, so it is empty for a new profile.
- **No offline mode.** TMDB responses are not cached. Without internet the app shows error panels with Retry.
- **No subtitles, and no stream selection.**
- **Profiles are local only.** Up to 5 per device, with no PIN, no cloud sync, and no profile pictures (an avatar colour and the first letter of the name are used).
- **Release build not verified.** The debug build is the tested build. Release minification (R8) was not tested, so a debug APK is provided.
- **No automated tests.** Testing was manual.

## Credits

Metadata and images: [TMDB](https://www.themoviedb.org/). This product uses the TMDB API but is not endorsed or certified by TMDB. Sample video: [samplelib.com](https://samplelib.com/).
 