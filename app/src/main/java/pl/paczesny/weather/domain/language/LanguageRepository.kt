package pl.paczesny.weather.domain.language

import kotlinx.coroutines.flow.Flow

interface LanguageRepository {
    suspend fun setLanguage(language: Language)
    fun getLanguage(): Flow<Language>
    suspend fun getCurrentLanguage(): Language
}
