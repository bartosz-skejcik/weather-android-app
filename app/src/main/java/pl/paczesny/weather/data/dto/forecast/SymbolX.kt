package pl.paczesny.weather.data.dto.forecast

data class SymbolX(
    val clouds: Int,
    val n: Int,
    val precip: Int,
    val sunup: Boolean,
    val `var`: String
)