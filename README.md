# Shelf

[![CI](https://github.com/nicolinx/shelf-android-compose/actions/workflows/ci.yml/badge.svg)](https://github.com/nicolinx/shelf-android-compose/actions/workflows/ci.yml)

Offline-first book tracker built with Jetpack Compose, Hilt, Room, Retrofit & Paging 3. MVVM + UDF.

Search books on [Open Library](https://openlibrary.org/developers/api), open a detail page, save to a personal shelf and track reading status (Want to Read / Reading / Done). The shelf works offline.

<table align="center">
  <tr>
    <td align="center"><img src="docs/demo-flow.gif" width="240" alt="Demo: shelf, search, add to shelf" /></td>
    <td align="center"><img src="docs/demo-offline.gif" width="240" alt="Demo: open a cached detail in airplane mode" /></td>
    <td align="center"><img src="docs/demo-theme.gif" width="240" alt="Demo: switch to dark theme" /></td>
  </tr>
  <tr>
    <td align="center"><b>Search, add, shelf</b><br/>Find a book, save it, track its status.</td>
    <td align="center"><b>Offline-first</b><br/>Open once, read anywhere. Room is the single source of truth; the network only refreshes it.</td>
    <td align="center"><b>Live theming</b><br/>Light, dark or system. Stored in DataStore and applied instantly.</td>
  </tr>
</table>

| Shelf | Search | Detail | Dark |
|---|---|---|---|
| <img src="docs/screenshots/shelf.png" width="200" /> | <img src="docs/screenshots/search.png" width="200" /> | <img src="docs/screenshots/detail.png" width="200" /> | <img src="docs/screenshots/shelf-dark.png" width="200" /> |

## Download

Grab the latest APK from [Releases](https://github.com/nicolinx/shelf-android-compose/releases/latest) (Android 8.0+).

## Features

- **Search** with 300 ms debounce, paged results (Paging 3), loading / empty / error states and retry
- **Detail** with cover, description, and a reading-status picker
- **Shelf** from Room: filter by status, swipe to remove with undo, works offline
- **Settings**: light / dark / system theme, dynamic color, sort order (DataStore)

## Architecture

MVVM with unidirectional data flow. Room is the single source of truth for the shelf and for cached book details.

```mermaid
flowchart TD
    subgraph UI["UI layer"]
        Screen["Screen (Composable)"]
    end

    subgraph PRES["Presentation layer"]
        VM["ViewModel<br/>StateFlow of UiState"]
    end

    subgraph DATA["Data layer"]
        Repo[BookRepository]
        Room[("Room<br/>source of truth")]
        API["Retrofit<br/>Open Library"]
        Prefs[("DataStore<br/>settings")]
    end

    Screen -- "actions" --> VM
    VM -- "state" --> Screen
    VM --> Repo
    VM --> Prefs
    Repo <--> Room
    Repo -- "detail + search (Paging 3)" --> API
    API -. "writes cache" .-> Room
```

- Three model types mapped at the boundaries: `BookDto` (network) → `BookEntity` (Room) → `Book` (domain/UI)
- Screen / Route split: `XRoute` owns the ViewModel, `XScreen(state, onAction)` is stateless and previewable
- Dispatchers are injected, so tests can swap them

## Tech stack

| Concern | Choice |
|---|---|
| UI | Jetpack Compose, Material 3 |
| Navigation | Navigation Compose, type-safe routes |
| DI | Hilt (KSP) |
| Network | Retrofit, OkHttp, kotlinx.serialization |
| Local DB | Room with migrations and exported schemas |
| Paging | Paging 3 |
| Preferences | DataStore |
| Images | Coil 3 |
| Tests | JUnit 4, Turbine, Truth, coroutines-test, Compose UI tests; fakes over mocks |
| Quality | ktlint, detekt, R8 on release |
| CI | GitHub Actions: lint, unit tests, assembleDebug |

## Build and test

```bash
./gradlew assembleDebug                 # build
./gradlew testDebugUnitTest             # unit tests
./gradlew connectedDebugAndroidTest     # instrumented tests (emulator running)
./gradlew ktlintCheck detekt            # lint
```

Requires JDK 17+ (CI uses 25) and the Android SDK. No API key needed.

## Project structure

```text
app/src/main/java/com/nicodemus/shelf/
├── core/        data (network, database), di, model, common, designsystem
├── feature/     search, detail, shelf, settings
├── data/        repositories (books, settings) and the search paging source
└── navigation/  type-safe routes and bottom bar
```

## License

Code is released under the [MIT License](LICENSE).

## Credits

Book data and covers from [Open Library](https://openlibrary.org). They are not covered by the MIT License.

## Author

Built by [Nicodemus Lin](https://github.com/nicolinx), a senior mobile engineer.

[Website](https://nicolin.dev) · [LinkedIn](https://www.linkedin.com/in/nicodemus-lin/)
