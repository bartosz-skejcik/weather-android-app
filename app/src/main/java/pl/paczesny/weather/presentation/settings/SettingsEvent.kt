package pl.paczesny.weather.presentation.settings

import pl.paczesny.weather.domain.language.Language

sealed class SettingsEvent {
    data class OnLanguageChange(val language: Language) : SettingsEvent()
}
