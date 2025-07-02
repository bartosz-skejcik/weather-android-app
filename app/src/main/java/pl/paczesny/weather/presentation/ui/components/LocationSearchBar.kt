package pl.paczesny.weather.presentation.ui.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import pl.paczesny.weather.domain.location.FavoriteLocation
import pl.paczesny.weather.domain.location.Location
import pl.paczesny.weather.domain.location.LocationSuggestion

@RequiresApi(Build.VERSION_CODES.S)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationSearchBar(
    favoriteLocations: List<FavoriteLocation> = emptyList(),
    locationId: String,
    currentLocationName: String? = null,
    searchBarState: SearchBarState,
    textFieldState: TextFieldState,
    scope: CoroutineScope,
    scrollBehavior: SearchBarScrollBehavior,
    suggestions: List<LocationSuggestion>,
    onSuggestionClick: (LocationSuggestion) -> Unit,
    onSearch: (String) -> Unit,
    onTextChange: (String) -> Unit,
    addToFavorites: () -> Unit,
    removeFromFavorites: (String) -> Unit
) {
    // Debounced text change detection
    LaunchedEffect(textFieldState.text) {
        val currentText = textFieldState.text.toString()

        // Only trigger search if text is not empty and has minimum length
        if (currentText.isNotBlank() && currentText.length >= 2) {
            delay(300) // 300ms debounce delay

            // Check if text hasn't changed during the delay
            if (currentText == textFieldState.text.toString()) {
                onTextChange(currentText)
            }
        } else if (currentText.isEmpty()) {
            // Clear suggestions when text is empty
            onTextChange("")
        }
    }

    val inputField =
        @Composable {
            SearchBarDefaults.InputField(
                modifier = Modifier.fillMaxWidth(0.9f),
                searchBarState = searchBarState,
                textFieldState = textFieldState,
                onSearch = { it
                    scope.launch {
                        searchBarState.animateToCollapsed()
                        onSearch(it)
                    }
                },
                placeholder = { Text(
                    if (currentLocationName.isNullOrEmpty()) "Search for a location..." else currentLocationName,
                ) },
                leadingIcon = {
                    if (searchBarState.currentValue == SearchBarValue.Expanded) {
                        IconButton(
                            onClick = { scope.launch { searchBarState.animateToCollapsed() } }
                        ) {
                            Icon(Icons.AutoMirrored.Default.ArrowBack, contentDescription = "Back")
                        }
                    } else {
                        Icon(Icons.Default.Search, contentDescription = null)
                    }
                },
                trailingIcon = {
                    IconButton(
                        onClick = {
                            val isFavorite = favoriteLocations.any { it.location.id == locationId }
                            if (isFavorite) {
                                removeFromFavorites(locationId)
                            } else {
                                addToFavorites()
                            }
                        }
                    ) {
                        if (favoriteLocations.any { it.location.id == locationId }) {
                            Icon(Icons.Filled.Star, contentDescription = "Remove from Favorites", tint = MaterialTheme.colorScheme.primary)
                        } else {
                            Icon(Icons.Outlined.StarBorder, contentDescription = "Add to Favorites")
                        }
                    }
                },
            )
        }

    TopSearchBar(
        scrollBehavior = scrollBehavior,
        state = searchBarState,
        inputField = inputField,
    )
    ExpandedDockedSearchBar(state = searchBarState, inputField = inputField) {
        LazyColumn {
            items(suggestions.size) { idx ->
                val suggestion = suggestions[idx]
                ListItem(
                    headlineContent = { Text(text = suggestion.name) },
                    supportingContent = { Text(text = "${suggestion.country}, ${suggestion.region}") },
                    modifier = Modifier
                        .clickable {
                            onSuggestionClick(suggestion)
                        }
                        .fillMaxWidth()
                        .padding(vertical = 0.5.dp),
                    colors = ListItemDefaults.colors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    )
                )
            }
        }
    }
}
