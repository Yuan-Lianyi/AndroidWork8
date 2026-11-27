package com.example.androidwork8.data

import com.example.androidwork8.model.City
import com.example.androidwork8.model.CityListItem

/**
 * 把扁平的 citycode.json 数据整理成“省份 + 城市”的分组结构，
 * 同时提供按名称/代码搜索的能力。
 */
object CityGrouping {

    fun build(cities: List<City>, otherGroupTitle: String): List<CityListItem> {
        val items = ArrayList<CityListItem>()
        val ids = cities.mapTo(HashSet(cities.size)) { it.id }
        val provinces = cities.filter { it.pid == 0 }.sortedBy { it.id }

        provinces.forEach { province ->
            val provinceName = province.cityName ?: return@forEach
            val rows = ArrayList<CityListItem.CityRow>()

            // 直辖市/特别行政区自身也带城市代码，也可以直接查询天气
            if (!province.cityCode.isNullOrBlank()) {
                rows += CityListItem.CityRow(province, provinceName)
            }

            cities.asSequence()
                .filter { it.pid == province.id && it.id != province.id && !it.cityCode.isNullOrBlank() }
                .sortedBy { it.id }
                .forEach { rows += CityListItem.CityRow(it, provinceName) }

            if (rows.isNotEmpty()) {
                items += CityListItem.Header(provinceName)
                items += rows
            }
        }

        // 原始 JSON 中个别城市的 pid 找不到父节点，单独归入“其他城市”，保证数据不丢失
        val missingParent = cities.filter {
            it.pid != 0 &&
                it.cityCode?.isNotBlank() == true &&
                it.pid !in ids
        }.sortedBy { it.id }

        if (missingParent.isNotEmpty()) {
            items += CityListItem.Header(otherGroupTitle)
            missingParent.forEach {
                items += CityListItem.CityRow(it, otherGroupTitle)
            }
        }

        return items
    }

    fun search(items: List<CityListItem>, query: String): List<CityListItem.CityRow> {
        val keyword = query.trim()
        if (keyword.isEmpty()) return emptyList()
        return items.asSequence()
            .filterIsInstance<CityListItem.CityRow>()
            .filter { row ->
                row.city.cityName?.contains(keyword, ignoreCase = true) == true ||
                    row.city.cityCode?.contains(keyword) == true
            }
            .toList()
    }
}