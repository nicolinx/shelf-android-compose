# CLAUDE.md — Shelf (Jetpack Compose learning project)

## What this project is

**Shelf** is a small book-tracking Android app: search books, open a detail
page, save them to a personal shelf, and mark reading status
(Want to Read / Reading / Done). The shelf works offline.

- Repo: `shelf-android-compose`
- App name: Shelf
- Package: `com.nicodemus.shelf`
- GitHub description: "Offline-first book tracker built with Jetpack
  Compose, Hilt, Room, Retrofit & Paging 3. MVVM + UDF."
- Topics: `android`, `kotlin`, `jetpack-compose`, `hilt`, `room`, `mvvm`,
  `offline-first`

The real goal is **learning**, not shipping. The owner is a Senior Flutter
engineer building **mid-level native Android / Kotlin** skills. The app is
deliberately small, but the codebase should look like a production app: real
architecture, real tests, real tooling.

Data source: [Open Library API](https://openlibrary.org/developers/api)
(free, no API key).
- Search: `GET https://openlibrary.org/search.json?q={query}&page={n}`
- Detail: `GET https://openlibrary.org/works/{id}.json`
- Cover: `https://covers.openlibrary.org/b/id/{cover_id}-M.jpg`

## How Claude should work in this repo (learning mode)

This matters more than anything else below.

1. **Explain before writing.** For a new concept (Hilt scopes, Flow
   operators, Room relations, recomposition), explain the *why* in a few
   sentences first, then show the code.
2. **Let me write first when I ask.** If I say "I'll try", give hints and
   review my attempt. Don't hand me the full solution.
3. **Map to Flutter when it helps.** I already know Flutter well, so one-line
   comparisons are useful, e.g. "StateFlow in a ViewModel ≈ a Riverpod
   Notifier's state". Don't overdo it.
4. **Point out the idiomatic Kotlin way.** If my code works but reads like
   Dart or Java, say so and show the idiomatic version (scope functions,
   sealed interfaces, extension functions, `data class` copy, null-safety
   operators).
5. **Small steps.** One milestone or feature slice at a time. Don't scaffold
   the whole app in one go.
6. **Use stable, current APIs.** Material 3, type-safe Navigation Compose,
   KSP (not kapt), version catalog. If something is deprecated, tell me.
7. **When reviewing, rank issues.** Bugs and lifecycle leaks first, then
   architecture, then style.
8. **No unnecessary dependencies.** Ask before adding a library that isn't
   in the stack below.

### Walkthrough-first workflow (the way I learn)

I write the code myself. For each milestone step, do **NOT** implement it in
the project files. Instead, write a step-by-step walkthrough in
`walkthrough-<milestone>-<step>.local.md` at the repo root (e.g.
`walkthrough-M1-1.local.md`; gitignored via `*.local.*`) that I follow and
type by hand.

- Split the step into small sub-steps. Each sub-step has:
  - the **file path** (full path under `app/src/...`),
  - a short **why** the file exists,
  - the **code to type** (inline, not in a separate answer key),
  - a **quick check** (a Gradle command, a test, or "run the app and you
    should see X").
- **Explanations live inside the code, as Indonesian comments prefixed with
  `//>`** (use `#>` in `.toml` / `.properties`, and `<!-- > ... -->` in
  XML). I skip these while typing. Keep the real
  English code comments as normal `//` comments, because those are typed.
  Put each explanation on the line(s) above the code it explains. Do **not**
  add a separate "Penjelasan" section after the code block.
- Keep it simple. **No Flutter/Dart analogies in walkthroughs.** (Analogies
  are still fine when I ask a question in chat, see rule 3.) Put a one-line
  **"Cara baca"** note at the top of each walkthrough explaining the `//>`
  convention.
- Start each walkthrough with a **"Step 0"** for prerequisites (SDK/emulator
  ready, dependencies added to the version catalog, previous milestone green).
- End each walkthrough with a **troubleshooting table** (symptom → likely
  cause → fix) and a **definition of done** (tests green, lint clean).
- Edit project source files **only when I explicitly ask** (fix a bug,
  review my code, apply a refactor). Do not commit unless told.
- When I finish typing, review my code **on request** and point out issues
  (ranked, see rule 7) instead of silently rewriting it.
- Prefer the simplest thing that works. Flag over-engineering for the
  current milestone.
- The directory tree and commands in this file are **planned**. Verify a
  file exists before assuming it does.

## Tech stack

| Concern | Choice | Flutter equivalent |
|---|---|---|
| Language | Kotlin (latest stable), coroutines + Flow | Dart, async/Stream |
| UI | Jetpack Compose + Material 3 | Widgets + Material 3 |
| Navigation | Navigation Compose, type-safe routes (`@Serializable`) | go_router |
| DI | Hilt (KSP) | get_it / Riverpod providers |
| State | `ViewModel` + `StateFlow<UiState>` | Riverpod / Bloc |
| Network | Retrofit + OkHttp + kotlinx.serialization | Dio + json_serializable |
| Local DB | Room (KSP), Flow-returning DAOs | drift |
| Preferences | DataStore (Preferences) | shared_preferences |
| Paging | Paging 3 (search results only) | infinite_scroll_pagination |
| Images | Coil 3 | cached_network_image |
| Logging | Timber (debug tree only) | logger |
| Tests | JUnit 4, kotlinx-coroutines-test, Turbine, Truth, fakes over mocks | flutter_test, mocktail |
| UI tests | Compose UI test (`createComposeRule`) | widget tests |
| Static analysis | ktlint + detekt | flutter_lints |
| CI | GitHub Actions: lint, unit test, assembleDebug | — |

Build: Gradle Kotlin DSL, `gradle/libs.versions.toml`, minSdk 26, target the
latest stable SDK.

## Architecture

MVVM with **unidirectional data flow** and an **offline-first repository**.

```
UI (Composable)  --events-->  ViewModel  --calls-->  Repository
      ^                           |                    |      |
      |                      StateFlow<UiState>      Room   Retrofit
      +------- collectAsStateWithLifecycle --+    (source of truth)
```

Rules:
- **Room is the single source of truth for the shelf.** The UI observes Room
  via Flow. Network results are written to Room, not passed straight to the
  UI (except search results, which go through Paging).
- **Three model types, mapped at the boundaries:**
  `BookDto` (network) → `BookEntity` (Room) → `Book` (domain/UI).
  DTOs and entities never reach a Composable.
- **ViewModels expose one `StateFlow<XUiState>`** and take user actions
  through functions (or a single `onAction(XAction)` with a sealed
  interface). One-off effects (snackbar, navigate) use a `Channel` exposed
  as a Flow, or are modelled as state.
- **Screen / Content split:** `XRoute` gets the ViewModel via
  `hiltViewModel()` and collects state; `XScreen(state, onAction)` is
  stateless and previewable. Previews and UI tests use `XScreen` only.
- **Errors:** repositories return `Result<T>` or a small sealed
  `AppResult`; map exceptions (IOException, HttpException) to domain errors
  in the data layer, never in the UI.
- **Dispatchers are injected** (`@IoDispatcher`), never hardcoded, so tests
  can swap them.
- **No domain/use-case layer by default.** Add a use case only when logic is
  shared by two ViewModels or combines two repositories. Don't create
  pass-through use cases.

## Project structure

Single `:app` module, packaged **by feature**. Modularization is a later,
optional milestone.

```
app/src/main/java/com/nicodemus/shelf/
├── ShelfApp.kt                 # @HiltAndroidApp, Timber init
├── MainActivity.kt             # single activity, setContent { ShelfNavHost() }
├── core/
│   ├── data/
│   │   ├── network/            # Retrofit service, OkHttp, interceptors
│   │   ├── database/           # ShelfDatabase, DAOs, entities, migrations
│   │   └── datastore/          # UserPreferences (theme, sort order)
│   ├── di/                     # NetworkModule, DatabaseModule, DispatchersModule
│   ├── model/                  # domain models: Book, ReadingStatus
│   ├── common/                 # AppResult, dispatcher qualifiers, extensions
│   └── designsystem/           # ShelfTheme, colors, typography, shared components
├── feature/
│   ├── search/                 # SearchRoute, SearchScreen, SearchViewModel, SearchUiState
│   ├── detail/                 # BookDetail*
│   ├── shelf/                  # Shelf* (saved books, filter by status)
│   └── settings/               # theme + sort preference
├── data/
│   └── BookRepository.kt       # interface + OfflineFirstBookRepository
└── navigation/
    └── ShelfNavHost.kt         # type-safe routes, bottom bar
app/src/test/                   # unit tests (ViewModels, repository, mappers)
app/src/androidTest/            # Room DAO tests, Compose UI tests
```

Naming: `XRoute`, `XScreen`, `XViewModel`, `XUiState`, `XAction`,
`XDao`, `XEntity`, `XDto`, `FakeXRepository`.

## Features (keep scope small)

1. **Search** — text field with debounce (300 ms), paged results, loading /
   empty / error states, retry.
2. **Detail** — cover, title, author, description, "Add to shelf" button with
   status picker.
3. **Shelf** — saved books from Room, filter chips by status, swipe to
   delete with undo snackbar. Works offline.
4. **Settings** — dark mode (system / light / dark) and shelf sort order,
   stored in DataStore.

Out of scope unless I ask: login, sync to a backend, push notifications,
multiple modules, KMP.

## Milestones

Work through these in order. Each one ends with green tests and a commit.

- [x] **M0 — Setup.** Empty Compose project, version catalog, Hilt, ktlint +
      detekt, GitHub Actions CI, ShelfTheme.
- [x] **M1 — Shelf (local only).** Room entity/DAO, repository, ShelfViewModel
      with StateFlow, shelf screen with fake seed data. DAO test + ViewModel
      test with Turbine.
- [x] **M2 — Search (network).** Retrofit + serialization, DTO mapping,
      debounced search with `flatMapLatest`, error handling. Fake API in tests.
- [x] **M3 — Navigation + Detail.** Type-safe routes, pass `bookId`, read it
      with `SavedStateHandle.toRoute()`, add-to-shelf flow.
- [x] **M4 — Offline-first polish.** Detail cached in Room, stale-while-
      revalidate, swipe-to-delete with undo, process-death check (state
      survives "Don't keep activities").
- [x] **M5 — Paging 3** for search results.
- [ ] **M6 — Settings + DataStore**, dynamic theme.
- [ ] **M7 — Quality.** Compose UI test for one full screen, R8 enabled on
      release, a Room migration (add a `rating` column), check recomposition
      with Layout Inspector, fix unstable params.
- [ ] **M8 — Portfolio polish.** App icon (adaptive + monochrome) and splash,
      consistent typography/colors in `designsystem/`, designed empty /
      loading / error states, small animations (`animateItem()`, screen
      transitions), dark mode and large-screen sanity check. README with
      screenshots/GIF, architecture diagram, tech stack, CI badge, and a
      debug/release APK on GitHub Releases.
- [ ] **Stretch.** WorkManager job that refreshes shelf book data daily;
      Baseline Profile; split `core:*` into Gradle modules with a convention
      plugin.

## Mid-level checklist (what I should be able to explain after this)

- Compose: recomposition, `remember` vs `rememberSaveable`, state hoisting,
  stable vs unstable params, `LaunchedEffect` / `DisposableEffect` keys,
  `derivedStateOf`.
- Coroutines: structured concurrency, `viewModelScope`, `stateIn(WhileSubscribed(5_000))`,
  `flatMapLatest` vs `collectLatest`, cancellation, exceptions in `launch`
  vs `async`.
- Lifecycle: configuration change vs process death, `SavedStateHandle`,
  `collectAsStateWithLifecycle`.
- Hilt: components and scopes (`@Singleton`, `@ViewModelScoped`), `@Binds`
  vs `@Provides`, qualifiers.
- Room: Flow queries, transactions, migrations, why the DB is the source of
  truth.
- Testing: fakes vs mocks, `runTest` + `StandardTestDispatcher`, a
  `MainDispatcherRule`, testing Flows with Turbine.

## Commands

```bash
./gradlew assembleDebug          # build
./gradlew testDebugUnitTest      # unit tests
./gradlew connectedDebugAndroidTest   # instrumented tests (emulator running)
./gradlew ktlintCheck detekt     # lint
```

Run unit tests and lint before every commit. Conventional Commits
(`feat(search): add debounce`).
