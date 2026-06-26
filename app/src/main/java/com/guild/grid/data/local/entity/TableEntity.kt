package com.guild.grid.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "tables"
)
data class TableEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val templateKey: String,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long? = null,
    val folderId: String? = null,
    val isFavorite: Boolean = false
)