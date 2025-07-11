package pl.paczesny.weather.presentation.ui.components

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import kotlinx.coroutines.launch
import pl.paczesny.weather.data.mapper.toLocation
import pl.paczesny.weather.presentation.WeatherViewModel
import pl.paczesny.weather.presentation.ui.screens.FavoriteLocationsScreen
import pl.paczesny.weather.presentation.ui.screens.SettingsScreen
import pl.paczesny.weather.presentation.ui.screens.WeatherScreen

@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.S)
@Composable
fun RootLayout(
    viewModel: WeatherViewModel
) {

    var selectedItemIndex by rememberSaveable { mutableIntStateOf(0) }
    val textFieldState = rememberTextFieldState()
    val searchBarState = rememberSearchBarState()
    val scope = rememberCoroutineScope()
    val scrollBehavior = SearchBarDefaults.enterAlwaysSearchBarScrollBehavior()
    val suggestions = viewModel.state.suggestions


    Log.d("RootLayout", "State: ${viewModel.state}")

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopBar(
                state = viewModel.state,
                currentScreenIndex = selectedItemIndex,
                textFieldState = textFieldState,
                searchBarState = searchBarState,
                scope = scope,
                scrollBehavior = scrollBehavior,
                suggestions = suggestions,
                onSuggestionClick = { suggestion ->
                    Log.d("RootLayout", "onSuggestionClick called with: $suggestion")
                    viewModel.updateLocation(suggestion.toLocation())
                    viewModel.reloadWeatherInfo(suggestion.id)

                    textFieldState.clearText()
                    scope.launch {
                        searchBarState.animateToCollapsed()
                    }
                },
                onSearch = { query ->
                    Log.d("RootLayout", "onSearch called with query: $query")
                    if (query.isNotBlank()) {
                        val firstSuggestion = suggestions.firstOrNull { it.name.contains(query, ignoreCase = true) }
                        if (firstSuggestion != null) {
                            Log.d("RootLayout", "First suggestion found: $firstSuggestion")
                            viewModel.updateLocation(firstSuggestion.toLocation())
                            viewModel.reloadWeatherInfo(firstSuggestion.id)
                        } else {
                            Log.d("RootLayout", "No suggestions found for query: $query")
                        }
                    } else {
                        viewModel.clearSuggestions()
                    }
                    textFieldState.clearText()
                    scope.launch {
                        searchBarState.animateToCollapsed()
                    }
                },
                onTextChange = { text ->
                    Log.d("RootLayout", "onTextChange called with text: $text")
                    viewModel.getSuggestions(text)
                },
                addToFavorites = {
                    Log.d("RootLayout", "Adding current location to favorites")
                    val location = viewModel.state.location
                    if (location == null) {
                        Log.w("RootLayout", "No location to add to favorites")
                        return@TopBar
                    }
                    viewModel.addToFavorites(location)
                },
                removeFromFavorites = { locationId ->
                    Log.d("RootLayout", "Removing location from favorites: $locationId")
                    viewModel.removeFromFavorites(locationId)
                }
            )
        },
        bottomBar = {
            BottomNavBar(
                modifier = Modifier,
                selectedItemIndex = selectedItemIndex,
                onItemSelected = { index ->
                    selectedItemIndex = index
                }
            )
        }
    ) { contentPadding ->
        when (selectedItemIndex) {
            0 -> WeatherScreen(
                modifier = Modifier.padding(contentPadding),
                state = viewModel.state,
                onRefresh = { viewModel.reloadWeatherInfo() },
                onUpdateFavoriteCategory = { locationId, category ->
                    Log.d("RootLayout", "Updating favorite category for location $locationId to $category")
                    viewModel.updateFavoriteCategory(locationId, category)
                }
            )
            1 -> FavoriteLocationsScreen(
                modifier = Modifier.padding(contentPadding),
                state = viewModel.state,
                onLocationClick = { locationId ->
                    // Navigate to home screen and load weather for selected location
                    selectedItemIndex = 0
                    viewModel.loadWeatherForLocation(locationId)
                }
            )
            2 -> SettingsScreen(
                onNavigateBack = { selectedItemIndex = 0 }
            )
            else -> Text("Not implemented yet")
        }
    }
}