package com.gzk.mypro.domain.model

data class MessageModel(
    val current_city:MessageModelCity?,
    val recommended_city: MessageModelCity?,
    val frequent_cities:List<MessageModelCity>,
    val hot_cities:List<MessageModelCity>,
    val all_cities:Map<String,List<MessageModelCity>>
)

data class MessageModelCity(
    val city_id: Int,
    val city_name: String?,
    val longitude: Float,
    val latitude: Float,
    val adcode: String
)
