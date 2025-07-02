package pl.paczesny.weather.domain.repository

import kotlinx.coroutines.flow.Flow
import pl.paczesny.weather.domain.location.FavoriteCategory
import pl.paczesny.weather.domain.location.FavoriteLocation
import pl.paczesny.weather.domain.location.Location
import pl.paczesny.weather.domain.util.Resource

interface FavoriteLocationRepository {
    suspend fun getFavoriteLocationIds(): Flow<Set<String>>
    suspend fun addFavoriteLocation(location: Location?)
    suspend fun removeFavoriteLocation(locationId: String)
    suspend fun getFavoriteLocations(): Flow<Resource<List<FavoriteLocation>>>
    suspend fun updateFavoriteCategory(locationId: String, category: FavoriteCategory)
}
