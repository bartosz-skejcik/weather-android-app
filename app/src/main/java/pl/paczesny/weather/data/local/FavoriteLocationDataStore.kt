package pl.paczesny.weather.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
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

    fun getFavoriteLocations(): Flow<List<Location>> {
        return dataStore.data.map { preferences ->
            val jsonString = preferences[favoriteLocationsDataKey]
            if (jsonString != null) {
                val type = object : TypeToken<List<Location>>() {}.type
                gson.fromJson<List<Location>>(jsonString, type) ?: emptyList()
            } else {
                emptyList()
            }
        }
    }

    suspend fun addFavoriteLocation(location: Location) {
        dataStore.edit { preferences ->
            // Add ID to the set
            val currentIds = preferences[favoriteLocationIdsKey] ?: emptySet()
            preferences[favoriteLocationIdsKey] = currentIds + location.id

            // Add location to the data map
            val currentLocationsJson = preferences[favoriteLocationsDataKey]
            val currentLocations = if (currentLocationsJson != null) {
                val type = object : TypeToken<List<Location>>() {}.type
                gson.fromJson<List<Location>>(currentLocationsJson, type) ?: emptyList()
            } else {
                emptyList()
            }

            val updatedLocations = currentLocations.filter { it.id != location.id } + location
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
                val type = object : TypeToken<List<Location>>() {}.type
                val currentLocations = gson.fromJson<List<Location>>(currentLocationsJson, type) ?: emptyList()
                val updatedLocations = currentLocations.filter { it.id != locationId }
                preferences[favoriteLocationsDataKey] = gson.toJson(updatedLocations)
            }
        }
    }
}
