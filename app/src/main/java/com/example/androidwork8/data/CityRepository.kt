package com.example.androidwork8.data

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.example.androidwork8.R
import com.example.androidwork8.model.City
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * 在子线程中读取 res/raw/citycode.json，并用 Gson 解析成城市列表，
 * 解析完成后切回主线程回调，避免阻塞 UI。
 */
object CityRepository {

    private val gson = Gson()
    private val cityListType = object : TypeToken<List<City>>() {}.type
    private val mainHandler = Handler(Looper.getMainLooper())

    fun load(context: Context, onLoaded: (Result<List<City>>) -> Unit) {
        val appContext = context.applicationContext
        Thread({
            val result = runCatching {
                val json = appContext.resources.openRawResource(R.raw.citycode)
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
                val cities: List<City>? = gson.fromJson(json, cityListType)
                cities.orEmpty().filter { !it.cityName.isNullOrBlank() }
            }
            mainHandler.post { onLoaded(result) }
        }, "city-json-loader").start()
    }
}