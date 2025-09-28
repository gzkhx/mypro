package com.gzk.mypro.data.repository

import com.gzk.mypro.data.remote.api.Test2Service
import com.gzk.mypro.data.remote.dto.mapper.toDoMainModel
import com.gzk.mypro.domain.model.Test2Model
import com.gzk.mypro.domain.repository.Test2Repository
import com.gzk.mypro.network.NetworkResult
import javax.inject.Inject

class Test2RepositoryImpl @Inject constructor(
    private val test2Service: Test2Service
) : Test2Repository {
    override suspend fun GetHostAddr(): NetworkResult<Test2Model> {
        return try {
            val response = test2Service.getHostAddr()
            if(response.isSuccessful){
                val model = response.body()?.toDoMainModel()
                if(model!=null){
                    NetworkResult.Success(model)
                }else{
                    NetworkResult.Error("失败")
                }
            }else{
                NetworkResult.Error("失败")
            }

        }catch (e: Exception){
            NetworkResult.Error("失败")
        }
    }
}