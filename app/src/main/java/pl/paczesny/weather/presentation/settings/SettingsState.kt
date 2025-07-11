package pl.paczesny.weather.presentation.settings

import pl.paczesny.weather.domain.language.Language

data class SettingsState(
    val selectedLanguage: Language = Language.ENGLISH,
    val isLoading: Boolean = false
)
