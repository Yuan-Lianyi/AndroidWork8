package com.example.androidwork8.util

import com.example.androidwork8.R
import java.util.Locale

/**
 * 天气文字与图标的转换工具。
 */
object WeatherFormat {

    /**
     * 根据天气描述匹配附件中提供的天气图标。
     */
    fun iconOf(type: String?): Int {
        val text = type.orEmpty()
        return when {
            text.contains("雷") -> R.drawable.weather_thunder
            text.contains("雪") || text.contains("冰雹") -> R.drawable.weather_snow
            text.contains("雨") -> R.drawable.weather_rain
            // “多云”使用太阳+云的图标
            text.contains("云") -> R.drawable.weather_cloud
            text.contains("晴") -> R.drawable.weather_sun
            // “阴/雾/霾”使用纯云图标
            else -> R.drawable.weather_mcloud
        }
    }

    /** 把“高温 12℃”“低温 5℃”转换成“12℃”。 */
    fun shortTemp(raw: String?): String {
        if (raw.isNullOrBlank()) return "--"
        return raw.replace("高温", "")
            .replace("低温", "")
            .replace(" ", "")
            .trim()
            .ifEmpty { "--" }
    }

    fun range(low: String?, high: String?): String = "${shortTemp(low)} ~ ${shortTemp(high)}"

    fun number(value: Double?): String {
        if (value == null) return "--"
        return if (value % 1.0 == 0.0) {
            value.toInt().toString()
        } else {
            String.format(Locale.CHINA, "%.1f", value)
        }
    }
}