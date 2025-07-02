package pl.paczesny.weather.data.repository

import android.os.Build
import androidx.annotation.RequiresApi
import pl.paczesny.weather.data.dto.suggestion.SuggestionData
import pl.paczesny.weather.data.mapper.createWeatherInfo
import pl.paczesny.weather.data.mapper.toCelestialEvents
import pl.paczesny.weather.data.mapper.toLocation
import pl.paczesny.weather.data.mapper.toLocationSuggestion
import pl.paczesny.weather.data.remote.WeatherApiService
import pl.paczesny.weather.domain.location.Location
import pl.paczesny.weather.domain.location.LocationSuggestion
import pl.paczesny.weather.domain.repository.WeatherRepository
import pl.paczesny.weather.domain.util.Resource
import pl.paczesny.weather.domain.weather.CelestialEvents
import pl.paczesny.weather.domain.weather.WeatherInfo
import javax.inject.Inject

class WeatherRepositoryImpl @Inject constructor(
    private val api: WeatherApiService
): WeatherRepository {
    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun getWeatherForecast(locationId: String): Resource<WeatherInfo> {
        return try {
            var currentHourData = api.getCurrentHourForecast(locationId)
            var forecastData = api.getWeatherForecast(locationId)
            var celestialEvents = api.getCelestialEventsForSingleDay(locationId)

            var weatherInfo = createWeatherInfo(currentHourData = currentHourData, forecastData = forecastData, celestialEvents = celestialEvents)

            Resource.Success(data = weatherInfo)
        } catch (e: Exception) {
            e.printStackTrace()
            Resource.Error(e.message ?: "An error occurred while fetching weather data")
        }
    }

    override suspend fun getLocationSuggestions(query: String, language: String): Resource<List<LocationSuggestion>> {
        return try {
            Resource.Success(data = api.getLocationSuggestions(query = query, language = language).toLocationSuggestion())
        } catch (e : Exception) {
            e.printStackTrace()
            Resource.Error(e.message ?: "An error occurred while fetching location suggestions")
        }
    }

    override suspend fun getLocation(city: String): Resource<Location> {
        return try {
            Resource.Success(data = api.getLocationSuggestions(query = city, language = "en").toLocation())
        } catch (e: Exception) {
            e.printStackTrace()
            Resource.Error(e.message ?: "An error occurred while fetching location")
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun getCelestialEventsForToday(locationId: String): Resource<CelestialEvents> {
        return try {
            Resource.Success(data = api.getCelestialEventsForSingleDay(locationId = locationId).toCelestialEvents())
        } catch (e: Exception) {
            e.printStackTrace()
            Resource.Error(e.message ?: "An error occurred while fetching celestial events")
        }
    }
}