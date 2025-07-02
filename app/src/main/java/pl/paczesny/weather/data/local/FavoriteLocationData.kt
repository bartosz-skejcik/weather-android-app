package pl.paczesny.weather.data.local

import pl.paczesny.weather.domain.location.FavoriteCategory
import pl.paczesny.weather.domain.location.Location

data class FavoriteLocationData(
    val location: Location,
    val category: FavoriteCategory = FavoriteCategory.DEFAULT
)
