package pl.paczesny.weather.domain.weather

import java.time.LocalDateTime

data class WeatherInfo(
    val currentForecast: HourlyForecastWeatherInfo,
    val todayHourlyForecast: List<HourlyForecastWeatherInfo>,
    val dailyForecast: List<DailyWeatherInfo>,
    val celestialEventsForToday: CelestialEvents,
    val lastUpdated: LocalDateTime
)
