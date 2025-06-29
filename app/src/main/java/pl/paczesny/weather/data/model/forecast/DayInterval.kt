package pl.paczesny.weather.data.model.forecast

import pl.paczesny.weather.data.model.common.Precipitation

data class DayInterval(
    val end: String,
    val precipitation: Precipitation,
    val sixHourSymbols: List<String>,
    val start: String,
    val symbolConfidence: String,
    val temperature: Temperature,
    val twelveHourSymbols: List<String>,
    val twentyFourHourSymbol: String,
    val wind: Wind
)