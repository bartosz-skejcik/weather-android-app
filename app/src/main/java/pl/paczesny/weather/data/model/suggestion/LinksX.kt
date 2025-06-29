package pl.paczesny.weather.data.model.suggestion

data class LinksX(
    val location: List<LocationX>,
    val page: Page,
    val search: Search,
    val self: Self
)