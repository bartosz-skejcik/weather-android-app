package pl.paczesny.weather.domain.weather

import java.time.LocalDateTime

data class HourlyForecastWeatherInfo(
    val dateTime: LocalDateTime,
    val temperature: Double,
    val feelsLikeTemperature: Double,
    val weatherDescription: String,
    val symbolCode: String, // Raw symbol code from API
    val windSpeed: Double,
    val windDirection: Double,
    val precipitationAmount: Double,
    val timeDisplay: String // Display text for time (e.g., "Now", "14:00", etc.)
)