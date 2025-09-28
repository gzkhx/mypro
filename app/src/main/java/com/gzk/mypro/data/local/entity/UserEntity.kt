package com.gzk.mypro.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 本地数据库实体：用户
 * - 仅作为持久化载体，不包含业务逻辑
 */
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val age: Int,
    // 若后续需要与 domain 对齐，可按需扩展：email、phone、website 等
)


