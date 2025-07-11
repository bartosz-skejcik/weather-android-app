package pl.paczesny.weather.presentation.ui.components

import pl.paczesny.weather.R
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import pl.paczesny.weather.domain.weather.HourlyForecastWeatherInfo
import kotlin.math.roundToInt

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HourlyForecastTable(
    hourlyForecast: List<HourlyForecastWeatherInfo>,
    modifier: Modifier = Modifier
) {
    if (hourlyForecast.isEmpty()) {
        // Show "no data" message
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No hourly data available for this day",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    } else {
        Column(modifier = modifier.fillMaxWidth()) {
            // Table header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.table_time),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(50.dp)
                )
                Text(
                    text = stringResource(R.string.table_weather),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(60.dp),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(R.string.table_temp),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(50.dp),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(R.string.table_rain),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(50.dp),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(R.string.table_wind),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(50.dp),
                    textAlign = TextAlign.Center
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
            )

            // Table rows
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 300.dp), // Limit height to prevent excessive scrolling
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(hourlyForecast) { hourlyInfo ->
                    HourlyForecastTableRow(hourlyInfo = hourlyInfo)
                }
            }
        }
    }
}

@Composable
private fun HourlyForecastTableRow(
    hourlyInfo: HourlyForecastWeatherInfo,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Time
        Text(
            text = hourlyInfo.timeDisplay,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.width(50.dp)
        )

        // Weather icon - centered in the allocated space
        Box(
            modifier = Modifier.width(60.dp),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = "https://github.com/metno/weathericons/blob/main/weather/png/${hourlyInfo.symbolCode}.png?raw=true",
                contentDescription = stringResource(hourlyInfo.weatherDescription),
                modifier = Modifier.size(32.dp),
                contentScale = ContentScale.Fit
            )
        }

        // Temperature
        Text(
            text = "${hourlyInfo.temperature.roundToInt()}°",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.width(50.dp),
            textAlign = TextAlign.Center
        )

        // Precipitation
        Text(
            text = if (hourlyInfo.precipitationAmount > 0) {
                "${hourlyInfo.precipitationAmount}mm"
            } else {
                "-"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.width(50.dp),
            textAlign = TextAlign.Center
        )

        // Wind speed
        Text(
            text = "${hourlyInfo.windSpeed.roundToInt()}km/h",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.width(50.dp),
            textAlign = TextAlign.Center
        )
    }
}
