package com.gzk.mypro.data.remote.dto.mapper

import com.gzk.mypro.data.remote.dto.response.MessageResponse
import com.gzk.mypro.data.remote.dto.response.MessageResponseCity
import com.gzk.mypro.domain.model.MessageModel
import com.gzk.mypro.domain.model.MessageModelCity

fun MessageResponse.toDomainModel(): MessageModel{

    return MessageModel(
        current_city = this.data.datainfo.current_city?.toDomainCity(),
        recommended_city = this.data.datainfo.current_city?.toDomainCity(),
        frequent_cities = this.data.datainfo.frequent_cities.map { it.toDomainCity() },
        hot_cities = this.data.datainfo.hot_cities.map { it.toDomainCity() },
        all_cities = this.data.datainfo.all_cities.mapValues { (_,citys) -> citys.map { it.toDomainCity() } }
    )


}

private fun MessageResponseCity.toDomainCity(): MessageModelCity{
    return MessageModelCity(
        city_id = this.city_id,
        city_name = this.city_name,
        longitude = this.longitude,
        latitude = this.latitude,
        adcode = this.adcode
    )
}