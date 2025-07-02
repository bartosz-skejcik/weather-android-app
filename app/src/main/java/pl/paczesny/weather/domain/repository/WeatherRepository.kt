package pl.paczesny.weather.domain.repository

import pl.paczesny.weather.domain.location.Location
import pl.paczesny.weather.domain.location.LocationSuggestion
import pl.paczesny.weather.domain.util.Resource
import pl.paczesny.weather.domain.weather.CelestialEvents
import pl.paczesny.weather.domain.weather.WeatherInfo

interface WeatherRepository {
    suspend fun getLocationSuggestions(query: String, language: String = "en"): Resource<List<LocationSuggestion>>
    suspend fun getLocation(city: String): Resource<Location>
    suspend fun getWeatherForecast(locationId: String): Resource<WeatherInfo>
    suspend fun getCelestialEventsForToday(locationId: String): Resource<CelestialEvents>
}