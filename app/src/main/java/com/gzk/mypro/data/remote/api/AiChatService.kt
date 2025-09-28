package com.gzk.mypro.data.remote.api

import com.gzk.mypro.data.remote.dto.response.ChatRequest
import com.gzk.mypro.data.remote.dto.response.ChatResponse
import com.gzk.mypro.data.remote.dto.response.HealthResponse
import retrofit2.Response
import retrofit2.http.*

/**
 * AI聊天服务接口
 */
interface AiChatService {

    /**
     * 发送聊天消息
     */
    @POST("chat")
    suspend fun sendMessage(@Body request: ChatRequest): Response<ChatResponse>

    /**
     * 健康检查
     */
    @GET("health")
    suspend fun healthCheck(): Response<HealthResponse>

    /**
     * 获取服务信息
     */
    @GET("info")
    suspend fun getServiceInfo(): Response<Any>

    /**
     * 清除会话
     */
    @DELETE("session/{sessionId}")
    suspend fun clearSession(@Path("sessionId") sessionId: String): Response<Any>
}
