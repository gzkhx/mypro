package com.gzk.mypro.data.database

import android.content.Context
import androidx.room.Room

object DatabaseProvider {

    //单例模式，确保整个应用只有一个
    private var INSTANCE: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase{
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "my_app_database" // 数据库文件名
            )
                .fallbackToDestructiveMigration() // 升级策略：重建数据库
                .build()
            INSTANCE = instance
            instance
        }
    }

}