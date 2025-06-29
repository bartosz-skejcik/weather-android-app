package pl.paczesny.weather.data.model.forecast

import pl.paczesny.weather.data.model.common.Links
import pl.paczesny.weather.data.model.common.Status

// url: https://www.yr.no/api/v0/locations/<location-id-from-suggestion-response>/forecast

data class ForecastData(
    val _links: Links,
    val created: String,
    val dayIntervals: List<DayInterval>,
    val longIntervals: List<LongInterval>,
    val shortIntervals: List<ShortInterval>,
    val status: Status,
    val update: String,
    val uv: Uv
)