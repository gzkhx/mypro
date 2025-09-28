package com.gzk.mypro.domain.model

data class User(
    val id: Int,
    val name: String,
    val email: String,
    val phone: String? = null,
    val website: String? = null
) {
    // 业务逻辑方法
    fun isValidEmail(): Boolean {
        return email.contains("@") && email.contains(".")
    }

    fun getDisplayName(): String {
        return name.ifEmpty { "未知用户" }
    }

    fun hasCompleteProfile(): Boolean {
        return name.isNotEmpty() && email.isNotEmpty() && isValidEmail()
    }
}