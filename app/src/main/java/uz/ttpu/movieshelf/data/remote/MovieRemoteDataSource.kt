package uz.ttpu.movieshelf.data.remote

// Why every data-source function is `suspend`: network and disk I/O are slow and must never
// block the main (UI) thread. A suspend function can wait without blocking a thread, and the
// caller decides where it runs (viewModelScope / a background dispatcher).

data class MovieDto(
    val id: Int,
    val title: String,
    val releaseYear: Int,
    val score: Double,
)

interface MovieRemoteDataSource {
    suspend fun fetchMovies(): List<MovieDto>
}
