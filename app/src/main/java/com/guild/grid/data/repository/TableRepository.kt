package com.guild.grid.data.repository

import com.guild.grid.data.local.dao.TableDao
import com.guild.grid.data.local.entity.TableEntity
import kotlinx.coroutines.flow.Flow

class TableRepository(
    private val tableDao: TableDao
) {
    fun observeActiveTables(): Flow<List<TableEntity>> {
        return tableDao.observeActiveTables()
    }

    fun observeTableById(tableId: String): Flow<TableEntity?> {
        return tableDao.observeTableById(tableId)
    }

    suspend fun getTableById(tableId: String): TableEntity? {
        return tableDao.getTableById(tableId)
    }

    suspend fun insertTable(table: TableEntity) {
        tableDao.insertTable(table)
    }

    suspend fun updateTable(table: TableEntity) {
        tableDao.updateTable(table)
    }

    suspend fun renameTable(
        tableId: String,
        name: String,
        updatedAt: Long
    ) {
        tableDao.renameTable(
            tableId = tableId,
            name = name,
            updatedAt = updatedAt
        )
    }

    suspend fun setFavorite(
        tableId: String,
        isFavorite: Boolean,
        updatedAt: Long
    ) {
        tableDao.setFavorite(
            tableId = tableId,
            isFavorite = isFavorite,
            updatedAt = updatedAt
        )
    }
}