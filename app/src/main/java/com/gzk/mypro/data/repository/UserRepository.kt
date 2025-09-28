package com.gzk.mypro.data.repository

import com.gzk.mypro.data.dao.UserDao
import com.gzk.mypro.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class UserRepository @Inject constructor (private val userDao: UserDao){

    val allUsers: Flow<List<UserEntity>> = userDao.getAllUsers()

    suspend fun insert(user: UserEntity){
        userDao.insertUser(user)
    }

    suspend fun update(user: UserEntity){
        userDao.updateUser(user)
    }

    suspend fun delete(user: UserEntity){
        userDao.deleteUser(user)
    }

    suspend fun getUserById(id: Int): UserEntity?{
        return userDao.getUserById(userId = id)
    }

    suspend fun searchUsers(name: String): Flow<List<UserEntity>>{
        return userDao.searchUsers("%$name%")
    }

}