package com.gzk.mypro.domain.model

/**
 * 聊天消息模型
 */
data class ChatMessage(
    val id: String,
    val content: String,
    val isFromUser: Boolean,
    val timestamp: Long,
    val sessionId: String,
    val status: MessageStatus = MessageStatus.SENT
)

/**
 * 消息状态
 */
enum class MessageStatus {
    SENDING,    // 发送中
    SENT,       // 已发送
    RECEIVED,   // 已接收
    ERROR       // 发送失败
}
