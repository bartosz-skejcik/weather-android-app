package pl.paczesny.weather.data.dto.celestialeventssignleday

data class Now(
    val azimuth: Double,
    val azimuthLabelLong: String,
    val azimuthLabelShort: String,
    val elevation: Double,
    val time: String,
    val type: String
)