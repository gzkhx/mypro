package com.gzk.mypro.data.remote.dto.response

data class LoginResponse(
    val data: LoginData
)

data class LoginData(
    val formhash:String,
    val referer:String,
    val loginhash : String,
    val uid : String
)

data class DoLoginResponse(
    val data: DoLoginData
)
data class DoLoginData(
    val success: Int,
    val uid: String,
    val operationuid: String,
    val operationaccount: String,
    val username: String,
    val mptoken: String
)