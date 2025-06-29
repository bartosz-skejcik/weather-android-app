package pl.paczesny.weather.data.model.suggestion

data class Links(
    val cameras: Cameras,
    val celestialevents: Celestialevents,
    val currenthour: Currenthour,
    val forecast: Forecast,
    val mapfeature: Mapfeature,
    val observations: List<Observation>,
    val self: Self
)