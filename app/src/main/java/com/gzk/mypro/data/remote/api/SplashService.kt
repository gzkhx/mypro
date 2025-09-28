package com.gzk.mypro.data.remote.api

import com.gzk.mypro.data.remote.dto.response.SplashResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface SplashService {

    @GET("appconfig.php")
    suspend fun getHostAddr(
        @Query("appid") appid: String = "169"
    ): Response<SplashResponse>
}