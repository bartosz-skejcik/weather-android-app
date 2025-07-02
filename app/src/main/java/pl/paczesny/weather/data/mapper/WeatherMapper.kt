package pl.paczesny.weather.data.mapper

import android.os.Build
import androidx.annotation.RequiresApi
import pl.paczesny.weather.data.dto.celestialeventssignleday.CelestialEventsSingleDayData
import pl.paczesny.weather.data.dto.currenthour.CurrentHourForecastData
import pl.paczesny.weather.data.dto.currenthour.SymbolCode
import pl.paczesny.weather.data.dto.forecast.*
import pl.paczesny.weather.domain.weather.CelestialEvents
import pl.paczesny.weather.domain.weather.HourlyForecastWeatherInfo
import pl.paczesny.weather.domain.weather.DailyWeatherInfo
import pl.paczesny.weather.domain.weather.Event
import pl.paczesny.weather.domain.weather.WeatherInfo
import java.time.LocalDateTime
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.Duration
import kotlin.math.abs

@RequiresApi(Build.VERSION_CODES.O)
fun CurrentHourForecastData.toHourlyForecastWeatherInfo(): HourlyForecastWeatherInfo {
    val dateTime = LocalDateTime.parse(created, DateTimeFormatter.ISO_DATE_TIME)
    return HourlyForecastWeatherInfo(
        // convert `created` field (string) to LocalDateTime
        dateTime = dateTime,
        temperature = temperature.value,
        feelsLikeTemperature = temperature.feelsLike,
        weatherDescription = symbolCode.toReadableDescription(),
        symbolCode = symbolCode.next1Hour, // Store raw symbol code
        windSpeed = wind.speed,
        windDirection = wind.direction.toDouble(), // Convert Int to Double
        precipitationAmount = precipitation.value,
        timeDisplay = "Now" // Current hour always shows "Now"
    )
}

@RequiresApi(Build.VERSION_CODES.O)
fun ForecastData.toDailyWeatherInfoList(): List<DailyWeatherInfo> {
    val hourlyForecast = this.toHourlyForecastWeatherInfoList()

    return dayIntervals.map { dayInterval ->
        dayInterval.toDailyWeatherInfo(hourlyForecast)
    }
}

@RequiresApi(Build.VERSION_CODES.O)
fun DayInterval.toDailyWeatherInfo(hourlyForecast: List<HourlyForecastWeatherInfo> = emptyList()): DailyWeatherInfo {
    val date = LocalDate.parse(start.substring(0, 10)) // Extract date from ISO string

    // Filter hourly forecasts for this specific day
    val dayHourlyForecast = hourlyForecast.filter { hourlyInfo ->
        hourlyInfo.dateTime.toLocalDate() == date
    }

    return DailyWeatherInfo(
        date = date,
        minTemperature = temperature.min,
        maxTemperature = temperature.max,
        symbolCode = twentyFourHourSymbol, // Store raw symbol code
        weatherDescription = SymbolCodeToReadableDescription(twentyFourHourSymbol),
        precipitationAmount = precipitation.value,
        precipitationProbability = 0.0, // Not available in the API response, setting to 0
        hourlyForecast = dayHourlyForecast
    )
}

@RequiresApi(Build.VERSION_CODES.O)
fun ForecastData.toHourlyForecastWeatherInfoList(): List<HourlyForecastWeatherInfo> {
    return shortIntervals.mapNotNull { shortInterval ->
        shortInterval.toHourlyForecastWeatherInfo()
    }
}

@RequiresApi(Build.VERSION_CODES.O)
fun CelestialEventsSingleDayData.toCelestialEvents(): CelestialEvents {
    val sunriseEvent = this.sun.events.first { it.type == "sunrise" }
    val sunsetEvent = this.sun.events.first { it.type == "sunset" }

    val sunriseDateTime = LocalDateTime.parse(sunriseEvent.time, DateTimeFormatter.ISO_DATE_TIME)
    val sunsetDateTime = LocalDateTime.parse(sunsetEvent.time, DateTimeFormatter.ISO_DATE_TIME)

    return CelestialEvents(
        sunrise = Event(
            dateTime = sunriseDateTime,
            diff = formatTimeDifference(sunriseDateTime)
        ),
        sunset = Event(
            dateTime = sunsetDateTime,
            diff = formatTimeDifference(sunsetDateTime)
        )
    )
}

@RequiresApi(Build.VERSION_CODES.O)
private fun formatTimeDifference(eventTime: LocalDateTime): String {
    val now = LocalDateTime.now()
    val duration = Duration.between(now, eventTime)
    val totalMinutes = duration.toMinutes()

    return when {
        abs(totalMinutes) < 1 -> "now"
        totalMinutes > 0 -> {
            // Future event
            when {
                totalMinutes < 60 -> "in ${totalMinutes}m"
                totalMinutes < 1440 -> "in ${totalMinutes / 60}h"
                else -> "in ${totalMinutes / 1440}d"
            }
        }
        else -> {
            // Past event
            val absTotalMinutes = abs(totalMinutes)
            when {
                absTotalMinutes < 60 -> "${absTotalMinutes}m ago"
                absTotalMinutes < 1440 -> "${absTotalMinutes / 60}h ago"
                else -> "${absTotalMinutes / 1440}d ago"
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
fun ShortInterval.toHourlyForecastWeatherInfo(): HourlyForecastWeatherInfo? {
    // Some intervals in the forecast might not have complete data
    // Check if we have all required fields
    if (start == null || temperature == null || feelsLike == null ||
        wind == null || precipitation == null || symbolCode == null) {
        return null
    }

    return try {
        val dateTime = LocalDateTime.parse(start, DateTimeFormatter.ISO_DATE_TIME)
        HourlyForecastWeatherInfo(
            dateTime = dateTime,
            temperature = temperature.value,
            feelsLikeTemperature = feelsLike.value,
            weatherDescription = symbolCode.toReadableDescription().next1Hour,
            symbolCode = symbolCode.next1Hour, // Store raw symbol code
            windSpeed = wind.speed,
            windDirection = wind.direction.toDouble(), // Convert Int to Double
            precipitationAmount = precipitation.value.toDouble(), // Convert from Int to Double
            timeDisplay = dateTime.format(DateTimeFormatter.ofPattern("HH:mm")) // Will be updated later if it's the current hour
        )
    } catch (_: Exception) {
        null // Return null if parsing fails or data is incomplete
    }
}

@RequiresApi(Build.VERSION_CODES.O)
fun createWeatherInfo(
    currentHourData: CurrentHourForecastData,
    forecastData: ForecastData,
    celestialEvents: CelestialEventsSingleDayData
): WeatherInfo {
    val currentForecast = currentHourData.toHourlyForecastWeatherInfo()
    val hourlyForecast = forecastData.toHourlyForecastWeatherInfoList()
    val dailyForecast = forecastData.toDailyWeatherInfoList()
    val celestialEventsForToday = celestialEvents.toCelestialEvents()

    // Filter next 24 hours from current time
    val now = currentForecast.dateTime
    val next24Hours = now.plusHours(24)
    val todayHourlyForecast = hourlyForecast.filter {
        it.dateTime.isAfter(now) && it.dateTime.isBefore(next24Hours)
    }

    // Find the closest upcoming hour and set it to "Now" if it's within the next hour
    val updatedHourlyForecast = if (todayHourlyForecast.isNotEmpty()) {
        val closestForecast = todayHourlyForecast.first() // First item is closest to now
        val currentHour = now.withMinute(0).withSecond(0).withNano(0)
        val nextHour = currentHour.plusHours(1)
        val hourAfterNext = nextHour.plusHours(1)

        // If the closest forecast is for the next hour (within 1 hour from now), show "Now"
        if (closestForecast.dateTime.isAfter(currentHour) && closestForecast.dateTime.isBefore(hourAfterNext)) {
            val updatedClosest = closestForecast.copy(timeDisplay = "Now")
            listOf(updatedClosest) + todayHourlyForecast.drop(1)
        } else {
            todayHourlyForecast
        }
    } else {
        todayHourlyForecast
    }

    return WeatherInfo(
        currentForecast = currentForecast,
        todayHourlyForecast = updatedHourlyForecast,
        dailyForecast = dailyForecast,
        celestialEventsForToday = celestialEventsForToday,
        lastUpdated = LocalDateTime.parse(forecastData.update, DateTimeFormatter.ISO_DATE_TIME)
    )
}

fun SymbolCode.toReadableDescription(): String {
    return SymbolCodeToReadableDescription(next1Hour)
}

fun pl.paczesny.weather.data.dto.forecast.SymbolCode.toReadableDescription(): pl.paczesny.weather.data.dto.forecast.SymbolCode {
    val descriptions = listOf(
        next1Hour,
        next6Hours,
        next12Hours
    ).map { symbol ->
        SymbolCodeToReadableDescription(symbol)
    }

    return pl.paczesny.weather.data.dto.forecast.SymbolCode(
        next1Hour = descriptions[0],
        next6Hours = descriptions[1],
        next12Hours = descriptions[2]
    )
}

fun SymbolCodeToReadableDescription(symbolCode: String): String {
    return when (symbolCode) {
        "clearsky_night" -> "Clear"
        "clearsky_day" -> "Clear"
        "fair_day" -> "Fair weather"
        "partlycloudy_day" -> "Partly cloudy"
        "partlycloudy_night" -> "Partly cloudy"
        "lightrainshowers_day" -> "Light rain showers"
        "lightrainshowers_night" -> "Light rain showers"
        "lightrain" -> "Light rain"
        "cloudy" -> "Cloudy"
        else -> symbolCode.split("_").joinToString(" ") { it.replaceFirstChar { char -> char.uppercase() } }
    }
}