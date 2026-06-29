package com.guild.grid.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.guild.grid.data.local.entity.TableEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TableDao {

    @Query(
        """
        SELECT *
        FROM tables
        WHERE deletedAt IS NULL
        ORDER BY isFavorite DESC, updatedAt DESC
        """
    )
    fun observeActiveTables(): Flow<List<TableEntity>>

    @Query(
        """
        SELECT *
        FROM tables
        WHERE deletedAt IS NOT NULL
        ORDER BY deletedAt DESC
        """
    )
    fun observeTrashedTables(): Flow<List<TableEntity>>

    @Query(
        """
        SELECT *
        FROM tables
        WHERE id = :tableId
        AND deletedAt IS NULL
        LIMIT 1
        """
    )
    fun observeTableById(tableId: String): Flow<TableEntity?>

    @Query(
        """
        SELECT *
        FROM tables
        WHERE id = :tableId
        LIMIT 1
        """
    )
    suspend fun getTableById(tableId: String): TableEntity?

    @Query(
        """
        SELECT *
        FROM tables
        ORDER BY updatedAt DESC, id ASC
        """
    )
    suspend fun getTablesForBackup(): List<TableEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTable(table: TableEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTables(tables: List<TableEntity>)

    @Update
    suspend fun updateTable(table: TableEntity)

    @Query(
        """
        UPDATE tables
        SET name = :name,
            updatedAt = :updatedAt
        WHERE id = :tableId
        """
    )
    suspend fun renameTable(
        tableId: String,
        name: String,
        updatedAt: Long
    )

    @Query(
        """
        UPDATE tables
        SET isFavorite = :isFavorite,
            updatedAt = :updatedAt
        WHERE id = :tableId
        """
    )
    suspend fun setFavorite(
        tableId: String,
        isFavorite: Boolean,
        updatedAt: Long
    )

    @Query(
        """
    UPDATE tables
    SET updatedAt = :updatedAt
    WHERE id = :tableId
    """
    )
    suspend fun touchTable(
        tableId: String,
        updatedAt: Long
    )

    @Query(
        """
    UPDATE tables
    SET deletedAt = :deletedAt,
        updatedAt = :deletedAt
    WHERE id = :tableId
    AND deletedAt IS NULL
    """
    )
    suspend fun moveTableToTrash(
        tableId: String,
        deletedAt: Long
    )

    @Query(
        """
    UPDATE tables
    SET deletedAt = NULL,
        updatedAt = :updatedAt
    WHERE id = :tableId
    AND deletedAt IS NOT NULL
    """
    )
    suspend fun restoreTableFromTrash(
        tableId: String,
        updatedAt: Long
    )

    @Query(
        """
    DELETE FROM tables
    WHERE id = :tableId
    AND deletedAt IS NOT NULL
    """
    )
    suspend fun permanentlyDeleteTrashedTable(tableId: String): Int

    @Query(
        """
    DELETE FROM tables
    WHERE deletedAt IS NOT NULL
    """
    )
    suspend fun emptyTrash(): Int

    @Query(
        """
    DELETE FROM tables
    """
    )
    suspend fun deleteAllTables()
}
