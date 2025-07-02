package pl.paczesny.weather.data.dto.celestialeventssignleday

data class Event(
    val azimuth: Double,
    val azimuthLabelLong: String,
    val azimuthLabelShort: String,
    val elevation: Double,
    val time: String,
    val type: String
)