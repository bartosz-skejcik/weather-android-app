package pl.paczesny.weather.data.model.suggestion

// url: https://www.yr.no/api/v0/locations/suggest?language=en&q=war

data class SuggestionData(
    val _embedded: Embedded,
    val _links: LinksX,
    val totalResults: Int
)