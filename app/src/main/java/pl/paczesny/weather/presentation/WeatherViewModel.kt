package pl.paczesny.weather.presentation

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import pl.paczesny.weather.domain.location.DeviceLocationTracker
import pl.paczesny.weather.domain.location.FavoriteCategory
import pl.paczesny.weather.domain.location.GeocodingService
import pl.paczesny.weather.domain.location.Location
import pl.paczesny.weather.domain.repository.FavoriteLocationRepository
import pl.paczesny.weather.domain.repository.WeatherRepository
import pl.paczesny.weather.domain.util.Resource
import javax.inject.Inject

@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val repository: WeatherRepository,
    private val locationTracker: DeviceLocationTracker,
    private val geocodingService: GeocodingService,
    private val favoriteLocationRepository: FavoriteLocationRepository
): ViewModel() {

    var state by mutableStateOf(WeatherState())
        private set

    private var favoriteLocationsJob: Job? = null

    init {
        loadFavoriteLocations()
    }

    fun updateLocation(location: Location) {
        state = state.copy(location = location)
    }

    fun clearSuggestions() {
        state = state.copy(suggestions = emptyList())
    }

    fun getSuggestions(query: String) {
        viewModelScope.launch {
            state = state.copy(error = null, suggestions = emptyList())

            when (val result = repository.getLocationSuggestions(query)) {
                is Resource.Success -> {
                    state = state.copy(
                        suggestions = result.data ?: emptyList(),
                        isLoading = false,
                        error = null
                    )
                    Log.d("WeatherViewModel", "Suggestions: ${result.data}")
                }
                is Resource.Error -> {
                    state = state.copy(
                        error = result.message,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun reloadWeatherInfo(locationId: String? = null) {
        state = state.copy(
            weatherInfo = null
        )

        loadWeatherInfo(locationId)
    }

    fun loadWeatherInfo(locationId: String? = null) {
        viewModelScope.launch {
            state = state.copy(isLoading = true, error = null)

            if (locationId != null) {
                // If location ID is provided, fetch weather info for that location
                state = when (val weatherResult = repository.getWeatherForecast(locationId)) {
                    is Resource.Success -> {
                        state.copy(
                            weatherInfo = weatherResult.data,
                            error = null,
                            isLoading = false
                        )
                    }

                    is Resource.Error -> {
                        state.copy(
                            error = weatherResult.message,
                            isLoading = false
                        )
                    }
                }
                return@launch
            }

            val deviceLocation = locationTracker.getCurrentLocation()
            if (deviceLocation == null) {
                state = state.copy(
                    isLoading = false,
                    error = "Couldn't retrieve location. Make sure to grant permission and enable GPS."
                )
                return@launch
            }

            // Convert GPS coordinates to city name
            val cityName = geocodingService.getCityName(deviceLocation)
            if (cityName == null) {
                state = state.copy(
                    isLoading = false,
                    error = "Couldn't retrieve city name from location."
                )
                return@launch
            }

            // Get location details from weather API
            when (val locationResult = repository.getLocation(cityName)) {
                is Resource.Success -> {
                    val location = locationResult.data!!
                    state = state.copy(location = location, error = null)

                    // Get weather forecast using the location ID
                    when (val weatherResult = repository.getWeatherForecast(location.id)) {
                        is Resource.Success -> {
                            state = state.copy(
                                weatherInfo = weatherResult.data,
                                error = null,
                                isLoading = false
                            )
                        }
                        is Resource.Error -> {
                            state = state.copy(
                                error = weatherResult.message,
                                isLoading = false
                            )
                        }
                    }
                }
                is Resource.Error -> {
                    state = state.copy(
                        error = locationResult.message,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun addToFavorites(location: Location) {
        viewModelScope.launch {
            favoriteLocationRepository.addFavoriteLocation(location)
        }
    }

    fun removeFromFavorites(locationId: String) {
        viewModelScope.launch {
            favoriteLocationRepository.removeFavoriteLocation(locationId)
        }
    }

    fun updateFavoriteCategory(locationId: String, category: FavoriteCategory) {
        Log.d("WeatherViewModel", "updateFavoriteCategory called for locationId: $locationId, category: $category")
        viewModelScope.launch {
            favoriteLocationRepository.updateFavoriteCategory(locationId, category)
            Log.d("WeatherViewModel", "Category update completed")
        }
    }

    private fun startFavoriteLocationsCollection() {
        favoriteLocationsJob = viewModelScope.launch {
            favoriteLocationRepository.getFavoriteLocations().collect { result ->
                when (result) {
                    is Resource.Success -> {
                        state = state.copy(
                            favoriteLocations = result.data ?: emptyList(),
                            error = null
                        )
                    }
                    is Resource.Error -> {
                        state = state.copy(
                            error = result.message
                        )
                    }
                }
            }
        }
    }

    private fun loadFavoriteLocations() {
        startFavoriteLocationsCollection()
    }

    fun loadWeatherForLocation(locationId: String) {
        viewModelScope.launch {
            state = state.copy(isLoading = true, error = null)

            // Find the favorite location to get the location details
            val favoriteLocation = state.favoriteLocations.find { it.location.id == locationId }
            if (favoriteLocation != null) {
                // Update the current location
                state = state.copy(location = favoriteLocation.location)
            }

            // Load weather info for the location
            when (val weatherResult = repository.getWeatherForecast(locationId)) {
                is Resource.Success -> {
                    state = state.copy(
                        weatherInfo = weatherResult.data,
                        error = null,
                        isLoading = false
                    )
                }
                is Resource.Error -> {
                    state = state.copy(
                        error = weatherResult.message,
                        isLoading = false
                    )
                }
            }
        }
    }
}