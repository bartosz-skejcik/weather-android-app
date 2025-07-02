package pl.paczesny.weather.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import pl.paczesny.weather.data.location.DefaultDeviceLocationTracker
import pl.paczesny.weather.data.repository.WeatherRepositoryImpl
import pl.paczesny.weather.domain.location.DeviceLocationTracker
import pl.paczesny.weather.domain.repository.WeatherRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindWeatherRepository(
        weatherRepositoryImpl: WeatherRepositoryImpl
    ): WeatherRepository
}