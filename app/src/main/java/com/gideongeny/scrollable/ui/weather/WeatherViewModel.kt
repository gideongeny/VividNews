package com.gideongeny.scrollable.ui.weather

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gideongeny.scrollable.BuildConfig
import com.gideongeny.scrollable.data.remote.GLOBAL_CITIES
import com.gideongeny.scrollable.data.remote.WeatherApi
import com.gideongeny.scrollable.data.remote.WeatherCity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CityWeather(
    val city: WeatherCity,
    val temperatureC: Double,
    val weatherIcon: String,
    val windSpeed: Double,
    val humidity: Int = 0
)

@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val weatherApi: WeatherApi
) : ViewModel() {

    private val _weatherData = MutableStateFlow<Map<String, CityWeather>>(emptyMap())
    val weatherData: StateFlow<Map<String, CityWeather>> = _weatherData.asStateFlow()

    private val _loadingCities = MutableStateFlow<Set<String>>(emptySet())
    val loadingCities: StateFlow<Set<String>> = _loadingCities.asStateFlow()

    // Load dynamic batch of 26 cities for the carousel globally to ensure diversity
    private val carouselCities = GLOBAL_CITIES.shuffled().distinctBy { it.name }.take(26)

    init {
        loadWeatherForCarousel()
    }

    fun loadWeatherForCarousel() {
        viewModelScope.launch {
            _loadingCities.value = carouselCities.map { it.name }.toSet()
            val apiKey = BuildConfig.OPENWEATHER_API_KEY
            if (apiKey.isBlank()) {
                _loadingCities.value = emptySet()
                return@launch
            }

            carouselCities.forEach { city ->
                launch {
                    try {
                        val response = weatherApi.getCurrentWeather(
                            latitude = city.latitude,
                            longitude = city.longitude,
                            apiKey = apiKey
                        )
                        val updated = _weatherData.value.toMutableMap()
                        updated[city.name] = CityWeather(
                            city = city,
                            temperatureC = response.main.temp,
                            weatherIcon = response.weather.firstOrNull()?.icon ?: "01d",
                            windSpeed = response.wind.speed * 3.6, // convert m/s to km/h
                            humidity = response.main.humidity
                        )
                        _weatherData.value = updated
                        _loadingCities.value = _loadingCities.value - city.name
                    } catch (e: Exception) {
                        _loadingCities.value = _loadingCities.value - city.name
                    }
                }
            }
        }
    }

    fun getCitiesForCarousel(): List<WeatherCity> = carouselCities
}
