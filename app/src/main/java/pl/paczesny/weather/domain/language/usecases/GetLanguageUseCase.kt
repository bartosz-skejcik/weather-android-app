package pl.paczesny.weather.domain.language.usecases

import kotlinx.coroutines.flow.Flow
import pl.paczesny.weather.domain.language.Language
import pl.paczesny.weather.domain.language.LanguageRepository
import javax.inject.Inject

class GetLanguageUseCase @Inject constructor(
    private val repository: LanguageRepository
) {
    operator fun invoke(): Flow<Language> {
        return repository.getLanguage()
    }
}
