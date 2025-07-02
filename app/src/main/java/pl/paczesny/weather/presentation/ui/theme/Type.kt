package pl.paczesny.weather.presentation.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import pl.paczesny.weather.R

val productFontFamily = FontFamily(
    Font(R.font.productsans_black, FontWeight.Black),
    Font(R.font.productsans_bold, FontWeight.Bold),
    Font(R.font.productsans_regular, FontWeight.Normal),
    Font(R.font.productsans_thin, FontWeight.Thin),
    Font(R.font.productsans_light, FontWeight.Light),
    Font(R.font.productsans_medium, FontWeight.Medium),
)

// Set of Material typography styles to start with
val Typography = Typography().run {
    copy(
        displayLarge = displayLarge.copy(fontFamily = productFontFamily),
        displayMedium = displayMedium.copy(fontFamily = productFontFamily),
        displaySmall = displaySmall.copy(fontFamily = productFontFamily),
        headlineLarge = headlineLarge.copy(fontFamily = productFontFamily),
        headlineMedium = headlineMedium.copy(fontFamily = productFontFamily),
        headlineSmall = headlineSmall.copy(fontFamily = productFontFamily),
        titleLarge = titleLarge.copy(fontFamily = productFontFamily),
        titleMedium = titleMedium.copy(fontFamily = productFontFamily),
        titleSmall = titleSmall.copy(fontFamily = productFontFamily),
        bodyLarge = bodyLarge.copy(fontFamily = productFontFamily),
        bodyMedium = bodyMedium.copy(fontFamily = productFontFamily),
        bodySmall = bodySmall.copy(fontFamily = productFontFamily),
        labelLarge = labelLarge.copy(fontFamily = productFontFamily),
        labelMedium = labelMedium.copy(fontFamily = productFontFamily),
        labelSmall = labelSmall.copy(fontFamily = productFontFamily)
    )
}