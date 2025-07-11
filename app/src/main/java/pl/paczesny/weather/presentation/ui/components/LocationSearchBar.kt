package pl.paczesny.weather.presentation.ui.components

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import pl.paczesny.weather.domain.location.FavoriteLocation
import pl.paczesny.weather.domain.location.LocationSuggestion


@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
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
    removeFromFavorites: (String) -> Unit,
    isAddLocationMode: Boolean = false,
    onBackClick: (() -> Unit)? = null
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

    // Auto-expand search bar when in add location mode, collapse when exiting
    LaunchedEffect(isAddLocationMode) {
        if (isAddLocationMode) {
            searchBarState.animateToExpanded()
        } else {
            // Collapse search bar when exiting add location mode
            searchBarState.animateToCollapsed()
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
                    IconButton(
                        onClick = {
                            if (searchBarState.currentValue == SearchBarValue.Expanded) {
                                scope.launch {
                                    textFieldState.clearText()
                                    if (isAddLocationMode && onBackClick != null) {
                                        onBackClick()
                                    } else {
                                        searchBarState.animateToCollapsed()
                                    }
                                }
                            }
                        }
                    ) {
                        Crossfade(targetState = searchBarState.currentValue == SearchBarValue.Expanded) { isExpanded ->
                            if (isExpanded) {
                                Icon(Icons.AutoMirrored.Default.ArrowBack, contentDescription = "Back")
                            } else {
                                Icon(Icons.Default.Search, contentDescription = null)
                            }
                        }
                    }
                },
                trailingIcon = {
                    if (!isAddLocationMode) {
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
                    }
                },
            )
        }

    TopSearchBar(
        scrollBehavior = scrollBehavior,
        state = searchBarState,
        inputField = inputField,
    )
    ExpandedFullScreenSearchBar(state = searchBarState, inputField = inputField) {
        LazyColumn {
            items(suggestions.size) { idx ->
                val suggestion = suggestions[idx]
                ListItem(
                    leadingContent = {
                        AsyncImage(
                            model = "https://flagsapi.com/${suggestion.countryId}/flat/64.png",
                            contentDescription = null,
                            // make the image a circle
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .graphicsLayer(scaleX = 1.6f, scaleY = 1.6f),
                            contentScale = ContentScale.FillBounds
                        )
                    },
                    headlineContent = { Text(text = suggestion.name) },
                    supportingContent = { Text(text = "${suggestion.country}, ${suggestion.region}") },
                    modifier = Modifier
                        .clickable {
                            onSuggestionClick(suggestion)
                        }
                        .fillMaxWidth()
                        .padding(vertical = 0.5.dp),
                    colors = ListItemDefaults.colors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    )
                )
            }
        }
    }
}