package pl.paczesny.weather.data.dto.celestialeventssignleday

data class CelestialEventsSingleDayData(
    val _links: Links,
    val minutes: List<Minute>,
    val moon: Moon,
    val sun: SunX
)