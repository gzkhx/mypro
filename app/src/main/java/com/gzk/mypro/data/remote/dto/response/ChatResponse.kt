package com.gzk.mypro.data.remote.dto.response

import com.google.gson.annotations.SerializedName

/**
 * 聊天请求数据类
 */
data class ChatRequest(
    @SerializedName("message")
    val message: String,
    @SerializedName("user_id")
    val userId: String,
    @SerializedName("session_id")
    val sessionId: String? = null
)

/**
 * 聊天响应数据类
 */
data class ChatResponse(
    @SerializedName("response")
    val response: String,
    @SerializedName("session_id")
    val sessionId: String,
    @SerializedName("status")
    val status: String
)

/**
 * AI服务健康检查响应
 */
data class HealthResponse(
    @SerializedName("status")
    val status: String,
    @SerializedName("timestamp")
    val timestamp: String,
    @SerializedName("version")
    val version: String
)
