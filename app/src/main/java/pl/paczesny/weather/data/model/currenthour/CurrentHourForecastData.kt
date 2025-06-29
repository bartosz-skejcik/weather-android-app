package pl.paczesny.weather.data.model.currenthour

import pl.paczesny.weather.data.model.common.Links
import pl.paczesny.weather.data.model.common.Precipitation
import pl.paczesny.weather.data.model.common.Status

// url: https://www.yr.no/api/v0/locations/<location-id-from-suggestion-response>/forecast/currenthour

data class CurrentHourForecastData(
    val _links: Links,
    val created: String,
    val precipitation: Precipitation,
    val status: Status,
    val symbolCode: SymbolCode,
    val temperature: Temperature,
    val wind: Wind
)