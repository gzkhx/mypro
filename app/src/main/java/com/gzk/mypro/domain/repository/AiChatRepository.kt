package com.gzk.mypro.domain.repository

import com.gzk.mypro.domain.model.ChatMessage
import com.gzk.mypro.network.NetworkResult
import kotlinx.coroutines.flow.Flow

/**
 * AI聊天仓库接口
 */
interface AiChatRepository {
    
    /**
     * 发送消息到AI
     */
    suspend fun sendMessage(
        message: String,
        userId: String,
        sessionId: String?
    ): Flow<NetworkResult<ChatMessage>>
    
    /**
     * 检查AI服务状态
     */
    suspend fun checkServiceHealth(): Flow<NetworkResult<Boolean>>
    
    /**
     * 清除聊天会话
     */
    suspend fun clearSession(sessionId: String): Flow<NetworkResult<Boolean>>
}
