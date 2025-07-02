package pl.paczesny.weather.domain.location

data class Location (
    val id: String,
    val name: String,
    val country: String,
    val region: String,
    val subRegion: String,
)