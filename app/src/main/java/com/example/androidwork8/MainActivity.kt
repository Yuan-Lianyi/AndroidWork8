package com.example.androidwork8

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.androidwork8.adapter.CityAdapter
import com.example.androidwork8.data.CityGrouping
import com.example.androidwork8.data.CityRepository
import com.example.androidwork8.databinding.ActivityMainBinding
import com.example.androidwork8.model.City
import com.example.androidwork8.model.CityListItem
import com.example.androidwork8.util.setupSystemBars

/**
 * 主界面：在子线程中读取本地城市 JSON，Gson 解析后按省份分组显示，
 * 支持按城市名称/城市代码搜索，点击城市进入天气详情。
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val cityAdapter = CityAdapter(::openWeather)
    private var groupedItems: List<CityListItem> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupSystemBars(binding.root)

        binding.cityList.layoutManager = LinearLayoutManager(this)
        binding.cityList.adapter = cityAdapter
        binding.cityList.setHasFixedSize(true)

        binding.searchEdit.doAfterTextChanged { text ->
            showFilteredItems(text?.toString().orEmpty())
        }
        binding.retryButton.setOnClickListener { loadCities() }

        loadCities()
    }

    private fun loadCities() {
        showLoading()
        CityRepository.load(this) { result ->
            result.onSuccess { cities ->
                groupedItems = CityGrouping.build(cities, getString(R.string.other_cities))
                binding.loadingGroup.isVisible = false
                binding.errorGroup.isVisible = false
                binding.cityList.isVisible = true
                showFilteredItems(binding.searchEdit.text?.toString().orEmpty())
            }.onFailure { error ->
                showError(error)
            }
        }
    }

    private fun showLoading() {
        binding.loadingGroup.isVisible = true
        binding.loadingText.text = getString(R.string.loading_cities)
        binding.errorGroup.isVisible = false
        binding.emptyText.isVisible = false
        binding.cityList.isVisible = false
    }

    private fun showFilteredItems(query: String) {
        if (groupedItems.isEmpty()) return
        val keyword = query.trim()
        val items = if (keyword.isEmpty()) {
            groupedItems
        } else {
            val rows = CityGrouping.search(groupedItems, keyword)
            if (rows.isEmpty()) {
                emptyList()
            } else {
                listOf(CityListItem.Header(getString(R.string.search_result_header, rows.size))) + rows
            }
        }
        cityAdapter.submitList(items)
        binding.cityList.scrollToPosition(0)
        binding.emptyText.isVisible = items.isEmpty()
        binding.cityList.isVisible = items.isNotEmpty()
    }

    private fun showError(error: Throwable) {
        binding.loadingGroup.isVisible = false
        binding.cityList.isVisible = false
        binding.emptyText.isVisible = false
        binding.errorGroup.isVisible = true
        binding.errorText.text = getString(
            R.string.error_city_load,
            error.message ?: error.javaClass.simpleName
        )
    }

    private fun openWeather(city: City) {
        startActivity(
            Intent(this, WeatherActivity::class.java).apply {
                putExtra(WeatherActivity.EXTRA_CITY_CODE, city.cityCode)
                putExtra(WeatherActivity.EXTRA_CITY_NAME, city.cityName)
            }
        )
    }
}