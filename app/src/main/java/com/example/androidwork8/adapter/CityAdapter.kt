package com.example.androidwork8.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.androidwork8.R
import com.example.androidwork8.databinding.ItemCityBinding
import com.example.androidwork8.databinding.ItemCityHeaderBinding
import com.example.androidwork8.model.City
import com.example.androidwork8.model.CityListItem

/**
 * 主界面城市列表适配器：支持“省份标题 + 城市条目”两种 ViewType。
 */
class CityAdapter(
    private val onCityClick: (City) -> Unit
) : ListAdapter<CityListItem, RecyclerView.ViewHolder>(DiffCallback) {

    override fun getItemViewType(position: Int): Int = when (getItem(position)) {
        is CityListItem.Header -> TYPE_HEADER
        is CityListItem.CityRow -> TYPE_CITY
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_HEADER) {
            HeaderHolder(ItemCityHeaderBinding.inflate(inflater, parent, false))
        } else {
            CityHolder(ItemCityBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is CityListItem.Header -> (holder as HeaderHolder).bind(item)
            is CityListItem.CityRow -> (holder as CityHolder).bind(item)
        }
    }

    private class HeaderHolder(
        private val binding: ItemCityHeaderBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: CityListItem.Header) {
            binding.headerTitle.text = item.title
        }
    }

    private inner class CityHolder(
        private val binding: ItemCityBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: CityListItem.CityRow) {
            val context = binding.root.context
            binding.cityName.text = item.city.cityName
            binding.cityCode.text = context.getString(
                R.string.city_subtitle,
                item.provinceName,
                item.city.cityCode.orEmpty()
            )
            binding.root.setOnClickListener { onCityClick(item.city) }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<CityListItem>() {
        override fun areItemsTheSame(oldItem: CityListItem, newItem: CityListItem): Boolean =
            when {
                oldItem is CityListItem.Header && newItem is CityListItem.Header ->
                    oldItem.title == newItem.title

                oldItem is CityListItem.CityRow && newItem is CityListItem.CityRow ->
                    oldItem.city.id == newItem.city.id

                else -> false
            }

        override fun areContentsTheSame(oldItem: CityListItem, newItem: CityListItem): Boolean =
            oldItem == newItem
    }

    private companion object {
        const val TYPE_HEADER = 0
        const val TYPE_CITY = 1
    }
}