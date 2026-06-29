package com.guild.grid.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.guild.grid.data.local.entity.ColumnEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ColumnDao {

    @Query(
        """
        SELECT *
        FROM table_columns
        WHERE tableId = :tableId
        AND deletedAt IS NULL
        ORDER BY position ASC
        """
    )
    fun observeColumnsByTableId(tableId: String): Flow<List<ColumnEntity>>

    @Query(
        """
        SELECT *
        FROM table_columns
        WHERE tableId = :tableId
        AND deletedAt IS NULL
        ORDER BY position ASC
        """
    )
    suspend fun getColumnsByTableId(tableId: String): List<ColumnEntity>

    @Query(
        """
        SELECT *
        FROM table_columns
        ORDER BY tableId ASC, position ASC, id ASC
        """
    )
    suspend fun getColumnsForBackup(): List<ColumnEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertColumn(column: ColumnEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertColumns(columns: List<ColumnEntity>)

    @Query(
        """
        DELETE FROM table_columns
        """
    )
    suspend fun deleteAllColumns()

    @Update
    suspend fun updateColumn(column: ColumnEntity)

    @Query(
        """
        UPDATE table_columns
        SET name = :name,
            updatedAt = :updatedAt
        WHERE id = :columnId
        """
    )
    suspend fun renameColumn(
        columnId: String,
        name: String,
        updatedAt: Long
    )

    @Query(
        """
        UPDATE table_columns
        SET position = :position,
            updatedAt = :updatedAt
        WHERE id = :columnId
        """
    )
    suspend fun updateColumnPosition(
        columnId: String,
        position: Int,
        updatedAt: Long
    )

    @Query(
        """
        UPDATE table_columns
        SET deletedAt = :deletedAt,
            updatedAt = :deletedAt
        WHERE id = :columnId
        """
    )
    suspend fun softDeleteColumn(
        columnId: String,
        deletedAt: Long
    )
}
