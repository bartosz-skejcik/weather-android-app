package pl.paczesny.weather.data.dto.celestialeventssignleday

data class SunX(
    val differenceFromSolstice: DifferenceFromSolstice,
    val differenceFromYesterday: Int,
    val events: List<Event>,
    val lengthOfDay: Int,
    val nextSolarEclipse: NextSolarEclipse,
    val nowIndex: Int
)