package pl.paczesny.weather.domain.location

import android.location.Location

interface GeocodingService {
    suspend fun getCityName(location: Location): String?
}
