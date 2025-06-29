package pl.paczesny.weather.ui.components

import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier

@Composable
fun RootLayout(modifier: Modifier = Modifier) {

    var selectedItemIndex = rememberSaveable {
        mutableStateOf(0)
    }


    Scaffold(
        bottomBar = {BottomNavBar(
            modifier = modifier,
            selectedItemIndex = selectedItemIndex.value,
            onItemSelected = { index ->
                selectedItemIndex.value = index
            }
        )}
    ) {
        Text(text = "Content goes here")
    }
}