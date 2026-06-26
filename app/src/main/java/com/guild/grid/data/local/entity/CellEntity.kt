package com.guild.grid.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "table_cells",
    foreignKeys = [
        ForeignKey(
            entity = TableEntity::class,
            parentColumns = ["id"],
            childColumns = ["tableId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = RowEntity::class,
            parentColumns = ["id"],
            childColumns = ["rowId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ColumnEntity::class,
            parentColumns = ["id"],
            childColumns = ["columnId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["tableId"]),
        Index(value = ["rowId"]),
        Index(value = ["columnId"]),
        Index(value = ["rowId", "columnId"], unique = true)
    ]
)
data class CellEntity(
    @PrimaryKey
    val id: String,
    val tableId: String,
    val rowId: String,
    val columnId: String,
    val value: String,
    val createdAt: Long,
    val updatedAt: Long
)