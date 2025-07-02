package pl.paczesny.weather.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import pl.paczesny.weather.data.dto.celestialeventssignleday.CelestialEventsSingleDayData
import pl.paczesny.weather.data.dto.currenthour.CurrentHourForecastData
import pl.paczesny.weather.data.dto.forecast.ForecastData
import pl.paczesny.weather.data.dto.suggestion.SuggestionData
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

// Current hour weather data
// url1: https://www.yr.no/api/v0/locations/<location-id-from-suggestion-response>/forecast/currenthour
// Weather forecast data
// url2: https://www.yr.no/api/v0/locations/<location-id-from-suggestion-response>/forecast
// Location suggestions based on a query
// url3: https://www.yr.no/api/v0/locations/suggest?language=en&q=<query>


interface WeatherApiService {
    @GET("suggest")
    suspend fun getLocationSuggestions(
        @Query("language") language: String? = "en",
        @Query("q") query: String
    ): SuggestionData

    @GET("{locationId}/forecast/currenthour")
    suspend fun getCurrentHourForecast(
        @Path("locationId") locationId: String
    ): CurrentHourForecastData

    @GET("{locationId}/forecast")
    suspend fun getWeatherForecast(
        @Path("locationId") locationId: String
    ): ForecastData

    @GET("{locationId}/celestialeventssingleday")
    suspend fun getCelestialEventsForSingleDay(
        @Path("locationId") locationId: String,
        @Query("language") language: String? = "en"
    ): CelestialEventsSingleDayData
}