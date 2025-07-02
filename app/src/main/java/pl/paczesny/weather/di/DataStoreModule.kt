package pl.paczesny.weather.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import pl.paczesny.weather.data.local.FavoriteLocationDataStore
import pl.paczesny.weather.data.repository.FavoriteLocationRepositoryImpl
import pl.paczesny.weather.domain.repository.FavoriteLocationRepository
import pl.paczesny.weather.domain.repository.WeatherRepository
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "weather_preferences")

@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {

    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> {
        return context.dataStore
    }

    @Provides
    @Singleton
    fun provideGson(): Gson {
        return Gson()
    }

    @Provides
    @Singleton
    fun provideFavoriteLocationDataStore(
        dataStore: DataStore<Preferences>,
        gson: Gson
    ): FavoriteLocationDataStore {
        return FavoriteLocationDataStore(dataStore, gson)
    }

    @Provides
    @Singleton
    fun provideFavoriteLocationRepository(
        favoriteLocationDataStore: FavoriteLocationDataStore,
        weatherRepository: WeatherRepository
    ): FavoriteLocationRepository {
        return FavoriteLocationRepositoryImpl(favoriteLocationDataStore, weatherRepository)
    }
}
