# MovieShelf — Laboratory Work 9: Clean Architecture on Android

A small movie-list app built as three layers (presentation, domain, data) with the Dependency Rule
enforced by the compiler. Package `uz.ttpu.movieshelf`, Kotlin, Jetpack Compose, Material 3, min SDK 24.
No Retrofit/Room/Hilt — data sources are simulated.

## Structure

```
:domain  (pure Kotlin/JVM module — no Android, no data layer on its classpath)
uz.ttpu.movieshelf.domain
├── model         Movie, MoviesResult
├── repository    MovieRepository              (interface owned by the domain)
└── usecase       GetMoviesUseCase, ToggleFavoriteUseCase, GetFavoriteMoviesUseCase

:app
uz.ttpu.movieshelf
├── data
│   ├── remote        MovieDto, MovieRemoteDataSource, FakeMovieRemoteDataSource
│   ├── local         MovieLocalDataSource, InMemory…, SharedPrefsMovieLocalDataSource
│   ├── mapper        MovieMappers.kt
│   └── repository    MovieRepositoryImpl : MovieRepository
├── presentation
│   └── movies        MovieListViewModel, MovieListScreen
├── di                AppContainer            (composition root)
├── MovieShelfApp.kt
└── MainActivity.kt
```

Dependencies: `presentation → domain ← data`, `di` knows everything. `app` depends on `:domain`, never the reverse.

## Task notes

| Task | Where / result |
|---|---|
| 2 | `suspend` comment in `MovieRemoteDataSource.kt`: I/O must not block the main thread. |
| 3 | Mapper comment in `MovieMappers.kt`: the domain must not know about DTOs. |
| 4 | `MovieRepositoryImpl`: remote wins, cache is the fallback; only `IOException` is caught. |
| 5 | Comment above `GetMoviesUseCase`: originally domain → data (`MovieRepositoryImpl`), breaking the Dependency Rule. |
| 6 | Extracted `MovieRepository` into `domain.repository`. Find in Files for `movieshelf.data` in `domain` → **0 results**. |
| 7 | `MovieListViewModel` talks to use cases only; 0 data-layer imports in `presentation`. |
| 8 | Four previews in `MovieListScreen.kt` (Loading, Success, Success from cache, Error). |
| 9 | Run 1: first three movies are *Echoes of Khiva* (9.0), *Registan Rhapsody* (8.4), *The Silk Road Express* (8.4). Run 2: offline Refresh keeps the list, shows the banner, hearts stay. Run 3: offline with no cache → Error screen; Retry after switching on loads the list. |
| 10 | `:domain` is a Kotlin library. Adding `import android.util.Log` or any `uz.ttpu.movieshelf.data…` import there fails to compile. |
| 11 | `SharedPrefsMovieLocalDataSource`: favorites survive a restart (stored in `shared_prefs/movieshelf.xml` as a string set). Changed files: the new data source, `AppContainer`, `MovieShelfApp` — nothing in domain or presentation. |
| 12 | `GetMoviesUseCaseTest` with `FakeMovieRepository`. Removing the title tie-break turns the sort test red. |
| 13 | `MovieRepositoryImplTest` (4 tests). Changing `isFromCache = true` to `false` in the catch branch fails `offline_after_a_successful_load_returns_cache`. |
| 14 | "Favorites only" filter: changed **domain** (new use case), **presentation** (state, ViewModel, chip) and **di**; **data: 0 files added, 0 modified**. |
| 15 | Call-trace analysis is the comment block at the top of `MovieListViewModel.kt`; temporary `CleanFlow` logs were removed. |

## Tests

```powershell
./gradlew test
```

8 JVM tests (use cases + repository), no emulator needed.
