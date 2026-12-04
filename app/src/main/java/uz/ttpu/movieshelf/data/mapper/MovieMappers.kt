package uz.ttpu.movieshelf.data.mapper

import uz.ttpu.movieshelf.data.remote.MovieDto
import uz.ttpu.movieshelf.domain.model.Movie

// The mapper belongs to the data layer, not the domain: the domain must not know about DTOs
// (they mirror the server's JSON, an outer-layer detail). The data layer knows both its DTOs
// and the domain entities, so the translation happens at that boundary.
fun MovieDto.toDomain(isFavorite: Boolean): Movie = Movie(
    id = id,
    title = title,
    year = releaseYear,
    rating = score,
    isFavorite = isFavorite,
)
