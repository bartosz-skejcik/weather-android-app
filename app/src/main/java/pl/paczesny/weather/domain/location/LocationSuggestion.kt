package pl.paczesny.weather.domain.location

data class LocationSuggestion (
    val id: String,
    val name: String,
    val country: String,
    val countryId: String,
    val timeZone: String,
    val region: String?,
    val subRegion: String?,
    val latitude: Double,
    val longitude: Double,
)