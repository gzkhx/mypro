package com.gzk.mypro.data.repository

import com.gzk.mypro.data.remote.api.AiChatService
import com.gzk.mypro.data.remote.dto.response.ChatRequest
import com.gzk.mypro.domain.model.ChatMessage
import com.gzk.mypro.domain.model.MessageStatus
import com.gzk.mypro.domain.repository.AiChatRepository
import com.gzk.mypro.network.NetworkResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AiChatRepositoryImpl @Inject constructor(
    private val aiChatService: AiChatService
) : AiChatRepository {

    override suspend fun sendMessage(
        message: String,
        userId: String,
        sessionId: String?
    ): Flow<NetworkResult<ChatMessage>> = flow {
        try {
            emit(NetworkResult.Loading())
            
            val request = ChatRequest(
                message = message,
                userId = userId,
                sessionId = sessionId
            )
            
            val response = aiChatService.sendMessage(request)
            
            if (response.isSuccessful) {
                val chatResponse = response.body()
                if (chatResponse != null) {
                    val chatMessage = ChatMessage(
                        id = UUID.randomUUID().toString(),
                        content = chatResponse.response,
                        isFromUser = false,
                        timestamp = System.currentTimeMillis(),
                        sessionId = chatResponse.sessionId,
                        status = MessageStatus.RECEIVED
                    )
                    emit(NetworkResult.Success(chatMessage))
                } else {
                    emit(NetworkResult.Error("Empty response from server"))
                }
            } else {
                emit(NetworkResult.Error("HTTP ${response.code()}: ${response.message()}"))
            }
        } catch (e: Exception) {
            emit(NetworkResult.Error(e.message ?: "Unknown error occurred"))
        }
    }

    override suspend fun checkServiceHealth(): Flow<NetworkResult<Boolean>> = flow {
        try {
            emit(NetworkResult.Loading())
            
            val response = aiChatService.healthCheck()
            
            if (response.isSuccessful) {
                val healthResponse = response.body()
                val isHealthy = healthResponse?.status == "healthy"
                emit(NetworkResult.Success(isHealthy))
            } else {
                emit(NetworkResult.Success(false))
            }
        } catch (e: Exception) {
            emit(NetworkResult.Error(e.message ?: "Health check failed"))
        }
    }

    override suspend fun clearSession(sessionId: String): Flow<NetworkResult<Boolean>> = flow {
        try {
            emit(NetworkResult.Loading())
            
            val response = aiChatService.clearSession(sessionId)
            
            if (response.isSuccessful) {
                emit(NetworkResult.Success(true))
            } else {
                emit(NetworkResult.Error("Failed to clear session"))
            }
        } catch (e: Exception) {
            emit(NetworkResult.Error(e.message ?: "Unknown error occurred"))
        }
    }
}
