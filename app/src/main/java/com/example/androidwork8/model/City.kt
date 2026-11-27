package com.example.androidwork8.model

import com.google.gson.annotations.SerializedName

/**
 * 城市列表中的一条记录，对应 res/raw/citycode.json 中的一个 JSON 对象。
 */
data class City(
    val id: Int = 0,
    val pid: Int = 0,
    @SerializedName("city_code")
    val cityCode: String? = null,
    @SerializedName("city_name")
    val cityName: String? = null,
    @SerializedName("post_code")
    val postCode: String? = null,
    @SerializedName("area_code")
    val areaCode: String? = null,
    val ctime: String? = null
)