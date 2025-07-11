package pl.paczesny.weather.domain.language.usecases

data class LanguageUseCases(
    val setLanguage: SetLanguageUseCase,
    val getLanguage: GetLanguageUseCase
)
