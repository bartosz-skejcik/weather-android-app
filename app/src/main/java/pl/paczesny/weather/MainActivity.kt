package pl.paczesny.weather

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import dagger.hilt.android.AndroidEntryPoint
import pl.paczesny.weather.presentation.WeatherViewModel
import pl.paczesny.weather.presentation.ui.components.RootLayout
import pl.paczesny.weather.presentation.ui.theme.WeatherTheme

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var permissionLauncher: ActivityResultLauncher<Array<String>>
    private lateinit var viewModel: WeatherViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        // Set up permission launcher BEFORE setContent
        permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            viewModel.loadWeatherInfo()
        }

        setContent {
            WeatherTheme {
                viewModel = hiltViewModel()

                // Request permissions when the composable is first created
                androidx.compose.runtime.LaunchedEffect(Unit) {
                    permissionLauncher.launch(arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                    ))
                }

                RootLayout(viewModel = viewModel)
            }
        }
    }
}