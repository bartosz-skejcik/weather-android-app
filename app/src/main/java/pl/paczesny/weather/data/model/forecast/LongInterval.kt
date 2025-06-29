package pl.paczesny.weather.data.model.forecast

import pl.paczesny.weather.data.model.common.Precipitation

data class LongInterval(
    val cloudCover: CloudCover,
    val dewPoint: DewPoint,
    val end: String,
    val feelsLike: FeelsLike,
    val humidity: Humidity,
    val nominalEnd: String,
    val nominalStart: String,
    val precipitation: Precipitation,
    val pressure: Pressure,
    val start: String,
    val symbol: Symbol,
    val symbolCode: SymbolCode,
    val temperature: Temperature,
    val uvIndex: UvIndex,
    val wind: WindX
)