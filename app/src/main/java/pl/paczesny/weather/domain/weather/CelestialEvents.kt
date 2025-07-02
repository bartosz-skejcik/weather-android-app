package pl.paczesny.weather.domain.weather

import java.time.LocalDateTime

data class CelestialEvents(
    val sunrise: Event,
    val sunset: Event,
)

data class Event(
    val dateTime: LocalDateTime,
    val diff: String, // Difference from current time
)
