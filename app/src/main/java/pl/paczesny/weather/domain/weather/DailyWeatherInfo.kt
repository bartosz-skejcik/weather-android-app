package pl.paczesny.weather.domain.weather

import java.time.LocalDate

data class DailyWeatherInfo(
    val date: LocalDate,
    val minTemperature: Double,
    val maxTemperature: Double,
    val symbolCode: String, // Raw symbol code from API
    val weatherDescription: String,
    val precipitationAmount: Double,
    val precipitationProbability: Double,
    val hourlyForecast: List<HourlyForecastWeatherInfo> = emptyList()
)
