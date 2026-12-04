package uz.ttpu.movieshelf.domain.usecase

import uz.ttpu.movieshelf.domain.model.Movie
import uz.ttpu.movieshelf.domain.model.MoviesResult
import uz.ttpu.movieshelf.domain.repository.MovieRepository

// Task 5 (before the fix): this use case took MovieRepositoryImpl, so the domain (inner layer)
// imported a class from the data layer (outer layer): domain -> data. That contradicts the
// Dependency Rule, which says source-code dependencies may only point inward.
// Task 6 fixed it: the use case now depends on the domain-owned MovieRepository interface.

/** Business rule: best-rated first; ties are sorted alphabetically by title. */
class GetMoviesUseCase(private val repository: MovieRepository) {
    suspend operator fun invoke(): MoviesResult {
        val result = repository.getMovies()
        return result.copy(
            movies = result.movies.sortedWith(
                compareByDescending<Movie> { it.rating }.thenBy { it.title },
            ),
        )
    }
}
