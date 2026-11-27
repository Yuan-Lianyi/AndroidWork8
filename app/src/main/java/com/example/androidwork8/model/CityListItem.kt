package com.example.androidwork8.model

/**
 * 主界面 RecyclerView 的条目：省份分组标题或可点击的城市。
 */
sealed class CityListItem {

    data class Header(val title: String) : CityListItem()

    data class CityRow(val city: City, val provinceName: String) : CityListItem()
}