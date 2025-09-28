package com.gzk.mypro.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.gzk.mypro.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    @Insert
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Delete
    suspend fun deleteUser(user: UserEntity)

    @Query("select * from users")
    fun getAllUsers(): Flow<List<UserEntity>>

    @Query("select * from users where id = :userId")
    suspend fun getUserById(userId:Int): UserEntity?

    @Query("select * from users where name like :searchName")
    fun searchUsers(searchName: String): Flow<List<UserEntity>>

}