# Game of Thrones Characters

A Kotlin Multiplatform (KMP) app built with Compose Multiplatform, targeting **Android** and **iOS**. It displays a list of characters from the Game of Thrones API, with search, pagination, and detail navigation.

## Demo

<video src="demo.mp4" controls width="640">
  Your browser does not support the video tag. [Watch demo](./demo.mp4)
</video>

## Features

- **Character list** — Lazy list (only visible items composed) with stable item keys for smooth scrolling at scale.
- **Search** — Filter by name or culture over the currently loaded characters; shows "X of Y characters" when filtering.
- **Pagination** — Page-based loading (50 items per page). Scroll near the end to load more; loading indicator at the bottom while fetching.
- **Character detail** — Tap a character to see name, culture, seasons, born/died, titles, aliases, and played-by. Back returns to the list (Android back key supported).
- **Navigation** — In-app navigation uses a simple [NavController](composeApp/src/commonMain/kotlin/com/abilash/gotcharacters/presentation/navigation/NavController.kt) with a back stack ([Route.List](composeApp/src/commonMain/kotlin/com/abilash/gotcharacters/presentation/navigation/Route.kt), `Route.Detail(id)`). List and detail screens are driven by the current route with slide transitions.
- **Constant header** — The "GAME OF THRONES / CHARACTERS" [header](composeApp/src/commonMain/kotlin/com/abilash/gotcharacters/presentation/components/AppHeader.kt) is fixed at the top in [App](composeApp/src/commonMain/kotlin/com/abilash/gotcharacters/App.kt); only the content below (list or detail) changes when navigating.
- **Scalability** — Designed for large catalogs (e.g. 10k+): API supports `?page=` and `&limit=`; if the backend returns the full list, the client caches and slices it. Detail screen loads only the page containing that character by ID.

## Architecture

The shared code in [composeApp](./composeApp/src/commonMain/kotlin/com/abilash/gotcharacters) follows **Clean Architecture** with four layers:

- **domain** — Entities, repository interfaces, and use cases. No dependencies on other app layers.
- **data** — DTOs, API clients, repository implementations, and mappers. Depends only on **domain**.
- **presentation** — Screens, ViewModels, and theme. Depends only on **domain** (and on **di** for injection). It does not depend on **data**.
- **di** — Koin modules that wire the data and presentation layers (e.g. repository implementations, ViewModels) without introducing dependencies from domain outward.

**Dependency rule:** Dependencies point inward. **domain** is the innermost layer; **data** and **presentation** depend on **domain** only. **di** assembles the outer layers.

### MVVM (presentation layer)

The UI follows **Model–View–ViewModel**: Compose screens are the **View**, ViewModels hold **state** and **logic**, and the **Model** is the domain/data exposed via use cases.

- **ViewModels** — One per screen: [CharacterListViewModel](composeApp/src/commonMain/kotlin/com/abilash/gotcharacters/presentation/viewmodel/CharacterListViewModel.kt) and [CharacterDetailViewModel](composeApp/src/commonMain/kotlin/com/abilash/gotcharacters/presentation/viewmodel/CharacterDetailViewModel.kt). Each holds a single source of truth as `StateFlow<State>` (e.g. `CharacterListState`, `CharacterDetailState`), calls use cases in `viewModelScope`, and updates state via `MutableStateFlow.update`. They do not reference Compose or the platform.
- **State** — Immutable data classes ([CharacterListState](composeApp/src/commonMain/kotlin/com/abilash/gotcharacters/presentation/screen/characterlist/CharacterListState.kt), [CharacterDetailState](composeApp/src/commonMain/kotlin/com/abilash/gotcharacters/presentation/screen/characterdetail/CharacterDetailState.kt)) holding list/detail data, loading and error flags, and search query. The View never mutates state directly.
- **Views (screens)** — Composable functions ([CharacterListScreen](composeApp/src/commonMain/kotlin/com/abilash/gotcharacters/presentation/screen/characterlist/CharacterListScreen.kt), [CharacterDetailScreen](composeApp/src/commonMain/kotlin/com/abilash/gotcharacters/presentation/screen/characterdetail/CharacterDetailScreen.kt)) that obtain a ViewModel (e.g. via `koinViewModel()`), observe state with `collectAsState()`, and call ViewModel methods for user actions (search, retry, load more, back). No business logic in the UI.
- **DI** — ViewModels are provided by [Koin](composeApp/src/commonMain/kotlin/com/abilash/gotcharacters/di/ViewModelModule.kt) (`viewModelOf`); screens receive them by default parameter so they can be overridden in tests.

```mermaid
flowchart LR
  subgraph View [View]
    ListScreen[CharacterListScreen]
    DetailScreen[CharacterDetailScreen]
  end
  subgraph ViewModel [ViewModel]
    ListVM[CharacterListViewModel]
    DetailVM[CharacterDetailViewModel]
  end
  subgraph Model [Model]
    UseCases[Use cases]
  end
  ListScreen -->|collectAsState| ListVM
  DetailScreen -->|collectAsState| DetailVM
  ListScreen -->|events| ListVM
  DetailScreen -->|events| DetailVM
  ListVM --> UseCases
  DetailVM --> UseCases
```

### Source layout

- **[composeApp](./composeApp/src)** — Shared Compose Multiplatform **library**. [commonMain](./composeApp/src/commonMain/kotlin) holds code common to all targets (screens, ViewModels, navigation, theme, domain, data, DI); [androidMain](./composeApp/src/androidMain/kotlin) and [iosMain](./composeApp/src/iosMain/kotlin) hold platform-specific code (e.g. back handling, HTTP client, auth). Uses the Android-KMP library plugin; no app entry point here.
- **[androidApp](./androidApp)** — Android **application** module. Depends on `composeApp`; hosts [MainActivity](androidApp/src/main/kotlin/com/abilash/gotcharacters/MainActivity.kt), which calls `initKoin()` and sets Compose content to [App](composeApp/src/commonMain/kotlin/com/abilash/gotcharacters/App.kt).
- **[iosApp](./iosApp)** — iOS app entry point. SwiftUI host ([ContentView](iosApp/iosApp/ContentView.swift)) embeds [MainViewController](composeApp/src/iosMain/kotlin/com/abilash/gotcharacters/MainViewController.kt), which calls `initKoin()` and shows the shared Compose UI. The Xcode project has a **Compile Kotlin Framework** build phase that runs `./gradlew :composeApp:embedAndSignAppleFrameworkForXcode` to produce the shared framework. Open `iosApp.xcodeproj` in Xcode, pick a simulator, and run.

## Tests and coverage

Unit tests live in [commonTest](./composeApp/src/commonTest/kotlin) and cover **domain** (use cases with fake repositories) and **data** (mapper, repository with fake API, API with MockEngine). Presentation and DI are excluded from coverage.

- **Run shared tests on JVM:**  
  `./gradlew :composeApp:jvmTest`  
  (Android: `./gradlew :composeApp:testDebugUnitTest`.)

- **Generate coverage report (domain + data only):**  
  `./gradlew :composeApp:jacocoTestReport`  
  Open **`composeApp/build/reports/jacoco/jacocoTestReport/html/index.html`** in a browser.

- **Coverage gate:**  
  `./gradlew :composeApp:jacocoTestCoverageVerification`  
  Fails if line coverage is below the configured minimum (67%).  
  `./gradlew :composeApp:check` runs tests and this verification, so CI can fail when coverage drops.

## Things to do

Possible enhancements for future work:

- **Offline storage** — Cache character list and detail (e.g. SQLDelight, Realm, or DataStore) so the app works without network and can show last-loaded data when offline.
- **Pull to refresh** — Add pull-to-refresh on the character list to reload the first page and optionally clear or merge with cached data.
- **Keyboard dismiss** — Dismiss the soft keyboard when the user taps outside the search field (e.g. `pointerInput` + clear focus / hide keyboard).
- **Connectivity indicator** — Show when the app is offline or on a slow connection and optionally gate or retry API calls.

## Build and run

### Android

Use the run configuration in your IDE, or from the terminal (the Android app module is [androidApp](./androidApp)):

- **macOS/Linux:** `./gradlew :androidApp:assembleDebug`
- **Windows:** `.\gradlew.bat :androidApp:assembleDebug`

### iOS

The iOS app uses the same Compose UI and logic as Android. A SwiftUI host calls `initKoin()` and embeds the shared Compose UI; the shared framework is produced by Gradle and embedded by the Xcode build script.

1. **Open in Xcode**  
   Open the [iosApp](./iosApp) folder in Xcode (e.g. `open iosApp/iosApp.xcodeproj` or double‑click `iosApp.xcodeproj` in Finder).

2. **Select a simulator**  
   In the Xcode toolbar, click the run destination dropdown next to the scheme (e.g. **iosApp**) and choose an **iPhone simulator** (e.g. iPhone 16, iPhone 15).

3. **Run**  
   Press **Run** (▶) or `Cmd + R`. The first build will run the **Compile Kotlin Framework** script (which runs `./gradlew :composeApp:embedAndSignAppleFrameworkForXcode`) to build the shared Compose framework, then compile and launch the app. You’ll see the same character list and detail UI as on Android.

**Takeaway:** Same UI and business logic on Android and iOS; only the host (Activity vs SwiftUI) and platform APIs (e.g. back handling) differ.

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html).
