package pl.paczesny.weather.presentation.ui.components

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import pl.paczesny.weather.domain.weather.HourlyForecastWeatherInfo
import pl.paczesny.weather.R
import kotlin.compareTo
import kotlin.math.roundToInt

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherDetailsCard(
    weatherInfo: HourlyForecastWeatherInfo,
    celestialEvents: pl.paczesny.weather.domain.weather.CelestialEvents,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // First Row - Wind Speed and Wind Direction
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Wind Speed Card
            WeatherDetailItemCard(
                icon = Icons.Default.Air,
                label = stringResource(R.string.wind_speed),
                value = "${weatherInfo.windSpeed.roundToInt()} km/h",
                modifier = Modifier.weight(1f),
                position = Position.TOP_LEFT
            )

            // Wind Direction Card
            WeatherDetailItemCard(
                icon = Icons.Default.Explore,
                label = stringResource(R.string.wind_direction),
                value = "${weatherInfo.windDirection}°",
                modifier = Modifier.weight(1f),
                position = Position.TOP_RIGHT
            )
        }

        // Second Row - Feels Like and Precipitation
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Feels Like Card
            WeatherDetailItemCard(
                icon = Icons.Default.Thermostat,
                label = stringResource(R.string.feels_like),
                value = "${weatherInfo.feelsLikeTemperature.roundToInt()}°C",
                modifier = Modifier.weight(1f),
                position = Position.MIDDLE_LEFT
            )

            // Precipitation Card
            WeatherDetailItemCard(
                icon = Icons.Default.WaterDrop,
                label = stringResource(R.string.precipitation),
                value = if (weatherInfo.precipitationAmount > 0) "${weatherInfo.precipitationAmount} mm" else "0 mm",
                modifier = Modifier.weight(1f),
                position = Position.MIDDLE_RIGHT
            )
        }

        // Third Row - Sunrise and Sunset
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Sunrise Card
            WeatherDetailItemCard(
                icon = Icons.Outlined.NightsStay,
                label = stringResource(R.string.sunrise),
                value = "${celestialEvents.sunrise.dateTime.hour.toString().padStart(2, '0')}:${celestialEvents.sunrise.dateTime.minute.toString().padStart(2, '0')}",
                modifier = Modifier.weight(1f),
                position = Position.BOTTOM_LEFT,
                info = celestialEvents.sunrise.diff
            )

            // Sunset Card
            WeatherDetailItemCard(
                icon =  painterResource(R.drawable.routine_24),
                label = stringResource(R.string.sunset),
                value = "${celestialEvents.sunset.dateTime.hour.toString().padStart(2, '0')}:${celestialEvents.sunset.dateTime.minute.toString().padStart(2, '0')}",
                modifier = Modifier.weight(1f),
                position = Position.BOTTOM_RIGHT,
                info = celestialEvents.sunset.diff
            )
        }
    }
}

// Enum with possible positions
enum class Position{
    TOP_LEFT,
    TOP_RIGHT,
    MIDDLE_LEFT,
    MIDDLE_RIGHT,
    BOTTOM_LEFT,
    BOTTOM_RIGHT
}

fun Position.toClip(): RoundedCornerShape {
    return when (this) {
        Position.TOP_LEFT -> RoundedCornerShape(topStart = 28.dp, topEnd = 12.dp, bottomStart = 12.dp, bottomEnd = 12.dp)
        Position.TOP_RIGHT -> RoundedCornerShape(topEnd = 28.dp, topStart = 12.dp, bottomEnd = 12.dp, bottomStart = 12.dp)
        Position.MIDDLE_LEFT -> RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 12.dp, bottomEnd = 12.dp)
        Position.MIDDLE_RIGHT -> RoundedCornerShape(topEnd = 12.dp, topStart = 12.dp, bottomEnd = 12.dp, bottomStart = 12.dp)
        Position.BOTTOM_LEFT -> RoundedCornerShape(bottomStart = 28.dp, topStart = 12.dp, topEnd = 12.dp, bottomEnd = 12.dp)
        Position.BOTTOM_RIGHT -> RoundedCornerShape(bottomEnd = 28.dp, topEnd = 12.dp, topStart = 12.dp, bottomStart = 12.dp)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun WeatherDetailItemCard(
    icon: Any,
    label: String,
    value: String,
    position: Position,
    modifier: Modifier = Modifier,
    info: String? = null
) {

    val fontColor = MaterialTheme.colorScheme.onSurfaceVariant
    val fontScale = LocalDensity.current.fontScale

    // Adjust card height based on font scale
    val cardHeight = when (fontScale) {
        0.85f -> 64.dp
        1.0f -> 72.dp
        1.15f -> 80.dp
        1.3f -> 88.dp
        else -> 96.dp // Default height for larger font scales
    }

    val cardPadding = when {
        fontScale >= 1.0f -> 16.dp
        else -> 12.dp // Adjust padding for smaller font scales
    }

    Log.d("WeatherDetailItemCard", "Font scale: $fontScale, Card height: $cardHeight")

    Card(
        modifier = modifier
            .clip(position.toClip())
            .height(cardHeight),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(cardPadding),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            when (icon) {
                is ImageVector -> {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        modifier = Modifier.size(32.dp),
                        tint = fontColor
                    )
                }
                is androidx.compose.ui.graphics.painter.Painter -> {
                    Icon(
                        painter = icon,
                        contentDescription = label,
                        modifier = Modifier.size(32.dp),
                        tint = fontColor
                    )
                }
            }
            Spacer(modifier = Modifier.width(16.dp))

            // Top row with label and value
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = fontColor,
                    fontWeight = FontWeight.Normal,
                    overflow = TextOverflow.StartEllipsis
                )

                Spacer(modifier = Modifier.weight(1f))

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = value,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = fontColor,
                    )

                    if (info != null) {
                        Text(
                            text = info,
                            style = MaterialTheme.typography.bodySmall,
                            color = fontColor.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }
}