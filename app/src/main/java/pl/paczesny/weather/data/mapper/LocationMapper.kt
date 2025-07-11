package pl.paczesny.weather.data.mapper

import pl.paczesny.weather.data.dto.suggestion.SuggestionData
import pl.paczesny.weather.domain.location.Location
import pl.paczesny.weather.domain.location.LocationSuggestion

fun SuggestionData.toLocationSuggestion(): List<LocationSuggestion> {
    return this._embedded.location.mapIndexed { index, location ->
        LocationSuggestion(
            id = location.id,
            name = location.name,
            country = location.country.name,
            countryId = location.country.id,
            timeZone = location.timeZone,
            region = if (location.region == null) "Unknown" else location.region.name,
            subRegion = if (location.subregion == null) "Unknown" else location.subregion.name,
            latitude = location.position.lat,
            longitude = location.position.lon
        )
    }
}

fun SuggestionData.toLocation(): Location {
    return this._embedded.location.mapIndexed { index, location ->
        Location(
            id = location.id,
            name = location.name,
            country = location.country.name,
            region = if (location.region == null) "Unknown" else location.region.name,
            subRegion = if (location.subregion == null) "Unknown" else location.subregion.name,
        )
    }.first()
}

fun LocationSuggestion.toLocation(): Location {
    return Location(
        id = this.id,
        name = this.name,
        country = this.country,
        region = this.region ?: "Unknown",
        subRegion = this.subRegion ?: "Unknown",
    )
}