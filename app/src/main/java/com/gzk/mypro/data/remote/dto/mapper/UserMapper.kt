package com.gzk.mypro.data.remote.dto.mapper

import com.gzk.mypro.data.remote.dto.response.UserResponse
import com.gzk.mypro.domain.model.User

// DTO to Domain Model
fun UserResponse.toDomainModel(): User {
    return User(
        id = this.id,
        name = this.name,
        email = this.email,
        phone = this.phone,
        website = this.website
    )
}

// Domain Model to DTO
fun User.toDto(): UserResponse {
    return UserResponse(
        id = this.id,
        name = this.name,
        email = this.email,
        phone = this.phone,
        website = this.website
    )
}

// List转换
fun List<UserResponse>.toDomainModels(): List<User> {
    return this.map { it.toDomainModel() }
}

fun List<User>.toDtos(): List<UserResponse> {
    return this.map { it.toDto() }
}