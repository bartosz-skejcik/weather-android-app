package pl.paczesny.weather.presentation.ui.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import pl.paczesny.weather.domain.weather.HourlyForecastWeatherInfo
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.roundToInt

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HourlyForecastItem(
    hourlyInfo: HourlyForecastWeatherInfo,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clip(MaterialTheme.shapes.large),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Time - Using SimpleDateFormat for API compatibility
            Text(
                text = hourlyInfo.timeDisplay,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Weather Image
            AsyncImage(
                model = "https://github.com/metno/weathericons/blob/main/weather/png/${hourlyInfo.symbolCode}.png?raw=true",
                contentDescription = hourlyInfo.symbolCode,
                modifier = Modifier.size(48.dp),
                contentScale = ContentScale.Fit
            )

            // Temperature
            Text(
                text = "${hourlyInfo.temperature.roundToInt()}°",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Precipitation (if any)
            if (hourlyInfo.precipitationAmount > 0) {
                Text(
                    text = "${hourlyInfo.precipitationAmount}mm",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
