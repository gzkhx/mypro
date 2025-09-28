package com.gzk.mypro.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.gzk.mypro.data.dao.UserDao
import com.gzk.mypro.data.local.entity.UserEntity

@Database(
    entities = [UserEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase(){
    abstract fun userDao(): UserDao
}