package pl.paczesny.weather.data.local

import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import pl.paczesny.weather.domain.location.FavoriteCategory
import pl.paczesny.weather.domain.location.Location
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FavoriteLocationDataStore @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val gson: Gson = Gson()
) {
    private val favoriteLocationIdsKey = stringSetPreferencesKey("favorite_location_ids")
    private val favoriteLocationsDataKey = stringPreferencesKey("favorite_locations_data")

    fun getFavoriteLocationIds(): Flow<Set<String>> {
        return dataStore.data.map { preferences ->
            preferences[favoriteLocationIdsKey] ?: emptySet()
        }
    }

    fun getFavoriteLocationsData(): Flow<List<FavoriteLocationData>> {
        return dataStore.data.map { preferences ->
            val jsonString = preferences[favoriteLocationsDataKey]
            if (jsonString != null) {
                val type = object : TypeToken<List<FavoriteLocationData>>() {}.type
                gson.fromJson<List<FavoriteLocationData>>(jsonString, type) ?: emptyList()
            } else {
                emptyList()
            }
        }
    }

    fun getFavoriteLocations(): Flow<List<Location>> {
        return getFavoriteLocationsData().map { favoriteData ->
            favoriteData.map { it.location }
        }
    }

    suspend fun addFavoriteLocation(location: Location?) {
        if (location == null) {
            // Log the error and return early to prevent crash
            Log.e("FavoriteLocationDataStore", "Attempted to add null location as favorite")
            return
        }

        dataStore.edit { preferences ->
            // Add ID to the set
            val currentIds = preferences[favoriteLocationIdsKey] ?: emptySet()
            preferences[favoriteLocationIdsKey] = currentIds + location.id

            // Add location to the data map
            val currentLocationsJson = preferences[favoriteLocationsDataKey]
            val currentLocations = if (currentLocationsJson != null) {
                val type = object : TypeToken<List<FavoriteLocationData>>() {}.type
                gson.fromJson<List<FavoriteLocationData>>(currentLocationsJson, type) ?: emptyList()
            } else {
                emptyList()
            }

            val updatedLocations = currentLocations.filter { it.location.id != location.id } +
                FavoriteLocationData(location = location, category = FavoriteCategory.DEFAULT)
            preferences[favoriteLocationsDataKey] = gson.toJson(updatedLocations)
        }
    }

    suspend fun removeFavoriteLocation(locationId: String) {
        dataStore.edit { preferences ->
            // Remove ID from the set
            val currentIds = preferences[favoriteLocationIdsKey] ?: emptySet()
            preferences[favoriteLocationIdsKey] = currentIds - locationId

            // Remove location from the data map
            val currentLocationsJson = preferences[favoriteLocationsDataKey]
            if (currentLocationsJson != null) {
                val type = object : TypeToken<List<FavoriteLocationData>>() {}.type
                val currentLocations = gson.fromJson<List<FavoriteLocationData>>(currentLocationsJson, type) ?: emptyList()
                val updatedLocations = currentLocations.filter { it.location.id != locationId }
                preferences[favoriteLocationsDataKey] = gson.toJson(updatedLocations)
            }
        }
    }

    suspend fun updateFavoriteCategory(locationId: String, category: FavoriteCategory) {
        Log.d("FavoriteLocationDataStore", "updateFavoriteCategory called for locationId: $locationId, category: $category")
        dataStore.edit { preferences ->
            val currentLocationsJson = preferences[favoriteLocationsDataKey]
            if (currentLocationsJson != null) {
                val type = object : TypeToken<List<FavoriteLocationData>>() {}.type
                val currentLocations = gson.fromJson<List<FavoriteLocationData>>(currentLocationsJson, type) ?: emptyList()
                val updatedLocations = currentLocations.map { favoriteData ->
                    if (favoriteData.location.id == locationId) {
                        Log.d("FavoriteLocationDataStore", "Found location to update, changing category from ${favoriteData.category} to $category")
                        favoriteData.copy(category = category)
                    } else {
                        favoriteData
                    }
                }
                preferences[favoriteLocationsDataKey] = gson.toJson(updatedLocations)
                Log.d("FavoriteLocationDataStore", "Category update saved to DataStore")
            } else {
                Log.w("FavoriteLocationDataStore", "No favorites data found in DataStore")
            }
        }
    }
}
