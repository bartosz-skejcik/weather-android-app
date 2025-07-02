package pl.paczesny.weather.data.repository

import android.util.Log
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import pl.paczesny.weather.data.local.FavoriteLocationDataStore
import pl.paczesny.weather.domain.location.FavoriteCategory
import pl.paczesny.weather.domain.location.FavoriteLocation
import pl.paczesny.weather.domain.location.Location
import pl.paczesny.weather.domain.repository.FavoriteLocationRepository
import pl.paczesny.weather.domain.repository.WeatherRepository
import pl.paczesny.weather.domain.util.Resource
import pl.paczesny.weather.domain.weather.WeatherInfo
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FavoriteLocationRepositoryImpl @Inject constructor(
    private val favoriteLocationDataStore: FavoriteLocationDataStore,
    private val weatherRepository: WeatherRepository
) : FavoriteLocationRepository {

    // Cache weather data to avoid unnecessary API calls
    private val weatherCache = mutableMapOf<String, WeatherInfo>()

    override suspend fun getFavoriteLocationIds(): Flow<Set<String>> {
        return favoriteLocationDataStore.getFavoriteLocationIds()
    }

    override suspend fun addFavoriteLocation(location: Location?) {
        favoriteLocationDataStore.addFavoriteLocation(location)
    }

    override suspend fun removeFavoriteLocation(locationId: String) {
        // Remove from cache when location is removed
        weatherCache.remove(locationId)
        favoriteLocationDataStore.removeFavoriteLocation(locationId)
    }

    override suspend fun updateFavoriteCategory(locationId: String, category: FavoriteCategory) {
        Log.d("FavoriteLocationRepositoryImpl", "updateFavoriteCategory called for locationId: $locationId, category: $category")
        favoriteLocationDataStore.updateFavoriteCategory(locationId, category)
        Log.d("FavoriteLocationRepositoryImpl", "updateFavoriteCategory completed")
    }

    override suspend fun getFavoriteLocations(): Flow<Resource<List<FavoriteLocation>>> = flow {
        Log.d("FavoriteLocationRepositoryImpl", "getFavoriteLocations() called")
        favoriteLocationDataStore.getFavoriteLocationsData().collect { favoriteData ->
            Log.d("FavoriteLocationRepositoryImpl", "Received ${favoriteData.size} favorite locations from DataStore")
            if (favoriteData.isEmpty()) {
                emit(Resource.Success(emptyList()))
                return@collect
            }

            try {
                val favoriteLocations = mutableListOf<FavoriteLocation>()

                for (data in favoriteData) {
                    val locationId = data.location.id

                    // Check if we have cached weather data
                    val cachedWeather = weatherCache[locationId]
                    val weatherInfo = if (cachedWeather != null) {
                        Log.d("FavoriteLocationRepositoryImpl", "Using cached weather for location: ${data.location.name}")
                        cachedWeather
                    } else {
                        Log.d("FavoriteLocationRepositoryImpl", "Fetching weather for location: ${data.location.name} (${data.location.id})")
                        val weatherResult = weatherRepository.getWeatherForecast(locationId)

                        when (weatherResult) {
                            is Resource.Success -> {
                                val weather = weatherResult.data
                                if (weather != null) {
                                    // Cache the weather data
                                    weatherCache[locationId] = weather
                                    Log.d("FavoriteLocationRepositoryImpl", "Successfully fetched weather for ${data.location.name}")
                                    weather
                                } else {
                                    continue
                                }
                            }
                            is Resource.Error -> {
                                // Log error but continue with other locations
                                Log.e("FavoriteLocationRepositoryImpl", "Failed to fetch weather for ${data.location.name}: ${weatherResult.message}")
                                continue
                            }
                        }
                    }

                    val favoriteLocation = FavoriteLocation(
                        location = data.location,
                        weatherForecast = weatherInfo.currentForecast,
                        category = data.category
                    )
                    favoriteLocations.add(favoriteLocation)
                }

                emit(Resource.Success(favoriteLocations))
            } catch (e: Exception) {
                emit(Resource.Error(e.message ?: "An error occurred while fetching favorite locations"))
            }
        }
    }
}
