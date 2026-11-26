# Pokédex

![CI](https://github.com/AdalRodNun/Pokedex/actions/workflows/ci.yml/badge.svg)

An Android Pokédex built as a portfolio project to practice **modern Android development and clean code**: Clean Architecture, SOLID, unidirectional data flow and testable code. It consumes the [PokeAPI GraphQL API](https://pokeapi.co/).

<p align="center">
  <img src="docs/screenshots/list.png" width="250" alt="Pokémon list" />
  <img src="docs/screenshots/detail.png" width="250" alt="Pokémon detail" />
  <img src="docs/screenshots/dark.png" width="250" alt="Dark mode" />
</p>

## Features
- Infinite Pokémon list with **Paging 3**, loading and error states with retry.
- Cards with species name and **type icons**; detail with image, types, height, weight and abilities (hidden ones marked).
- **Light and dark theme**, shared-axis navigation transitions and predictive back.
- Accessibility: grouped semantics for TalkBack, headings, and descriptive type icons.

## Tech stack
| Area | Tools |
|---|---|
| UI | Kotlin, Jetpack Compose, Material 3, Navigation Compose (type-safe routes) |
| Architecture | MVVM + UDF (`StateFlow<UiState>` + events), Clean Architecture |
| Data | Apollo Kotlin 5 (GraphQL), OkHttp, Paging 3 |
| DI | Hilt (KSP) |
| Images | Coil 3 |
| Testing | JUnit 4, MockK, kotlinx-coroutines-test, paging-testing |
| Tooling | Version catalog, GitHub Actions (build + unit tests + lint), Timber |

## Architecture
```mermaid
flowchart LR
    UI["ui<br/>Compose screens + ViewModels"] --> Domain["domain<br/>models, use cases,<br/>repository interfaces<br/>(pure Kotlin)"]
    Data["data<br/>Apollo + mappers + repository impl"] --> Domain
```
- **Dependency rule:** `ui → domain ← data`. `domain` is pure Kotlin: no Android, no Apollo.
- ViewModels depend on **use cases** (`GetPokemonListUseCase`, `GetPokemonDetailUseCase`), not on the repository: each screen depends on a single action.
- Apollo-generated models never leave `data`; they're mapped to domain models with extension functions.
- Each screen is split into a stateful `XScreen` (gets the ViewModel, exposes navigation callbacks) and a stateless `XContent` (state + events, with previews).
- **Single activity:** `MainActivity` only hosts the theme and the `NavHost`; every screen is a composable.
- Navigation lives only in `AppNavigation`; screens don't know about `NavController`.

## Technical decisions
- **GraphQL instead of REST:** the REST list only returns name + URL, so showing types would need 1 + N requests. One GraphQL query returns id, species name and types per page.
- **Use cases, even as pass-through:** today they only delegate to the repository (Google's guide marks the domain layer as optional). They keep ViewModels depending on one action instead of the whole repository, and they're where filter logic will go.
- **Typed errors:** `DomainError` (Network, NotFound, Server, Unknown) instead of strings. The UI maps them to string resources.
- **`PagingData` in the domain layer:** a deliberate exception. `paging-common` is pure Kotlin, and wrapping it wasn't worth the complexity. `Pager` and `PagingSource` stay in `data`.
- **`PagingSource` takes a lambda, not `ApolloClient`:** it doesn't know about the network, so it's tested with a fake backend.
- **Navigate by id, display species name:** the raw `pokemon.name` includes form suffixes (`toxtricity-amped`). The list shows the English species name, and navigation uses the unique id.
- **Navigation arguments via assisted injection:** `AppNavigation` reads the route and passes the id to the screen; the ViewModel receives it through a Hilt `@AssistedFactory`. The ViewModel doesn't know about Navigation, and tests build it directly instead of mocking `SavedStateHandle.toRoute()` (which needs `Bundle` and fails on the JVM).

## Testing
Unit tests for ViewModels, use cases, mappers and the `PagingSource`, named `GIVEN …, WHEN …, THEN …`. CI runs build, tests and lint on every PR.
```bash
./gradlew testDebugUnitTest
```

## Getting started
Requirements: Android Studio (latest stable), JDK 21, a device or emulator with Android 13+ (minSdk 33).
```bash
git clone https://github.com/AdalRodNun/Pokedex.git
./gradlew assembleDebug
```

## Roadmap
- [ ] Search and filters (type, generation, forms)
- [ ] Base stats in the detail screen
- [ ] Compose UI tests
- [ ] Static analysis (detekt / ktlint)

## Credits
- Data: [PokeAPI](https://pokeapi.co/).
- Type icons: [pokemon-type-svg-icons](https://github.com/duiker101/pokemon-type-svg-icons) by duiker101.

Pokémon and Pokémon character names are trademarks of Nintendo, The Pokémon Company and Game Freak. This is a non-commercial fan project, not affiliated with them.
