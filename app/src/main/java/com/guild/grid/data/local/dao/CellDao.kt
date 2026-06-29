package com.guild.grid.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.guild.grid.data.local.entity.CellEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CellDao {

    @Query(
        """
        SELECT table_cells.*
        FROM table_cells
        INNER JOIN table_rows
            ON table_rows.id = table_cells.rowId
        INNER JOIN table_columns
            ON table_columns.id = table_cells.columnId
        WHERE table_cells.tableId = :tableId
        AND table_rows.deletedAt IS NULL
        AND table_columns.deletedAt IS NULL
        ORDER BY table_rows.position ASC,
            table_columns.position ASC
        """
    )
    fun observeCellsByTableId(tableId: String): Flow<List<CellEntity>>

    @Query(
        """
        SELECT table_cells.*
        FROM table_cells
        INNER JOIN table_rows
            ON table_rows.id = table_cells.rowId
        INNER JOIN table_columns
            ON table_columns.id = table_cells.columnId
        WHERE table_cells.tableId = :tableId
        AND table_rows.deletedAt IS NULL
        AND table_columns.deletedAt IS NULL
        ORDER BY table_rows.position ASC,
            table_columns.position ASC
        """
    )
    suspend fun getCellsByTableId(tableId: String): List<CellEntity>

    @Query(
        """
        SELECT *
        FROM table_cells
        ORDER BY tableId ASC, rowId ASC, columnId ASC, id ASC
        """
    )
    suspend fun getCellsForBackup(): List<CellEntity>

    @Query(
        """
        SELECT *
        FROM table_cells
        WHERE rowId = :rowId
        """
    )
    suspend fun getCellsByRowId(rowId: String): List<CellEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCell(cell: CellEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCells(cells: List<CellEntity>)

    @Query(
        """
        DELETE FROM table_cells
        """
    )
    suspend fun deleteAllCells()

    @Update
    suspend fun updateCell(cell: CellEntity)

    @Query(
        """
        UPDATE table_cells
        SET value = :value,
            updatedAt = :updatedAt
        WHERE rowId = :rowId
        AND columnId = :columnId
        """
    )
    suspend fun updateCellValue(
        rowId: String,
        columnId: String,
        value: String,
        updatedAt: Long
    )

    @Query(
        """
        DELETE FROM table_cells
        WHERE rowId = :rowId
        """
    )
    suspend fun deleteCellsByRowId(rowId: String)

    @Query(
        """
        DELETE FROM table_cells
        WHERE columnId = :columnId
        """
    )
    suspend fun deleteCellsByColumnId(columnId: String)
}
