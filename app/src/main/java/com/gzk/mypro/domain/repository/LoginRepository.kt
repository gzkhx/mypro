package com.gzk.mypro.domain.repository

import com.gzk.mypro.domain.model.DoLoginModel
import com.gzk.mypro.domain.model.LoginModel
import com.gzk.mypro.network.NetworkResult

interface LoginRepository {

    suspend fun DoLogin(
        formhash:String,
        referer:String,
        loginhash:String,
        username:String,
        password:String,
        v:Int = 1,
        usemptoken: Int? = 1,
        clienttype:String? = "android",
        deviceid:String?=null,
        ): NetworkResult<DoLoginModel>

//    "formhash" to loginParams.formhash,
//    "referer" to loginParams.referer,
//    "loginhash" to loginParams.loginhash,
//    "loginsubmit" to "yes",
//    "loginfield" to "username",
//    "username" to username,
//    "password" to base64Password,
//    "usemptoken" to "1",
//    "clienttype" to "android",
//    "deviceid" to deviceId

    suspend fun GetLoginHidden(): NetworkResult<LoginModel>
}