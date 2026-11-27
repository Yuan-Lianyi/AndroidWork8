package com.example.androidwork8

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.NetworkError
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.ServerError
import com.android.volley.TimeoutError
import com.android.volley.VolleyError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.example.androidwork8.adapter.ForecastAdapter
import com.example.androidwork8.databinding.ActivityWeatherBinding
import com.example.androidwork8.model.WeatherResponse
import com.example.androidwork8.util.WeatherFormat
import com.example.androidwork8.util.setupSystemBars
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException

/**
 * 天气详情界面：使用 Volley 访问天气接口，Gson 解析响应后展示城市天气信息与 7 日预报。
 */
class WeatherActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWeatherBinding
    private lateinit var requestQueue: RequestQueue
    private val gson = Gson()
    private val forecastAdapter = ForecastAdapter()

    private var cityCode: String = ""
    private var cityName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWeatherBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupSystemBars(binding.root)

        cityCode = intent.getStringExtra(EXTRA_CITY_CODE).orEmpty()
        cityName = intent.getStringExtra(EXTRA_CITY_NAME).orEmpty()

        binding.toolbar.title = getString(R.string.app_name)
        binding.toolbar.subtitle = getString(R.string.toolbar_weather_city, cityName)
        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.forecastList.layoutManager =
            LinearLayoutManager(this, RecyclerView.HORIZONTAL, false)
        binding.forecastList.adapter = forecastAdapter

        binding.retryButton.setOnClickListener { loadWeather() }

        requestQueue = Volley.newRequestQueue(this)

        if (cityCode.isBlank()) {
            showError(getString(R.string.missing_city_code))
        } else {
            loadWeather()
        }
    }

    private fun loadWeather() {
        showLoading()
        requestQueue.cancelAll(REQUEST_TAG)

        val request = object : StringRequest(
            Request.Method.GET,
            BASE_URL + cityCode,
            { response -> handleWeatherResponse(response) },
            { error -> showError(describeError(error)) }
        ) {
            override fun getHeaders(): MutableMap<String, String> =
                hashMapOf("Accept" to "application/json")
        }
        request.tag = REQUEST_TAG
        requestQueue.add(request)
    }

    private fun handleWeatherResponse(body: String) {
        val response: WeatherResponse? = try {
            gson.fromJson(body, WeatherResponse::class.java)
        } catch (e: JsonSyntaxException) {
            showError(getString(R.string.error_parse, e.message.orEmpty()))
            return
        }

        if (response == null || response.status != 200 || response.data == null) {
            showError(getString(R.string.error_status, response?.status ?: -1))
            return
        }
        render(response)
    }

    private fun render(response: WeatherResponse) {
        val data = response.data ?: return
        val today = data.forecast?.firstOrNull() ?: data.yesterday
        val condition = data.type ?: today?.type ?: getString(R.string.placeholder)

        binding.cityName.text = response.cityInfo?.city ?: cityName
        binding.updateTime.text = getString(
            R.string.update_time,
            response.cityInfo?.updateTime ?: response.time ?: getString(R.string.placeholder)
        )
        binding.tempText.text = data.wendu?.let { "$it℃" } ?: getString(R.string.placeholder)
        binding.typeText.text = condition
        binding.rangeText.text = WeatherFormat.range(
            today?.low ?: data.low,
            today?.high ?: data.high
        )
        binding.heroIcon.setImageResource(WeatherFormat.iconOf(condition))

        binding.humidityText.text = data.shidu ?: getString(R.string.placeholder)
        binding.windDirText.text = today?.fx ?: data.fengxiang ?: getString(R.string.placeholder)
        binding.windLevelText.text = today?.fl ?: data.fengli ?: getString(R.string.placeholder)
        binding.qualityText.text = data.quality ?: getString(R.string.placeholder)
        binding.pm25Text.text = WeatherFormat.number(data.pm25)
        binding.sunriseText.text = today?.sunrise ?: getString(R.string.placeholder)
        binding.ganmaoText.text = data.ganmao ?: getString(R.string.placeholder)

        forecastAdapter.submitList(data.forecast.orEmpty().take(7))

        binding.loadingGroup.isVisible = false
        binding.errorGroup.isVisible = false
        binding.scrollContent.visibility = View.VISIBLE
    }

    private fun showLoading() {
        binding.loadingGroup.isVisible = true
        binding.errorGroup.isVisible = false
        binding.scrollContent.visibility = View.INVISIBLE
    }

    private fun showError(message: String) {
        binding.loadingGroup.isVisible = false
        binding.scrollContent.visibility = View.GONE
        binding.errorGroup.isVisible = true
        binding.errorText.text = getString(R.string.error_weather, message)
    }

    private fun describeError(error: VolleyError): String = when (error) {
        is TimeoutError -> getString(R.string.error_timeout)
        is NetworkError -> getString(R.string.error_network)
        is ServerError -> getString(R.string.error_server)
        else -> error.message ?: error.javaClass.simpleName
    }

    override fun onDestroy() {
        if (::requestQueue.isInitialized) {
            requestQueue.cancelAll(REQUEST_TAG)
            requestQueue.stop()
        }
        super.onDestroy()
    }

    companion object {
        const val EXTRA_CITY_CODE = "extra_city_code"
        const val EXTRA_CITY_NAME = "extra_city_name"

        private const val BASE_URL = "http://t.weather.itboy.net/api/weather/city/"
        private const val REQUEST_TAG = "weather_request"
    }
}