# CLAUDE.md — Shelf

## What this project is

**Shelf** is a small book-tracking Android app: search books, open a detail page, save them to a personal shelf, and mark reading status (Want to Read / Reading / Done). The shelf works offline.

- Repo: `shelf-android-compose`
- Package: `com.nicodemus.shelf`
- Description: "Offline-first book tracker built with Jetpack Compose, Hilt, Room, Retrofit & Paging 3. MVVM + UDF."
- Topics: `android`, `kotlin`, `jetpack-compose`, `hilt`, `room`, `mvvm`, `offline-first`
- License: MIT (code only; Open Library data and covers are not covered)

The app is deliberately small, but the codebase should look like a production app: real architecture, real tests, real tooling.

Data source: [Open Library API](https://openlibrary.org/developers/api) (free, no API key).
- Search: `GET https://openlibrary.org/search.json?q={query}&page={n}`
- Detail: `GET https://openlibrary.org/works/{id}.json`
- Cover: `https://covers.openlibrary.org/b/id/{cover_id}-M.jpg`

Personal working preferences live in `CLAUDE.local.md` (not tracked by git).

## Tech stack

| Concern | Choice |
|---|---|
| Language | Kotlin, coroutines + Flow |
| UI | Jetpack Compose + Material 3 |
| Navigation | Navigation Compose, type-safe routes (`@Serializable`) |
| DI | Hilt (KSP) |
| State | `ViewModel` + `StateFlow<UiState>` |
| Network | Retrofit + OkHttp + kotlinx.serialization |
| Local DB | Room (KSP), Flow-returning DAOs, exported schemas |
| Preferences | DataStore (Preferences) |
| Paging | Paging 3 (search results only) |
| Images | Coil 3 |
| Logging | Timber (debug tree only) |
| Tests | JUnit 4, kotlinx-coroutines-test, Turbine, Truth, fakes over mocks |
| UI tests | Compose UI test (`createComposeRule`) |
| Static analysis | ktlint + detekt (`config/detekt`) |
| CI | GitHub Actions: lint, unit tests, assembleDebug |

Build: Gradle Kotlin DSL, version catalog in `gradle/libs.versions.toml`, minSdk 26, target the latest stable SDK. Use KSP, not kapt.

Do not add a library that is not in the stack above without asking first.

## Architecture

MVVM with **unidirectional data flow** and an **offline-first repository**.

```
UI (Composable)  --events-->  ViewModel  --calls-->  Repository
      ^                           |                    |      |
      |                      StateFlow<UiState>      Room   Retrofit
      +------- collectAsStateWithLifecycle --+    (source of truth)
```

Rules:
- **Room is the single source of truth** for the shelf and for cached book details. The UI observes Room via Flow. Network results are written to Room, not passed straight to the UI (except search results, which go through Paging).
- **Three model types, mapped at the boundaries:** `BookDto` (network) → `BookEntity` (Room) → `Book` (domain/UI). DTOs and entities never reach a Composable.
- **ViewModels expose one `StateFlow<XUiState>`** and take user actions through functions (or a single `onAction(XAction)` with a sealed interface). One-off effects (snackbar, navigate) use a `Channel` exposed as a Flow, or are modelled as state.
- **Screen / Route split:** `XRoute` gets the ViewModel via `hiltViewModel()` and collects state; `XScreen(state, onAction)` is stateless and previewable. Previews and UI tests use `XScreen` only.
- **Errors:** repositories return `Result<T>` or a small sealed `AppResult`; map exceptions (IOException, HttpException) to domain errors in the data layer, never in the UI.
- **Dispatchers are injected** (`@IoDispatcher`), never hardcoded, so tests can swap them.
- **No domain/use-case layer by default.** Add a use case only when logic is shared by two ViewModels or combines two repositories. Do not create pass-through use cases.
- **Room changes need a migration** and an exported schema in `app/schemas/`. Never edit a released schema in place.
- Prefer the simplest thing that works. Flag over-engineering.

## Project structure

Single `:app` module, packaged **by feature**.

```
app/src/main/java/com/nicodemus/shelf/
├── ShelfApp.kt                 # @HiltAndroidApp, Timber init
├── MainActivity.kt             # single activity, theme from settings
├── MainViewModel.kt            # app-level state (theme)
├── core/
│   ├── data/
│   │   ├── network/            # Retrofit service, DTOs
│   │   └── database/           # ShelfDatabase, DAOs, entities, migrations
│   ├── di/                     # Hilt modules: network, database, DataStore, dispatchers, data
│   ├── model/                  # domain models: Book, ReadingStatus
│   ├── common/                 # result types, dispatcher qualifiers, extensions
│   └── designsystem/           # theme, colors, typography, shared components
├── feature/
│   ├── search/                 # SearchRoute, SearchScreen, SearchViewModel, SearchUiState
│   ├── detail/
│   ├── shelf/                  # saved books, filter by status, swipe to delete with undo
│   └── settings/               # theme, dynamic color, sort order
├── data/                       # repositories (books, settings) and the search paging source
└── navigation/                 # type-safe destinations, ShelfNavHost, bottom bar
app/src/test/                   # unit tests (ViewModels, repositories, paging, DataStore)
app/src/androidTest/            # Room DAO tests, Compose UI tests
```

Naming: `XRoute`, `XScreen`, `XViewModel`, `XUiState`, `XAction`, `XDao`, `XEntity`, `XDto`, `FakeXRepository`.

## Features and scope

1. **Search**: text field with 300 ms debounce, paged results, loading / empty / error states, retry.
2. **Detail**: cover, title, author, description, "Add to shelf" with status picker. Cached in Room (stale-while-revalidate).
3. **Shelf**: saved books from Room, filter chips by status, swipe to delete with undo snackbar. Works offline.
4. **Settings**: dark mode (system / light / dark), dynamic color, shelf sort order, stored in DataStore.

Out of scope unless asked: login, sync to a backend, push notifications, multiple modules, KMP.

## Commands

```bash
./gradlew assembleDebug                 # build
./gradlew testDebugUnitTest             # unit tests
./gradlew connectedDebugAndroidTest     # instrumented tests (emulator running)
./gradlew ktlintCheck detekt            # lint
./gradlew assembleRelease               # signed release APK (needs keystore.properties)
```

CI runs `ktlintCheck detekt testDebugUnitTest assembleDebug` on every push to `main` and on pull requests, with JDK 25. Local builds need JDK 17 or newer.

Run unit tests and lint before every commit. Use Conventional Commits (`feat(search): add debounce`, `docs: ...`, `chore(release): ...`).

## Release

1. Raise `versionName` (and `versionCode`) in `app/build.gradle.kts`.
2. `./gradlew assembleRelease`, then check the signature with `apksigner verify --print-certs`.
3. Commit, push, and wait for CI to pass.
4. `git tag vX.Y.Z && git push origin vX.Y.Z`.
5. `gh release create vX.Y.Z <apk> --title "Shelf X.Y.Z" --notes "..."`. Name the APK `shelf-X.Y.Z.apk`.

R8 is enabled on release. Test the release APK, not only the debug build.

## Secrets and local files

- Never commit `keystore.properties`, `*.jks`, `*.keystore`, or `local.properties`. They are in `.gitignore`. Check `git status` before every commit.
- `*.local.*` files (personal notes, walkthroughs, `CLAUDE.local.md`) are gitignored and must stay that way.
- Raw screen recordings (`docs/screenshots/*.webm`) are ignored. Only the optimized GIFs and PNGs in `docs/` are committed.

## Status

- [x] M0 Setup: Compose, version catalog, Hilt, ktlint + detekt, CI, theme
- [x] M1 Shelf (local): Room, repository, ViewModel, DAO and ViewModel tests
- [x] M2 Search (network): Retrofit, DTO mapping, debounce with `flatMapLatest`
- [x] M3 Navigation and detail: type-safe routes, add-to-shelf flow
- [x] M4 Offline-first polish: detail cached in Room, swipe to delete with undo, process-death check
- [x] M5 Paging 3 for search
- [x] M6 Settings with DataStore and dynamic theme
- [x] M7 Quality: Compose UI test, R8 on release, Room migration (`rating`), stability fixes
- [x] M8 Polish: adaptive icon with monochrome layer, splash, design system, designed states, animations, large-screen check, README with demo GIFs, v1.0.0 release
- [ ] Repo description and topics set on GitHub
- [ ] Stretch: daily WorkManager refresh, Baseline Profile, split `core:*` into Gradle modules with a convention plugin
