package pl.paczesny.weather.data.dto.celestialeventssignleday

data class Moon(
    val bodyState: String,
    val events: List<Event>,
    val illuminationPercentage: Double,
    val nextFullMoon: String,
    val nextLunarEclipse: NextLunarEclipse,
    val nextNewMoon: String,
    val now: Now,
    val phase: Phase,
    val rotation: Double,
    val shadow: Shadow
)