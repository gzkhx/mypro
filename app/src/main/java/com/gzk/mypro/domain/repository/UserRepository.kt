package com.gzk.mypro.domain.repository

import com.gzk.mypro.domain.model.User
import com.gzk.mypro.network.NetworkResult

interface UserRepository {
    suspend fun getUsers(): NetworkResult<List<User>>
    suspend fun getUserById(id: Int): NetworkResult<User>
    suspend fun createUser(user: User): NetworkResult<User>
    suspend fun updateUser(id: Int, user: User): NetworkResult<User>
    suspend fun deleteUser(id: Int): NetworkResult<Unit>
}