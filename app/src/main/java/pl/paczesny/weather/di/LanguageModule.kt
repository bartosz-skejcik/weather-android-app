package pl.paczesny.weather.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import pl.paczesny.weather.data.language.LanguageRepositoryImpl
import pl.paczesny.weather.domain.language.LanguageRepository
import pl.paczesny.weather.domain.language.usecases.GetLanguageUseCase
import pl.paczesny.weather.domain.language.usecases.LanguageUseCases
import pl.paczesny.weather.domain.language.usecases.SetLanguageUseCase
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class LanguageModule {

    @Binds
    @Singleton
    abstract fun bindLanguageRepository(
        languageRepositoryImpl: LanguageRepositoryImpl
    ): LanguageRepository

    companion object {
        @Provides
        @Singleton
        fun provideLanguageUseCases(repository: LanguageRepository): LanguageUseCases {
            return LanguageUseCases(
                setLanguage = SetLanguageUseCase(repository),
                getLanguage = GetLanguageUseCase(repository)
            )
        }
    }
}
