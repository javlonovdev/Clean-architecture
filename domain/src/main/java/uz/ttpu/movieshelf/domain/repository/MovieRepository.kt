package uz.ttpu.movieshelf.domain.repository

import uz.ttpu.movieshelf.domain.model.MoviesResult

/**
 * Task 6: Dependency Inversion. The interface ("C") is owned by the domain layer.
 * Use cases ("A") depend on it, and the data layer's MovieRepositoryImpl ("B") implements it,
 * so the source-code dependency now points inward: data -> domain.
 */
interface MovieRepository {
    suspend fun getMovies(): MoviesResult
    suspend fun toggleFavorite(movieId: Int): Boolean
}
