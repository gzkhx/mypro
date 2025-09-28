package com.gzk.mypro.data.remote.api

import com.gzk.mypro.config.AppConfig
import com.gzk.mypro.data.remote.dto.response.MessageResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface MessageService {
    @GET("api/switchcity/city_api.php?action=get_city_data")
    suspend fun getMessage(
        @Query("page") page: Int?,
        @Query("appflag") appFlag: Int = 1,
        @Query("fromapp") fromApp: Int = 1,
        @Query("fordcc") forDcc: Int = 1,
        @Query("apptype") apptype: Int = 1,
        @Query("mptoken") mptoken: String = AppConfig.MPTOKEN
    ): Response<MessageResponse>
}