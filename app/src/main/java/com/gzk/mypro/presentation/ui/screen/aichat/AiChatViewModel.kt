package com.gzk.mypro.presentation.ui.screen.aichat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gzk.mypro.domain.model.ChatMessage
import com.gzk.mypro.domain.model.MessageStatus
import com.gzk.mypro.domain.repository.AiChatRepository
import com.gzk.mypro.network.NetworkResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

@HiltViewModel
class AiChatViewModel @Inject constructor(
    private val aiChatRepository: AiChatRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AiChatUiState())
    val uiState: StateFlow<AiChatUiState> = _uiState.asStateFlow()

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private var currentSessionId: String? = null
    private val userId = "android_user_${UUID.randomUUID().toString().take(8)}"

    init {
        checkServiceHealth()
    }

    fun sendMessage(messageContent: String) {
        if (messageContent.trim().isEmpty()) return

        val userMessage = ChatMessage(
            id = UUID.randomUUID().toString(),
            content = messageContent.trim(),
            isFromUser = true,
            timestamp = System.currentTimeMillis(),
            sessionId = currentSessionId ?: "",
            status = MessageStatus.SENT
        )

        // 添加用户消息到列表
        _messages.value = _messages.value + userMessage
        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

        viewModelScope.launch {
            aiChatRepository.sendMessage(
                message = messageContent,
                userId = userId,
                sessionId = currentSessionId
            ).collect { result ->
                when (result) {
                    is NetworkResult.Loading -> {
                        _uiState.value = _uiState.value.copy(isLoading = true)
                    }
                    
                    is NetworkResult.Success -> {
                        val aiMessage = result.data
                        if (aiMessage != null) {
                            // 更新当前会话ID
                            currentSessionId = aiMessage.sessionId
                            
                            // 添加AI回复到消息列表
                            _messages.value = _messages.value + aiMessage
                        }
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                    
                    is NetworkResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = result.message ?: "Unknown error occurred"
                        )
                    }
                }
            }
        }
    }

    fun clearChat() {
        currentSessionId?.let { sessionId ->
            viewModelScope.launch {
                aiChatRepository.clearSession(sessionId).collect { result ->
                    when (result) {
                        is NetworkResult.Success -> {
                            _messages.value = emptyList()
                            currentSessionId = null
                            _uiState.value = _uiState.value.copy(
                                errorMessage = null
                            )
                        }
                        is NetworkResult.Error -> {
                            _uiState.value = _uiState.value.copy(
                                errorMessage = result.message ?: "Failed to clear chat"
                            )
                        }
                        is NetworkResult.Loading -> {
                            // Handle loading if needed
                        }
                    }
                }
            }
        } ?: run {
            // 如果没有会话ID，直接清空本地消息
            _messages.value = emptyList()
        }
    }

    private fun checkServiceHealth() {
        viewModelScope.launch {
            aiChatRepository.checkServiceHealth().collect { result ->
                when (result) {
                    is NetworkResult.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isServiceHealthy = result.data ?: false,
                            errorMessage = if (result.data == true) null else "AI service is not available"
                        )
                    }
                    is NetworkResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isServiceHealthy = false,
                            errorMessage = "Cannot connect to AI service: ${result.message}"
                        )
                    }
                    is NetworkResult.Loading -> {
                        // Handle loading if needed
                    }
                }
            }
        }
    }

    fun retryConnection() {
        checkServiceHealth()
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}

data class AiChatUiState(
    val isLoading: Boolean = false,
    val isServiceHealthy: Boolean = false,
    val errorMessage: String? = null
)
