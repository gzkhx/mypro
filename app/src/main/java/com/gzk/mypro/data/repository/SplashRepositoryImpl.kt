package com.gzk.mypro.data.repository

import com.gzk.mypro.data.remote.api.SplashService
import com.gzk.mypro.data.remote.dto.mapper.toDoMainModel
import com.gzk.mypro.domain.model.SplashModel
import com.gzk.mypro.domain.repository.SplashRepository
import com.gzk.mypro.network.NetworkResult
import javax.inject.Inject

class SplashRepositoryImpl @Inject constructor(
    private val splashService: SplashService
) : SplashRepository {
    override suspend fun getHostAddr(): NetworkResult<SplashModel> {
        return try {
            val response = splashService.getHostAddr()
            if(response.isSuccessful){
                val model = response.body()?.toDoMainModel()
                if (model != null) {
                    NetworkResult.Success(model)
                } else {
                    NetworkResult.Error("数据为空")
                }
            }else{
                NetworkResult.Error("获取数据失败：${response.message()}",response.code())
            }
        }catch (e: Exception){
            NetworkResult.Error("网络错误：${e.message}")
        }

    }

}