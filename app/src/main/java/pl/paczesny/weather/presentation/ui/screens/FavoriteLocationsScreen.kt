package pl.paczesny.weather.presentation.ui.screens

import pl.paczesny.weather.R
import coil.compose.AsyncImage
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import pl.paczesny.weather.domain.location.FavoriteCategory
import pl.paczesny.weather.domain.location.FavoriteLocation
import pl.paczesny.weather.presentation.WeatherState
import kotlin.math.roundToInt

@Composable
fun FavoriteLocationsScreen(
    modifier: Modifier = Modifier,
    state: WeatherState,
    onLocationClick: (String) -> Unit,
    onAddLocationClick: () -> Unit = {},
) {
    var selectedCategory by remember { mutableStateOf<FavoriteCategory?>(null) }

    // Filter locations based on selected category
    val filteredLocations = if (selectedCategory != null) {
        state.favoriteLocations.filter { it.category == selectedCategory }
    } else {
        state.favoriteLocations
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Filter chips
            if (state.favoriteLocations.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // "All" chip
                    item {
                        FilterChip(
                            onClick = { selectedCategory = null },
                            label = { Text(stringResource(R.string.category_all)) },
                            selected = selectedCategory == null
                        )
                    }

                    // Category chips (only show categories that have locations)
                    val availableCategories = state.favoriteLocations
                        .map { it.category }
                        .distinct()
                        .sortedBy { it.ordinal }

                    items(availableCategories) { category ->
                        FilterChip(
                            onClick = { selectedCategory = category },
                            label = { Text(stringResource(category.displayNameRes)) },
                            selected = selectedCategory == category
                        )
                    }
                }
            }

            // Content
            if (filteredLocations.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (state.favoriteLocations.isEmpty()) {
                            "No favorite locations added yet"
                        } else {
                            "No locations found for ${selectedCategory?.let { stringResource(it.displayNameRes) }}"
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredLocations) { favoriteLocation ->
                        FavoriteLocationCard(
                            favoriteLocation = favoriteLocation,
                            onLocationClick = onLocationClick
                        )
                    }
                }
            }
        }

        // FAB positioned at bottom right
        ExtendedFloatingActionButton(
            onClick = onAddLocationClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            icon = {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.fab_add_location)
                )
            },
            text = {
                Text(stringResource(R.string.fab_add_location))
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FavoriteLocationCard(
    favoriteLocation: FavoriteLocation,
    onLocationClick: (String) -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(152.dp)
            .clip(MaterialTheme.shapes.large),
//            .border(2.dp, getCategoryCardColor(favoriteLocation.category), MaterialTheme.shapes.large),
        onClick = { onLocationClick(favoriteLocation.location.id) },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Location name and country
            Column {
                Row(verticalAlignment = Alignment.Bottom) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Location Icon",
                        modifier = Modifier
                            .size(27.dp)
                            .padding(end = 2.dp),
                        tint = getCategoryCardColor(favoriteLocation.category)
                    )
                    Text(
                        text = favoriteLocation.location.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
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
                        text = stringResource(favoriteLocation.weatherForecast.weatherDescription),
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

@Composable
private fun getCategoryCardColor(category: FavoriteCategory): Color {
    return when (category) {
        FavoriteCategory.DEFAULT -> MaterialTheme.colorScheme.onSurface
        FavoriteCategory.HOME -> MaterialTheme.colorScheme.primary
        FavoriteCategory.FAMILY -> MaterialTheme.colorScheme.secondary
        FavoriteCategory.VACATION -> MaterialTheme.colorScheme.tertiary
    }
}
