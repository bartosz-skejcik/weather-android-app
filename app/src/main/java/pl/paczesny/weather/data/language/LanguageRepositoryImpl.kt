package pl.paczesny.weather.data.language

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import pl.paczesny.weather.domain.language.Language
import pl.paczesny.weather.domain.language.LanguageRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LanguageRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : LanguageRepository {

    companion object {
        private val LANGUAGE_KEY = stringPreferencesKey("selected_language")
    }

    override suspend fun setLanguage(language: Language) {
        dataStore.edit { preferences ->
            preferences[LANGUAGE_KEY] = language.code
        }

        // Apply the language change to the app
        val appLocale = LocaleListCompat.forLanguageTags(language.code)
        AppCompatDelegate.setApplicationLocales(appLocale)
    }

    override fun getLanguage(): Flow<Language> {
        return dataStore.data.map { preferences ->
            val languageCode = preferences[LANGUAGE_KEY] ?: Language.ENGLISH.code
            Language.entries.find { it.code == languageCode } ?: Language.ENGLISH
        }
    }

    override suspend fun getCurrentLanguage(): Language {
        return getLanguage().first()
    }
}
