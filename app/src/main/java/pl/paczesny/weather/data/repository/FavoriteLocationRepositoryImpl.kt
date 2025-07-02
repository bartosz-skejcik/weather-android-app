package pl.paczesny.weather.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import pl.paczesny.weather.data.local.FavoriteLocationDataStore
import pl.paczesny.weather.domain.location.FavoriteLocation
import pl.paczesny.weather.domain.location.Location
import pl.paczesny.weather.domain.repository.FavoriteLocationRepository
import pl.paczesny.weather.domain.repository.WeatherRepository
import pl.paczesny.weather.domain.util.Resource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FavoriteLocationRepositoryImpl @Inject constructor(
    private val favoriteLocationDataStore: FavoriteLocationDataStore,
    private val weatherRepository: WeatherRepository
) : FavoriteLocationRepository {

    override suspend fun getFavoriteLocationIds(): Flow<Set<String>> {
        return favoriteLocationDataStore.getFavoriteLocationIds()
    }

    override suspend fun addFavoriteLocation(location: Location) {
        favoriteLocationDataStore.addFavoriteLocation(location)
    }

    override suspend fun removeFavoriteLocation(locationId: String) {
        favoriteLocationDataStore.removeFavoriteLocation(locationId)
    }

    override suspend fun getFavoriteLocations(): Flow<Resource<List<FavoriteLocation>>> = flow {
        favoriteLocationDataStore.getFavoriteLocations().collect { locations ->
            if (locations.isEmpty()) {
                emit(Resource.Success(emptyList()))
                return@collect
            }

            try {
                val favoriteLocations = mutableListOf<FavoriteLocation>()

                for (location in locations) {
                    val weatherResult = weatherRepository.getWeatherForecast(location.id)

                    when (weatherResult) {
                        is Resource.Success -> {
                            val weatherInfo = weatherResult.data
                            if (weatherInfo != null) {
                                val favoriteLocation = FavoriteLocation(
                                    location = location,
                                    weatherForecast = weatherInfo.currentForecast
                                )
                                favoriteLocations.add(favoriteLocation)
                            }
                        }
                        is Resource.Error -> {
                            // Log error but continue with other locations
                            continue
                        }
                    }
                }

                emit(Resource.Success(favoriteLocations))
            } catch (e: Exception) {
                emit(Resource.Error(e.message ?: "An error occurred while fetching favorite locations"))
            }
        }
    }
}
