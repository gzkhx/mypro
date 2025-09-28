package com.gzk.mypro.data.remote.dto.response

// 最外层：包含data字段
data class MessageResponse(
    val data: MessageData  // 最外层包含data
)

// data内部：包含result和datainfo
data class MessageData(
    val result: Int,      // result在data内部
    val datainfo: MessageResponseData
)

// datainfo内部：实际的城市数据
data class MessageResponseData(
    val current_city: MessageResponseCity?,
    val recommended_city: MessageResponseCity?,
    val frequent_cities: List<MessageResponseCity>,
    val hot_cities: List<MessageResponseCity>,
    val all_cities: Map<String, List<MessageResponseCity>>
)

// 城市数据模型
data class MessageResponseCity(
    val city_id: Int,
    val city_name: String?,
    val longitude: Float,
    val latitude: Float,
    val adcode: String
)


