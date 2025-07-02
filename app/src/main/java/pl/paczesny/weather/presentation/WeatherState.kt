package pl.paczesny.weather.presentation

import pl.paczesny.weather.domain.location.FavoriteLocation
import pl.paczesny.weather.domain.location.Location
import pl.paczesny.weather.domain.location.LocationSuggestion
import pl.paczesny.weather.domain.weather.WeatherInfo

data class WeatherState(
    val weatherInfo: WeatherInfo? = null,
    val location: Location? = null,
    val suggestions: List<LocationSuggestion> = emptyList(),
    val favoriteLocations: List<FavoriteLocation> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)