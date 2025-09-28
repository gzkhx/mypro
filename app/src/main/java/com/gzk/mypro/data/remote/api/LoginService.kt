package com.gzk.mypro.data.remote.api

import com.gzk.mypro.data.remote.dto.response.DoLoginData
import com.gzk.mypro.data.remote.dto.response.DoLoginResponse
import com.gzk.mypro.data.remote.dto.response.LoginResponse
import com.gzk.mypro.data.remote.dto.response.SplashResponse
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface LoginService {

    @GET("member.php")
    suspend fun GetLoginFormhash(
        @Query("mod") mod:String = "operationlogging",
        @Query("action") action:String = "login",

        @Query("appflag") appFlag: Int = 1,
        @Query("fromapp") fromApp: Int = 1,
        @Query("fordcc") forDcc: Int = 1,
        @Query("apptype") apptype: Int = 1
    ):Response<LoginResponse>
//    @GET("member.php")
//    suspend fun GetLoginFormhash(
//        @Query("mod") mod:String = "operationlogging",
//        @Query("action") action:String = "login",
//
//        @Query("appflag") appFlag: Int = 1,
//        @Query("fromapp") fromApp: Int = 1,
//        @Query("fordcc") forDcc: Int = 1,
//        @Query("apptype") apptype: Int = 1
//    ):Response<ResponseBody>

//    @FormUrlEncoded
//    @POST("member.php?mod=operationlogging&action=login&mobile=0")
//    suspend fun DoLogin(
//        @Field("formhash") formhash: String,
//        @Field("referer") referer: String,
//        @Field("loginhash") loginhash: String,
//        @Field("loginsubmit") loginsubmit: String = "yes",
//        @Field("loginfield") loginfield: String = "username",
//        @Field("username") username: String,
//        @Field("password") password: String,
//        @Field("v") v: Int? = null,
//        @Field("usemptoken") usemptoken: Int? = null,
//        @Field("clienttype") clienttype: String? = null,
//        @Field("deviceid") deviceid: String? = null,
//
//        @Query("appflag") appFlag: Int = 1,
//        @Query("fromapp") fromApp: Int = 1,
//        @Query("fordcc") forDcc: Int = 1,
//        @Query("apptype") apptype: Int = 1
//
//    ): Response<DoLoginResponse>
@FormUrlEncoded
@POST("member.php?mod=operationlogging&action=login&mobile=0&regandlgn=regandlgn")
suspend fun DoLogin(
    @Field("formhash") formhash: String,
    @Field("referer") referer: String,
    @Field("loginhash") loginhash: String,
    @Field("loginsubmit") loginsubmit: String = "yes",
    @Field("loginfield") loginfield: String = "username",
    @Field("username") username: String,
    @Field("password") password: String,
    @Field("v") v: Int? = 1,
    @Field("usemptoken") usemptoken: Int? = 1,
    @Field("clienttype") clienttype: String? = "android",
    @Field("deviceid") deviceid: String? = null,

    @Query("appflag") appFlag: Int = 1,
    @Query("fromapp") fromApp: Int = 1,
    @Query("fordcc") forDcc: Int = 1,
    @Query("apptype") apptype: Int = 1

): Response<DoLoginResponse>

}