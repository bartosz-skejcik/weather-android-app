package pl.paczesny.weather.presentation.ui.components

import pl.paczesny.weather.R
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import pl.paczesny.weather.domain.weather.HourlyForecastWeatherInfo
import kotlin.math.roundToInt

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrentWeatherCard(
    weatherInfo: HourlyForecastWeatherInfo
) {
    Card(
//        modifier = modifier.clip(RoundedCornerShape(24.dp)),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.background
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(48.dp), // Increased from 24.dp to match p: 6 (48dp)
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp) // Increased from 16.dp to match spacing
        ) {
            // Weather Image
            AsyncImage(
                model = "https://github.com/metno/weathericons/blob/main/weather/png/${weatherInfo.symbolCode}.png?raw=true",
                contentDescription = weatherInfo.symbolCode,
                modifier = Modifier.size(180.dp),
                contentScale = ContentScale.Fit
            )

            // Temperature
            Text(
                text = "${weatherInfo.temperature.roundToInt()}°",
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 82.sp),
                fontWeight = FontWeight.Normal, // This matches fontWeight: 500
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )

            // Weather Description and Feels Like - grouped together
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp) // Small gap between description and feels like
            ) {
                Text(
                    text = stringResource(weatherInfo.weatherDescription),
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 28.sp), // This matches h6 variant
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )

                Text(
                    text = "${stringResource(R.string.feels_like)} ${weatherInfo.feelsLikeTemperature.roundToInt()}°",
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Light), // Changed from bodyMedium to bodyLarge to match body1
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
            }
        }
    }
}
