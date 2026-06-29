package com.guild.grid.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.guild.grid.data.local.entity.RowEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RowDao {

    @Query(
        """
        SELECT *
        FROM table_rows
        WHERE tableId = :tableId
        AND deletedAt IS NULL
        ORDER BY position ASC
        """
    )
    fun observeRowsByTableId(tableId: String): Flow<List<RowEntity>>

    @Query(
        """
        SELECT *
        FROM table_rows
        WHERE tableId = :tableId
        AND deletedAt IS NULL
        ORDER BY position ASC
        """
    )
    suspend fun getRowsByTableId(tableId: String): List<RowEntity>

    @Query(
        """
        SELECT *
        FROM table_rows
        ORDER BY tableId ASC, position ASC, id ASC
        """
    )
    suspend fun getRowsForBackup(): List<RowEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertRow(row: RowEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertRows(rows: List<RowEntity>)

    @Query(
        """
        DELETE FROM table_rows
        """
    )
    suspend fun deleteAllRows()

    @Update
    suspend fun updateRow(row: RowEntity)

    @Query(
        """
        UPDATE table_rows
        SET position = :position,
            updatedAt = :updatedAt
        WHERE id = :rowId
        """
    )
    suspend fun updateRowPosition(
        rowId: String,
        position: Int,
        updatedAt: Long
    )

    @Query(
        """
        UPDATE table_rows
        SET deletedAt = :deletedAt,
            updatedAt = :deletedAt
        WHERE id = :rowId
        """
    )
    suspend fun softDeleteRow(
        rowId: String,
        deletedAt: Long
    )
}
