/*
 * Task 15 — tracing one heart tap through all layers (logs tag "CleanFlow", since removed).
 *
 * (1) Order of calls observed in Logcat:
 *     1. UI:           MovieItem heart click
 *     2. Presentation: MovieListViewModel.onFavoriteClick
 *     3. Domain:       ToggleFavoriteUseCase.invoke            (println -> tag System.out)
 *     4. Data:         MovieRepositoryImpl.toggleFavorite
 *     5. Data:         SharedPrefsMovieLocalDataSource.setFavorite
 *     The answer (the new Boolean) travels back out the same way, and the ViewModel emits a new state.
 *
 * (2) Source-code dependency arrows ("knows about") between the same five classes:
 *     MovieItem/MovieListScreen -> MovieListViewModel -> ToggleFavoriteUseCase -> MovieRepository (domain interface)
 *     MovieRepositoryImpl -> MovieRepository              <-- points OPPOSITE to the call
 *     MovieRepositoryImpl -> MovieLocalDataSource <- SharedPrefsMovieLocalDataSource
 *     At runtime the use case calls into the data layer, but in the source code the data layer
 *     depends on the domain (it implements the domain-owned interface). That is Dependency
 *     Inversion: the flow of control goes outward->inward->outward, while every source-code
 *     dependency points inward, toward the domain.
 *
 * (3) The use case lives in the pure Kotlin `:domain` module, which has no Android on its
 *     classpath, so android.util.Log does not even compile there (that is the point of the module).
 *     The clean way: declare `interface Logger { fun d(tag: String, msg: String) }` in the domain,
 *     implement it in an outer layer (e.g. LogcatLogger in :app using Log.d), and pass it into the
 *     use case from the composition root — Dependency Inversion again.
 */
package uz.ttpu.movieshelf.presentation.movies

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import uz.ttpu.movieshelf.domain.model.Movie
import uz.ttpu.movieshelf.domain.usecase.GetFavoriteMoviesUseCase
import uz.ttpu.movieshelf.domain.usecase.GetMoviesUseCase
import uz.ttpu.movieshelf.domain.usecase.ToggleFavoriteUseCase
import java.io.IOException

sealed interface MovieListUiState {
    data object Loading : MovieListUiState
    data class Success(
        val movies: List<Movie>,
        val isFromCache: Boolean,
        val favoritesOnly: Boolean = false,
    ) : MovieListUiState
    data class Error(val message: String) : MovieListUiState
}

/** Talks to the domain layer only: nothing in this package imports the data layer. */
class MovieListViewModel(
    private val getMovies: GetMoviesUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
    private val getFavoriteMovies: GetFavoriteMoviesUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow<MovieListUiState>(MovieListUiState.Loading)
    val state: StateFlow<MovieListUiState> = _state.asStateFlow()

    private var favoritesOnly = false

    init { load() }

    fun onRefresh() = load()

    fun onFavoritesOnlyChange(enabled: Boolean) {
        favoritesOnly = enabled
        load()
    }

    fun onFavoriteClick(movieId: Int) {
        viewModelScope.launch {
            val nowFavorite = toggleFavorite(movieId)
            // Update only the flag of that movie in the current Success state, no network reload.
            _state.update { current ->
                if (current !is MovieListUiState.Success) return@update current
                val updated = current.movies
                    .map { if (it.id == movieId) it.copy(isFavorite = nowFavorite) else it }
                    // In "Favorites only" mode an un-favorited movie disappears immediately.
                    .filter { !current.favoritesOnly || it.isFavorite }
                current.copy(movies = updated)
            }
        }
    }

    private fun load() {
        _state.value = MovieListUiState.Loading
        val onlyFavorites = favoritesOnly
        viewModelScope.launch {
            _state.value = try {
                val result = if (onlyFavorites) getFavoriteMovies() else getMovies()
                MovieListUiState.Success(result.movies, result.isFromCache, onlyFavorites)
            } catch (e: IOException) {
                MovieListUiState.Error("Can't load movies. Check your connection and try again.")
            }
        }
    }
}
