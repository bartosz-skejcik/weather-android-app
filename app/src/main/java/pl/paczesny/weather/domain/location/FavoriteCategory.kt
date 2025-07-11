package pl.paczesny.weather.domain.location

import pl.paczesny.weather.R

enum class FavoriteCategory(val displayNameRes: Int) {
    DEFAULT(R.string.category_favorite),
    HOME(R.string.category_home),
    FAMILY(R.string.category_family),
    VACATION(R.string.category_vacation_spots)
}
