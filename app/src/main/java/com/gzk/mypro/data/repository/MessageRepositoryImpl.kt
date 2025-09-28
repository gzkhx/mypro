package com.gzk.mypro.data.repository

import com.gzk.mypro.data.remote.api.MessageService
import com.gzk.mypro.data.remote.dto.mapper.toDomainModel
import com.gzk.mypro.domain.model.MessageModel
import com.gzk.mypro.domain.repository.MessageRepository
import com.gzk.mypro.network.NetworkResult
import javax.inject.Inject

class MessageRepositoryImpl @Inject constructor(
    private val messageService: MessageService
): MessageRepository {
    override suspend fun GetMessageData(page: Int): NetworkResult<MessageModel> {
//        val response = messageService.getMessage(page)
//        val responseBody = response.body()
//        if (responseBody != null) {
//            val jsonString = responseBody.string()  // 注意：string()只能调用一次
//            System.out.println("响应数据: " + jsonString)
//        }
//        System.out.println(response.message())
        try{
            val response = messageService.getMessage(page)
            if(response.isSuccessful){
                val model = response.body()?.toDomainModel()
                if(model!=null){
                    return NetworkResult.Success(model)
                }else{
                    return NetworkResult.Error("数据转换错误")
                }
            }else{
                return NetworkResult.Error("数据加载失败")
            }
        }catch (e: Exception){
            return NetworkResult.Error("数据加载异常：" + e.message)
        }
//        return NetworkResult.Error("数据加载失败")


    }

}