package com.gzk.mypro.data.remote.api

import com.gzk.mypro.data.remote.dto.response.SplashResponse
import com.gzk.mypro.data.remote.dto.response.Test2Response
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface Test2Service {

//    @GET("appconfig.php")
//    suspend fun getHostAddr(
//        @Query("appid") appid: String = "169"
//    ): retrofit2.Response<SplashResponse>

    @GET("appconfig.php")
    suspend fun getHostAddr(
        @Query("appid") appid:String = "169"
    ): Response<Test2Response>


}