# GitHub Explorer — Kotlin Multiplatform

A small Android + iOS app that searches GitHub repositories, shows details and keeps favorites.
UI, navigation, business logic and networking are **100% shared Kotlin**; the platform projects
are thin launchers.

| | |
|---|---|
| UI | Compose Multiplatform, Material 3 |
| Navigation / lifecycle | Decompose (ChildStack, InstanceKeeper) |
| Presentation | MVI — `Intent → Store → State / Effect` |
| DI | Koin |
| Network | Ktor (OkHttp on Android, Darwin on iOS), kotlinx.serialization |
| Storage | multiplatform-settings (favorites) |
| Tests | kotlin.test, kotlinx-coroutines-test, Ktor MockEngine — run on JVM **and** iOS simulator |
| CI | GitHub Actions: Android + iOS jobs |

## Features

- Search with **debounce** and request cancellation (`debounce` + `collectLatest`), no request per keystroke.
- **Infinite scrolling** — next page is requested 5 items before the end, results are de-duplicated.
- Error states with retry, including GitHub's **rate limit** for unauthenticated clients.
- Repository details, open on GitHub.
- **Favorites** persisted locally and synchronized across all screens through a single `Flow`.

## Architecture

```
:androidApp   :iosApp (SwiftUI host)
      \          /
       :shared  ── RootComponent (navigation), Koin graph, iOS entry point
          │
  :feature:search  :feature:details  :feature:favorites   ← Component + Store + Compose screen
          │
      :core:ui  :core:mvi  :core:network  :core:common
          │
       :domain  ← pure Kotlin: models, repository interfaces, use cases
          │
        :data   ← Ktor API, DTOs (@SerialName), mappers, repositories, local storage
```

- **Clean Architecture with dependency inversion**: features depend on `:domain` interfaces only;
  `:data` implements them and is wired in `:shared`.
- **Features don't know about each other** — they expose callbacks (`onOpenDetails`, `onBack`),
  and only `RootComponent` decides where navigation leads.
- **Stores live in Decompose's `InstanceKeeper`**: they survive configuration changes and are cancelled
  together with their component. One-off effects go through a `Channel`, so navigation never replays.
- **Errors are values**: the data layer maps Ktor exceptions to `AppError` (`NoConnection`, `NotFound`,
  `RateLimited`, …) and returns `AppResult`; `CancellationException` is always rethrown.
- **Dispatchers are injected**, so stores are tested with virtual time (`StandardTestDispatcher`).

### Data flow

```
Compose UI ──Intent──▶ Store.accept()
                         │  use cases → repositories → Ktor / storage
                         ▼
               StateFlow<State> ──▶ recomposition
               Flow<Effect>     ──▶ Component callback ──▶ RootComponent navigation
```

## Build & run

Requirements: JDK 17, Android SDK, Xcode 15+ for iOS.

```bash
./gradlew :androidApp:installDebug          # Android
./gradlew testDebugUnitTest                 # tests on JVM
./gradlew iosSimulatorArm64Test             # the same tests on the iOS simulator
open iosApp/iosApp.xcodeproj                # iOS: pick a simulator and Run
```

The Xcode project builds the `Shared` framework through the
`:shared:embedAndSignAppleFrameworkForXcode` Gradle task.

## Tests

- `SearchStoreTest` — debounce (one request for fast typing), minimum query length, pagination and end detection,
  error + retry, favorites, navigation effect.
- `DetailsStoreTest` — loading, favorite toggle, not-found error and retry.
- `RepositoriesTest` — DTO mapping and query parameters via Ktor `MockEngine`, HTTP 403/404 → `AppError`,
  favorites persistence across instances.
