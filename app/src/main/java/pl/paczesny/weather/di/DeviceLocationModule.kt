package pl.paczesny.weather.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import pl.paczesny.weather.data.location.DefaultDeviceLocationTracker
import pl.paczesny.weather.data.location.GeocodingServiceImpl
import pl.paczesny.weather.domain.location.DeviceLocationTracker
import pl.paczesny.weather.domain.location.GeocodingService
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DeviceLocationModule {

    @Binds
    @Singleton
    abstract fun bindDeviceLocationTracker(
        defaultDeviceLocationTracker: DefaultDeviceLocationTracker
    ): DeviceLocationTracker

    @Binds
    @Singleton
    abstract fun bindGeocodingService(
        geocodingServiceImpl: GeocodingServiceImpl
    ): GeocodingService
}