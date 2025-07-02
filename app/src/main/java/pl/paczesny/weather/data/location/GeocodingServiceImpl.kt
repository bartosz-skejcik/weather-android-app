package pl.paczesny.weather.data.location

import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import pl.paczesny.weather.domain.location.GeocodingService
import javax.inject.Inject
import kotlin.coroutines.resume

class GeocodingServiceImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : GeocodingService {

    override suspend fun getCityName(location: Location): String? {
        return withContext(Dispatchers.IO) {
            try {
                val geocoder = Geocoder(context)

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    // For API 33+ use the callback-based method
                    suspendCancellableCoroutine { continuation ->
                        geocoder.getFromLocation(
                            location.latitude,
                            location.longitude,
                            1
                        ) { addresses ->
                            val cityName = addresses.firstOrNull()?.locality
                            continuation.resume(cityName)
                        }
                    }
                } else {
                    // For older APIs use the synchronous method
                    @Suppress("DEPRECATION")
                    val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
                    addresses?.firstOrNull()?.locality
                }
            } catch (e: Exception) {
                null
            }
        }
    }
}
