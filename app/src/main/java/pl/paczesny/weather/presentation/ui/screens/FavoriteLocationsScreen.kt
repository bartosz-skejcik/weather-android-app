package pl.paczesny.weather.presentation.ui.screens

import coil.compose.AsyncImage
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import pl.paczesny.weather.domain.location.FavoriteLocation
import pl.paczesny.weather.presentation.WeatherState
import kotlin.math.roundToInt

@Composable
fun FavoriteLocationsScreen(
    modifier: Modifier = Modifier,
    state: WeatherState,
    onLocationClick: (String) -> Unit,
) {
    if (state.favoriteLocations.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No favorite locations added yet",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(state.favoriteLocations) { favoriteLocation ->
                FavoriteLocationCard(
                    favoriteLocation = favoriteLocation,
                    onLocationClick = onLocationClick
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FavoriteLocationCard(
    favoriteLocation: FavoriteLocation,
    onLocationClick: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(152.dp)
            .clip(MaterialTheme.shapes.large),
        onClick = { onLocationClick(favoriteLocation.location.id) },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Location name and country
            Column {
                Text(
                    text = favoriteLocation.location.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${favoriteLocation.location.region}, ${favoriteLocation.location.country}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Weather information
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Weather icon
                AsyncImage(
                    model = "https://github.com/metno/weathericons/blob/main/weather/png/${favoriteLocation.weatherForecast.symbolCode}.png?raw=true",
                    contentDescription = favoriteLocation.weatherForecast.symbolCode,
                    modifier = Modifier.size(64.dp)
                )

                // Temperature and description
                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "${favoriteLocation.weatherForecast.temperature.roundToInt()}°",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End
                    )
                    Text(
                        text = favoriteLocation.weatherForecast.weatherDescription,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}