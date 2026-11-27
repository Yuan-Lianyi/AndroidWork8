package com.example.androidwork8.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.androidwork8.databinding.ItemForecastBinding
import com.example.androidwork8.model.Forecast
import com.example.androidwork8.util.WeatherFormat

/**
 * 详情页“7 日预报”横向列表。
 */
class ForecastAdapter : ListAdapter<Forecast, ForecastAdapter.ForecastHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ForecastHolder =
        ForecastHolder(
            ItemForecastBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )

    override fun onBindViewHolder(holder: ForecastHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ForecastHolder(
        private val binding: ItemForecastBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Forecast) {
            binding.weekText.text = item.week ?: item.ymd ?: "--"
            binding.typeText.text = item.type ?: "--"
            binding.rangeText.text = WeatherFormat.range(item.low, item.high)
            binding.weatherIcon.setImageResource(WeatherFormat.iconOf(item.type))
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<Forecast>() {
        override fun areItemsTheSame(oldItem: Forecast, newItem: Forecast): Boolean =
            oldItem.ymd == newItem.ymd && oldItem.date == newItem.date

        override fun areContentsTheSame(oldItem: Forecast, newItem: Forecast): Boolean =
            oldItem == newItem
    }
}