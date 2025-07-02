package pl.paczesny.weather.data.dto.forecast

data class ShortInterval(
    val cloudCover: CloudCover?,
    val dewPoint: DewPoint?,
    val end: String,
    val feelsLike: FeelsLike?,
    val humidity: Humidity?,
    val precipitation: PrecipitationXX?,
    val pressure: Pressure?,
    val start: String?,
    val symbol: SymbolX?,
    val symbolCode: SymbolCode?,
    val temperature: TemperatureXX?,
    val uvIndex: UvIndexX?,
    val wind: WindX?
)