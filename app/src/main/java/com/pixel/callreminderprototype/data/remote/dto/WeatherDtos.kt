package com.pixel.callreminderprototype.data.remote.dto

import com.google.gson.annotations.SerializedName

data class GeocodingResponseDto(
    val results: List<GeocodingResultDto>? = null
)

data class GeocodingResultDto(
    val latitude: Double,
    val longitude: Double,
    val name: String? = null,
    val country: String? = null
)

data class ForecastResponseDto(
    val current: CurrentWeatherDto,
    val daily: DailyWeatherDto,
    val hourly: HourlyWeatherDto? = null
)

data class CurrentWeatherDto(
    val time: String? = null,
    @SerializedName("temperature_2m") val temperature2m: Double,
    @SerializedName("relative_humidity_2m") val relativeHumidity2m: Double = 0.0,
    @SerializedName("apparent_temperature") val apparentTemperature: Double = 0.0,
    @SerializedName("weather_code") val weatherCode: Int = 0,
    @SerializedName("wind_speed_10m") val windSpeed10m: Double = 0.0
)

data class DailyWeatherDto(
    @SerializedName("temperature_2m_max") val temperature2mMax: List<Double> = emptyList(),
    @SerializedName("temperature_2m_min") val temperature2mMin: List<Double> = emptyList(),
    @SerializedName("precipitation_probability_max") val precipitationProbabilityMax: List<Double> = emptyList(),
    val sunrise: List<String> = emptyList(),
    val sunset: List<String> = emptyList()
)

data class HourlyWeatherDto(
    val time: List<String> = emptyList(),
    @SerializedName("temperature_2m") val temperature2m: List<Double> = emptyList(),
    @SerializedName("weather_code") val weatherCode: List<Int> = emptyList()
)
