package uz.ttpu.movieshelf

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import uz.ttpu.movieshelf.domain.model.Movie
import uz.ttpu.movieshelf.domain.model.MoviesResult
import uz.ttpu.movieshelf.domain.usecase.GetFavoriteMoviesUseCase
import uz.ttpu.movieshelf.domain.usecase.GetMoviesUseCase

class GetMoviesUseCaseTest {

    @Test
    fun movies_are_sorted_by_rating_desc_then_title() = runBlocking<Unit> {
        // Arrange: B (8.0), A (8.0), C (9.1)
        val repo = FakeMovieRepository(
            MoviesResult(
                movies = listOf(
                    Movie(1, "B", 2020, 8.0),
                    Movie(2, "A", 2021, 8.0),
                    Movie(3, "C", 2022, 9.1),
                ),
                isFromCache = false,
            ),
        )

        // Act
        val result = GetMoviesUseCase(repo)()

        // Assert
        assertEquals(listOf("C", "A", "B"), result.movies.map { it.title })
    }

    @Test
    fun is_from_cache_flag_is_passed_through() = runBlocking<Unit> {
        val repo = FakeMovieRepository(
            MoviesResult(listOf(Movie(1, "A", 2020, 8.0)), isFromCache = true),
        )

        val result = GetMoviesUseCase(repo)()

        assertTrue(result.isFromCache)
    }

    // Task 14
    @Test
    fun favorite_movies_use_case_returns_only_favorites_sorted() = runBlocking<Unit> {
        val repo = FakeMovieRepository(
            MoviesResult(
                movies = listOf(
                    Movie(1, "B", 2020, 8.0, isFavorite = true),
                    Movie(2, "A", 2021, 8.0),
                    Movie(3, "C", 2022, 9.1, isFavorite = true),
                ),
                isFromCache = false,
            ),
        )

        val result = GetFavoriteMoviesUseCase(GetMoviesUseCase(repo))()

        assertEquals(listOf("C", "B"), result.movies.map { it.title })
        assertTrue(result.movies.all { it.isFavorite })
    }
}
