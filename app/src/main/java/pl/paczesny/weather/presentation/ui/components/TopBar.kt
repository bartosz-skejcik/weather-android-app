package pl.paczesny.weather.presentation.ui.components

import android.annotation.SuppressLint
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBarScrollBehavior
import androidx.compose.material3.SearchBarState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import pl.paczesny.weather.R
import pl.paczesny.weather.domain.location.Location
import pl.paczesny.weather.domain.location.LocationSuggestion
import pl.paczesny.weather.presentation.WeatherState

@RequiresApi(Build.VERSION_CODES.S)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar(
    state: WeatherState,
    currentScreenIndex: Int,
    textFieldState: TextFieldState,
    searchBarState: SearchBarState,
    scope: CoroutineScope,
    scrollBehavior: SearchBarScrollBehavior,
    suggestions: List<LocationSuggestion>,
    onSuggestionClick: (LocationSuggestion) -> Unit,
    onSearch: (String) -> Unit,
    onTextChange: (String) -> Unit,
    addToFavorites: () -> Unit,
    removeFromFavorites: (String) -> Unit,
    isAddLocationMode: Boolean = false,
    onAddLocationModeChange: (Boolean) -> Unit = {}
) {
    val ScrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())

    // Show search bar when in add location mode or on the main weather screen
    if (currentScreenIndex == 0 || isAddLocationMode) {
        LocationSearchBar(
            favoriteLocations = state.favoriteLocations,
            locationId = state.location?.id ?: "",
            currentLocationName = if (isAddLocationMode)
                stringResource(R.string.search_add_favorite_location)
            else if (state.location != null)
                "${state.location.name}, ${state.location.country}"
            else
                "Weather",
            textFieldState = textFieldState,
            searchBarState = searchBarState,
            scope = scope,
            scrollBehavior = scrollBehavior,
            suggestions = suggestions,
            onSuggestionClick = { suggestion ->
                onSuggestionClick(suggestion)
                if (isAddLocationMode) {
                    onAddLocationModeChange(false)
                }
            },
            onSearch = onSearch,
            onTextChange = onTextChange,
            addToFavorites = addToFavorites,
            removeFromFavorites = removeFromFavorites,
            isAddLocationMode = isAddLocationMode,
            onBackClick = if (isAddLocationMode) {
                { onAddLocationModeChange(false) }
            } else null
        )
    } else {
        CenterAlignedTopAppBar(
            title = {
                when (currentScreenIndex) {
                    0 -> Text(state.location?.let { "${it.name}, ${it.country}" } ?: "Weather")
                    1 -> Text(stringResource(R.string.favorites))
                    else -> Text(stringResource(R.string.settings))
                }
            },
            scrollBehavior = ScrollBehavior,
            actions = {
                if (currentScreenIndex == 0) {
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    }
                }
            }
        )
    }
}
