package pl.paczesny.weather.domain.language.use_case

import pl.paczesny.weather.domain.language.Language
import pl.paczesny.weather.domain.language.LanguageRepository
import javax.inject.Inject

class SetLanguageUseCase @Inject constructor(
    private val repository: LanguageRepository
) {
    suspend operator fun invoke(language: Language) {
        repository.setLanguage(language)
    }
}
