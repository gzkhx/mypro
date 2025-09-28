package com.gzk.mypro.data.repository

import com.gzk.mypro.data.remote.api.LoginService
import com.gzk.mypro.data.remote.dto.mapper.toDoMainModel
import com.gzk.mypro.domain.model.DoLoginModel
import com.gzk.mypro.domain.model.LoginModel
import com.gzk.mypro.domain.repository.LoginRepository
import com.gzk.mypro.network.NetworkResult
import javax.inject.Inject

class LoginRepositoryImpl @Inject constructor(
    private val loginService: LoginService
): LoginRepository {

    override suspend fun DoLogin(
        formhash:String,
        referer:String,
        loginhash:String,
        username:String,
        password:String,
        v:Int,
        usemptoken: Int?,
        clienttype:String?,
        deviceid:String?
        ): NetworkResult<DoLoginModel> {
        try {
            val response = loginService.DoLogin(
                formhash = formhash,
                referer = referer,
                loginhash = loginhash,
                username = username,
                password = password,
                v = v,
                usemptoken = 1,
                clienttype = "android",
                deviceid = deviceid
                )
            if(response.isSuccessful){
                val model = response.body()?.toDoMainModel()
                if(model!=null){
                    return NetworkResult.Success(model)
                }else{
                    return NetworkResult.Error("数据转换错误")
                }

            }else{
                return NetworkResult.Error("获取数据错误")
            }
        }catch (e: Exception){
            return NetworkResult.Error("网络错误：${e.message}")
        }
    }

//    override suspend fun DoLogin(
//        formhash: String,
//        referer: String,
//        loginhash: String,
//        username: String,
//        password: String,
//        v: Int,
//        usemptoken: Int?,
//        clienttype: String?,
//        deviceid: String?
//    ): NetworkResult<DoLoginModel> {
//        TODO("Not yet implemented")
//    }

    override suspend fun GetLoginHidden(): NetworkResult<LoginModel> {
         try {
            val response = loginService.GetLoginFormhash()
             if(response.isSuccessful){
                 val model = response.body()?.toDoMainModel()
                 if(model!=null){
                     return NetworkResult.Success(model)
                 }else{
                     return NetworkResult.Error("数据转换错误")
                 }

             }else{
                 return NetworkResult.Error("获取数据错误")
             }
        }catch (e: Exception){

             return NetworkResult.Error("网络错误：${e.message}")
        }

    }


}