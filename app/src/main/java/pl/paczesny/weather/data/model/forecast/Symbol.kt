package pl.paczesny.weather.data.model.forecast

data class Symbol(
    val clouds: Int,
    val n: Int,
    val precip: Int,
    val precipPhase: String,
    val sunup: Boolean,
    val `var`: String
)