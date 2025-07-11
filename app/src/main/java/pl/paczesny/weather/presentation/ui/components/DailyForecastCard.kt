package pl.paczesny.weather.presentation.ui.components

import pl.paczesny.weather.R
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import pl.paczesny.weather.domain.weather.DailyWeatherInfo
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.roundToInt

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyForecastCard(
    dailyInfo: DailyWeatherInfo,
    modifier: Modifier = Modifier
) {
    var isExpanded by remember { mutableStateOf(false) }
    val rotationAngle by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = tween(durationMillis = 300),
        label = "arrow_rotation"
    )

    Card(
        modifier = modifier
            .clip(MaterialTheme.shapes.large)
            .clickable { isExpanded = !isExpanded }
            .animateContentSize(
                animationSpec = tween(durationMillis = 300)
            ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            // Main card content
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Date - Using SimpleDateFormat for API compatibility
                Column(modifier = Modifier.weight(1f)) {
                    val dateFormat = SimpleDateFormat("EEEE, MMM dd", Locale.getDefault())
                    val date = Date.from(dailyInfo.date.atStartOfDay().atZone(java.time.ZoneId.systemDefault()).toInstant())

                    val isToday = dailyInfo.date.isEqual(java.time.LocalDate.now())
                    val isTomorrow = dailyInfo.date.isEqual(java.time.LocalDate.now().plusDays(1))

                    Text(
                        text = if (isToday) {
                            stringResource(R.string.today)
                        } else if (isTomorrow) {
                            stringResource(R.string.tomorrow)
                        } else {
                            dateFormat.format(date).split(", ").joinToString(", ") { it -> it.replaceFirstChar { it.uppercase() } }
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(dailyInfo.weatherDescription),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    Text(
                        text = "${dailyInfo.maxTemperature.roundToInt()}°",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${dailyInfo.minTemperature.roundToInt()}°",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))
                Box(modifier = Modifier.height(38.dp).width(2.dp).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)))
                Spacer(modifier = Modifier.width(8.dp))

                AsyncImage(
                    model = "https://github.com/metno/weathericons/blob/main/weather/png/${dailyInfo.symbolCode}.png?raw=true",
                    contentDescription = stringResource(dailyInfo.weatherDescription),
                    modifier = Modifier.size(56.dp),
                    contentScale = ContentScale.Fit
                )

                Spacer(modifier = Modifier.width(8.dp))

                // Dropdown arrow - always show for consistent layout
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = if (isExpanded) "Collapse" else "Expand",
                    modifier = Modifier
                        .size(24.dp)
                        .rotate(rotationAngle),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Hourly forecast table (shown when expanded)
            if (isExpanded) {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                )

                HourlyForecastTable(
                    hourlyForecast = dailyInfo.hourlyForecast,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
        }
    }
}
