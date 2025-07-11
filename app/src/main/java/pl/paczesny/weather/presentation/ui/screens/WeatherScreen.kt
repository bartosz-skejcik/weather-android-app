package pl.paczesny.weather.presentation.ui.screens

import pl.paczesny.weather.R
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import pl.paczesny.weather.domain.location.FavoriteCategory
import pl.paczesny.weather.presentation.WeatherState
import pl.paczesny.weather.presentation.ui.components.CurrentWeatherCard
import pl.paczesny.weather.presentation.ui.components.DailyForecastCard
import pl.paczesny.weather.presentation.ui.components.FavoriteCategoryFab
import pl.paczesny.weather.presentation.ui.components.HourlyForecastItem
import pl.paczesny.weather.presentation.ui.components.WeatherDetailsCard
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(
    modifier: Modifier = Modifier,
    state: WeatherState,
    onRefresh: () -> Unit,
    onUpdateFavoriteCategory: (String, FavoriteCategory) -> Unit = { _, _ -> }
) {

    val pulltoRefreshState = rememberPullToRefreshState()

    val currentLocationId = state.location?.id
    val favoriteLocation = state.favoriteLocations.find { it.location.id == currentLocationId }
    val isFavorite = favoriteLocation != null

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        when {
            state.isLoading && state.weatherInfo == null -> {
                // Show loading indicator only when there's no existing data
                CircularWavyProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            state.error != null && state.weatherInfo == null -> {
                // Show error only when there's no existing data
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Error",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = state.error,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            state.weatherInfo != null -> {
                PullToRefreshBox(
                    isRefreshing = state.isLoading,
                    onRefresh = { onRefresh() },
                    state = pulltoRefreshState,
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {

                        // Current Weather Card
                        item {
                            CurrentWeatherCard(
                                weatherInfo = state.weatherInfo.currentForecast,
                            )
                        }

                        // Weather Details
                        item {
                            WeatherDetailsCard(
                                weatherInfo = state.weatherInfo.currentForecast,
                                celestialEvents = state.weatherInfo.celestialEventsForToday,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        // Hourly Forecast
                        if (state.weatherInfo.todayHourlyForecast.isNotEmpty()) {
                            item {
                                Text(
                                    text = stringResource(R.string.hourly_forecast),
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            item {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    items(state.weatherInfo.todayHourlyForecast.take(12)) { hourlyInfo ->
                                        HourlyForecastItem(
                                            hourlyInfo = hourlyInfo,
                                            modifier = Modifier.width(80.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Daily Forecast
                        if (state.weatherInfo.dailyForecast.isNotEmpty()) {
                            item {
                                Text(
                                    text = stringResource(R.string.seven_day_forecast),
                                    style = MaterialTheme.typography.titleMedium,
                                )
                            }
                            items(state.weatherInfo.dailyForecast) { dailyInfo ->
                                DailyForecastCard(
                                    dailyInfo = dailyInfo,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        // Last Updated - Using Calendar for API compatibility
                        item {
                            val calendar = Calendar.getInstance()
                            // Convert LocalDateTime to Calendar for compatibility
                            val hour = state.weatherInfo.lastUpdated.hour
                            val minute = state.weatherInfo.lastUpdated.minute
                            val day = state.weatherInfo.lastUpdated.dayOfMonth
                            val month = state.weatherInfo.lastUpdated.monthValue - 1 // Calendar months are 0-based
                            val year = state.weatherInfo.lastUpdated.year

                            calendar.set(year, month, day, hour, minute)
                            val dateFormat = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
                            val formattedDate = dateFormat.format(calendar.time)

                            Text(
                                text = "Last updated: $formattedDate",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }

        // FAB for changing favorite category (only shown if location is favorited)
        if (isFavorite && favoriteLocation != null) {
            FavoriteCategoryFab(
                currentCategory = favoriteLocation.category,
                onCategorySelected = { category ->
                    onUpdateFavoriteCategory(currentLocationId!!, category)
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            )
        }
    }
}