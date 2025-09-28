package com.gzk.mypro.data.repository

import com.gzk.mypro.data.remote.api.ApiService
import com.gzk.mypro.data.remote.dto.mapper.toDomainModel
import com.gzk.mypro.data.remote.dto.mapper.toDomainModels
import com.gzk.mypro.data.remote.dto.mapper.toDto
import com.gzk.mypro.domain.model.User
import com.gzk.mypro.domain.repository.UserRepository
import com.gzk.mypro.network.NetworkResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : UserRepository {

    override suspend fun getUsers(): NetworkResult<List<User>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getUsers()
                if (response.isSuccessful) {
                    val users = response.body()?.toDomainModels() ?: emptyList()
                    NetworkResult.Success(users)
                } else {
                    NetworkResult.Error("获取用户列表失败: ${response.message()}", response.code())
                }
            } catch (e: Exception) {
                NetworkResult.Error("网络错误: ${e.message}")
            }
        }
    }

    override suspend fun getUserById(id: Int): NetworkResult<User> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getUserById(id)
                if (response.isSuccessful) {
                    val user = response.body()?.toDomainModel()
                    if (user != null) {
                        NetworkResult.Success(user)
                    } else {
                        NetworkResult.Error("用户数据为空")
                    }
                } else {
                    NetworkResult.Error("获取用户失败: ${response.message()}", response.code())
                }
            } catch (e: Exception) {
                NetworkResult.Error("网络错误: ${e.message}")
            }
        }
    }

    override suspend fun createUser(user: User): NetworkResult<User> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.createUser(user.toDto())
                if (response.isSuccessful) {
                    val createdUser = response.body()?.toDomainModel()
                    if (createdUser != null) {
                        NetworkResult.Success(createdUser)
                    } else {
                        NetworkResult.Error("创建用户响应数据为空")
                    }
                } else {
                    NetworkResult.Error("创建用户失败: ${response.message()}", response.code())
                }
            } catch (e: Exception) {
                NetworkResult.Error("网络错误: ${e.message}")
            }
        }
    }

    override suspend fun updateUser(id: Int, user: User): NetworkResult<User> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.updateUser(id, user.toDto())
                if (response.isSuccessful) {
                    val updatedUser = response.body()?.toDomainModel()
                    if (updatedUser != null) {
                        NetworkResult.Success(updatedUser)
                    } else {
                        NetworkResult.Error("更新用户响应数据为空")
                    }
                } else {
                    NetworkResult.Error("更新用户失败: ${response.message()}", response.code())
                }
            } catch (e: Exception) {
                NetworkResult.Error("网络错误: ${e.message}")
            }
        }
    }

    override suspend fun deleteUser(id: Int): NetworkResult<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.deleteUser(id)
                if (response.isSuccessful) {
                    NetworkResult.Success(Unit)
                } else {
                    NetworkResult.Error("删除用户失败: ${response.message()}", response.code())
                }
            } catch (e: Exception) {
                NetworkResult.Error("网络错误: ${e.message}")
            }
        }
    }
}