package pl.paczesny.weather.domain.location

import android.location.Location

interface DeviceLocationTracker {
    suspend fun getCurrentLocation(): Location?
}