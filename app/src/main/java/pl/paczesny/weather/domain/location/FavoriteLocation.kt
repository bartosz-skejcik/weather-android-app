package pl.paczesny.weather.domain.location

import pl.paczesny.weather.domain.weather.HourlyForecastWeatherInfo

data class FavoriteLocation(
    val location: Location,
    val weatherForecast: HourlyForecastWeatherInfo,
    val category: FavoriteCategory = FavoriteCategory.DEFAULT
)
