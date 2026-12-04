package uz.ttpu.movieshelf.data.local

import android.content.Context
import uz.ttpu.movieshelf.data.remote.MovieDto

/**
 * Task 11: a persistent replacement for InMemoryMovieLocalDataSource.
 * Favorites survive process death; the movie cache stays in memory.
 * Only this class, AppContainer and MovieShelfApp changed — nothing in domain or presentation.
 */
class SharedPrefsMovieLocalDataSource(context: Context) : MovieLocalDataSource {

    private val prefs = context.getSharedPreferences("movieshelf", Context.MODE_PRIVATE)
    private var cached: List<MovieDto>? = null

    override suspend fun getCachedMovies(): List<MovieDto>? = cached

    override suspend fun saveMovies(movies: List<MovieDto>) {
        cached = movies
    }

    override suspend fun getFavoriteIds(): Set<Int> =
        prefs.getStringSet(KEY_FAVORITES, emptySet()).orEmpty().mapNotNull { it.toIntOrNull() }.toSet()

    override suspend fun setFavorite(id: Int, favorite: Boolean) {
        // The set returned by getStringSet must not be modified: copy it first.
        val updated = prefs.getStringSet(KEY_FAVORITES, emptySet()).orEmpty().toMutableSet()
        if (favorite) updated.add(id.toString()) else updated.remove(id.toString())
        prefs.edit().putStringSet(KEY_FAVORITES, updated).apply()
    }

    private companion object {
        const val KEY_FAVORITES = "favorites"
    }
}
