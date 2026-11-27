package com.example.androidwork8.model

import com.google.gson.annotations.SerializedName

/**
 * 天气接口 http://t.weather.itboy.net/api/weather/city/{cityCode} 的响应模型。
 */
data class WeatherResponse(
    val message: String? = null,
    val status: Int = 0,
    val date: String? = null,
    val time: String? = null,
    val cityInfo: CityInfo? = null,
    val data: WeatherData? = null
)

data class CityInfo(
    val city: String? = null,
    val citykey: String? = null,
    val parent: String? = null,
    val updateTime: String? = null
)

data class WeatherData(
    val shidu: String? = null,
    val pm25: Double? = null,
    val pm10: Double? = null,
    val quality: String? = null,
    val wendu: String? = null,
    val ganmao: String? = null,
    val forecast: List<Forecast>? = null,
    val yesterday: Forecast? = null,
    // 旧版接口把当天天气直接放在 data 中，做一下兼容
    val type: String? = null,
    val high: String? = null,
    val low: String? = null,
    val fengxiang: String? = null,
    val fengli: String? = null
)

data class Forecast(
    val date: String? = null,
    val ymd: String? = null,
    val week: String? = null,
    val type: String? = null,
    val high: String? = null,
    val low: String? = null,
    @SerializedName(value = "fx", alternate = ["fengxiang"])
    val fx: String? = null,
    @SerializedName(value = "fl", alternate = ["fengli"])
    val fl: String? = null,
    val sunrise: String? = null,
    val sunset: String? = null,
    val aqi: Int? = null,
    val notice: String? = null
)