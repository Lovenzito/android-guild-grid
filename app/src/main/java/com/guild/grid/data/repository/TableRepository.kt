package com.guild.grid.data.repository

import com.guild.grid.data.backup.BackupCell
import com.guild.grid.data.backup.BackupColumn
import com.guild.grid.data.backup.BackupRow
import com.guild.grid.data.backup.BackupTable
import com.guild.grid.data.backup.GUILD_GRID_BACKUP_VERSION
import com.guild.grid.data.backup.GuildGridBackup
import com.guild.grid.data.local.database.GuildGridDatabase
import com.guild.grid.data.local.entity.CellEntity
import com.guild.grid.data.local.entity.ColumnEntity
import com.guild.grid.data.local.entity.RowEntity
import com.guild.grid.data.local.entity.TableEntity
import kotlinx.coroutines.flow.Flow
import androidx.room.withTransaction
import java.util.UUID

data class TableColumnSpec(
    val name: String,
    val type: String = "text",
    val defaultValue: String = ""
)

class TableRepository(
    private val database: GuildGridDatabase
) {
    private val tableDao = database.tableDao()
    private val columnDao = database.columnDao()
    private val rowDao = database.rowDao()
    private val cellDao = database.cellDao()

    fun observeActiveTables(): Flow<List<TableEntity>> {
        return tableDao.observeActiveTables()
    }

    fun observeTrashedTables(): Flow<List<TableEntity>> {
        return tableDao.observeTrashedTables()
    }

    fun observeTableById(tableId: String): Flow<TableEntity?> {
        return tableDao.observeTableById(tableId)
    }

    suspend fun getTableById(tableId: String): TableEntity? {
        return tableDao.getTableById(tableId)
    }

    suspend fun createBackup(): GuildGridBackup {
        return database.withTransaction {
            GuildGridBackup(
                tables = tableDao.getTablesForBackup().map { table ->
                    table.toBackupTable()
                },
                columns = columnDao.getColumnsForBackup().map { column ->
                    column.toBackupColumn()
                },
                rows = rowDao.getRowsForBackup().map { row ->
                    row.toBackupRow()
                },
                cells = cellDao.getCellsForBackup().map { cell ->
                    cell.toBackupCell()
                }
            )
        }
    }

    suspend fun importBackup(backup: GuildGridBackup) {
        require(backup.version == GUILD_GRID_BACKUP_VERSION) {
            "Backup version is not supported."
        }

        database.withTransaction {
            cellDao.deleteAllCells()
            rowDao.deleteAllRows()
            columnDao.deleteAllColumns()
            tableDao.deleteAllTables()

            if (backup.tables.isNotEmpty()) {
                tableDao.insertTables(
                    tables = backup.tables.map { table ->
                        table.toTableEntity()
                    }
                )
            }

            if (backup.columns.isNotEmpty()) {
                columnDao.insertColumns(
                    columns = backup.columns.map { column ->
                        column.toColumnEntity()
                    }
                )
            }

            if (backup.rows.isNotEmpty()) {
                rowDao.insertRows(
                    rows = backup.rows.map { row ->
                        row.toRowEntity()
                    }
                )
            }

            if (backup.cells.isNotEmpty()) {
                cellDao.insertCells(
                    cells = backup.cells.map { cell ->
                        cell.toCellEntity()
                    }
                )
            }
        }
    }

    suspend fun insertTable(table: TableEntity) {
        tableDao.insertTable(table)
    }

    suspend fun createBlankTable(name: String): String {
        return createTableWithColumns(
            name = name,
            templateKey = "blank",
            columnSpecs = listOf(
                TableColumnSpec(name = "Coluna 1")
            )
        )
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

    suspend fun duplicateTable(tableId: String): String {
        val sourceTable = tableDao.getTableById(tableId)
            ?: error("Table not found.")

        require(sourceTable.deletedAt == null) {
            "Deleted tables cannot be duplicated."
        }

        val sourceColumns = columnDao.getColumnsByTableId(tableId)
        val sourceRows = rowDao.getRowsByTableId(tableId)
        val sourceCells = cellDao.getCellsByTableId(tableId)

        require(sourceColumns.isNotEmpty()) {
            "A table must have at least one column."
        }

        val now = System.currentTimeMillis()
        val duplicateTableId = UUID.randomUUID().toString()

        val duplicateTable = TableEntity(
            id = duplicateTableId,
            name = "${sourceTable.name} (copia)",
            templateKey = sourceTable.templateKey,
            createdAt = now,
            updatedAt = now,
            deletedAt = null,
            folderId = sourceTable.folderId,
            isFavorite = false
        )

        val columnIdMap = sourceColumns.associate { column ->
            column.id to UUID.randomUUID().toString()
        }
        val rowIdMap = sourceRows.associate { row ->
            row.id to UUID.randomUUID().toString()
        }

        val duplicateColumns = sourceColumns.map { column ->
            column.copy(
                id = columnIdMap.getValue(column.id),
                tableId = duplicateTableId,
                createdAt = now,
                updatedAt = now,
                deletedAt = null
            )
        }
        val duplicateRows = sourceRows.map { row ->
            row.copy(
                id = rowIdMap.getValue(row.id),
                tableId = duplicateTableId,
                createdAt = now,
                updatedAt = now,
                deletedAt = null
            )
        }
        val duplicateCells = sourceCells.mapNotNull { cell ->
            val duplicateRowId = rowIdMap[cell.rowId]
            val duplicateColumnId = columnIdMap[cell.columnId]

            if (duplicateRowId == null || duplicateColumnId == null) {
                null
            } else {
                cell.copy(
                    id = UUID.randomUUID().toString(),
                    tableId = duplicateTableId,
                    rowId = duplicateRowId,
                    columnId = duplicateColumnId,
                    createdAt = now,
                    updatedAt = now
                )
            }
        }

        database.withTransaction {
            tableDao.insertTable(duplicateTable)
            columnDao.insertColumns(duplicateColumns)

            if (duplicateRows.isNotEmpty()) {
                rowDao.insertRows(duplicateRows)
            }

            if (duplicateCells.isNotEmpty()) {
                cellDao.insertCells(duplicateCells)
            }
        }

        return duplicateTableId
    }

    fun observeColumnsByTableId(tableId: String): Flow<List<ColumnEntity>> {
        return columnDao.observeColumnsByTableId(tableId)
    }

    suspend fun getColumnsByTableId(tableId: String): List<ColumnEntity> {
        return columnDao.getColumnsByTableId(tableId)
    }

    suspend fun insertColumn(column: ColumnEntity) {
        columnDao.insertColumn(column)
    }

    suspend fun insertColumns(columns: List<ColumnEntity>) {
        columnDao.insertColumns(columns)
    }

    suspend fun renameColumn(
        columnId: String,
        name: String,
        updatedAt: Long
    ) {
        columnDao.renameColumn(
            columnId = columnId,
            name = name,
            updatedAt = updatedAt
        )
    }

    suspend fun updateColumnPosition(
        columnId: String,
        position: Int,
        updatedAt: Long
    ) {
        columnDao.updateColumnPosition(
            columnId = columnId,
            position = position,
            updatedAt = updatedAt
        )
    }

    suspend fun softDeleteColumn(
        columnId: String,
        deletedAt: Long
    ) {
        columnDao.softDeleteColumn(
            columnId = columnId,
            deletedAt = deletedAt
        )
    }

    fun observeRowsByTableId(tableId: String): Flow<List<RowEntity>> {
        return rowDao.observeRowsByTableId(tableId)
    }

    suspend fun getRowsByTableId(tableId: String): List<RowEntity> {
        return rowDao.getRowsByTableId(tableId)
    }

    suspend fun insertRow(row: RowEntity) {
        rowDao.insertRow(row)
    }

    suspend fun insertRows(rows: List<RowEntity>) {
        rowDao.insertRows(rows)
    }

    suspend fun updateRowPosition(
        rowId: String,
        position: Int,
        updatedAt: Long
    ) {
        rowDao.updateRowPosition(
            rowId = rowId,
            position = position,
            updatedAt = updatedAt
        )
    }

    suspend fun softDeleteRow(
        rowId: String,
        deletedAt: Long
    ) {
        rowDao.softDeleteRow(
            rowId = rowId,
            deletedAt = deletedAt
        )
    }

    fun observeCellsByTableId(tableId: String): Flow<List<CellEntity>> {
        return cellDao.observeCellsByTableId(tableId)
    }

    suspend fun getCellsByTableId(tableId: String): List<CellEntity> {
        return cellDao.getCellsByTableId(tableId)
    }

    suspend fun getCellsByRowId(rowId: String): List<CellEntity> {
        return cellDao.getCellsByRowId(rowId)
    }

    suspend fun insertCell(cell: CellEntity) {
        cellDao.insertCell(cell)
    }

    suspend fun insertCells(cells: List<CellEntity>) {
        cellDao.insertCells(cells)
    }

    suspend fun updateCell(cell: CellEntity) {
        cellDao.updateCell(cell)
    }

    suspend fun updateCellValue(
        rowId: String,
        columnId: String,
        value: String,
        updatedAt: Long
    ) {
        cellDao.updateCellValue(
            rowId = rowId,
            columnId = columnId,
            value = value,
            updatedAt = updatedAt
        )
    }

    suspend fun deleteCellsByRowId(rowId: String) {
        cellDao.deleteCellsByRowId(rowId)
    }

    suspend fun deleteCellsByColumnId(columnId: String) {
        cellDao.deleteCellsByColumnId(columnId)
    }

    suspend fun updateCellValueInTable(
        tableId: String,
        rowId: String,
        columnId: String,
        value: String
    ) {
        val now = System.currentTimeMillis()

        database.withTransaction {
            cellDao.updateCellValue(
                rowId = rowId,
                columnId = columnId,
                value = value,
                updatedAt = now
            )

            tableDao.touchTable(
                tableId = tableId,
                updatedAt = now
            )
        }
    }

    suspend fun renameColumnInTable(
        tableId: String,
        columnId: String,
        name: String
    ) {
        val now = System.currentTimeMillis()

        database.withTransaction {
            columnDao.renameColumn(
                columnId = columnId,
                name = name,
                updatedAt = now
            )

            tableDao.touchTable(
                tableId = tableId,
                updatedAt = now
            )
        }
    }

    suspend fun addRowToTable(tableId: String): String {
        val now = System.currentTimeMillis()

        val columns = columnDao.getColumnsByTableId(tableId)
        val rows = rowDao.getRowsByTableId(tableId)

        val nextPosition = (rows.maxOfOrNull { row ->
            row.position
        } ?: -1) + 1

        val rowId = UUID.randomUUID().toString()

        val row = RowEntity(
            id = rowId,
            tableId = tableId,
            position = nextPosition,
            createdAt = now,
            updatedAt = now
        )

        val cells = columns.map { column ->
            CellEntity(
                id = UUID.randomUUID().toString(),
                tableId = tableId,
                rowId = rowId,
                columnId = column.id,
                value = "",
                createdAt = now,
                updatedAt = now
            )
        }

        database.withTransaction {
            rowDao.insertRow(row)

            if (cells.isNotEmpty()) {
                cellDao.insertCells(cells)
            }

            tableDao.touchTable(
                tableId = tableId,
                updatedAt = now
            )
        }

        return rowId
    }

    suspend fun addColumnToTable(
        tableId: String,
        type: String = "text"
    ): String {
        val now = System.currentTimeMillis()

        val columns = columnDao.getColumnsByTableId(tableId)
        val rows = rowDao.getRowsByTableId(tableId)

        val nextPosition = (columns.maxOfOrNull { column ->
            column.position
        } ?: -1) + 1

        val columnId = UUID.randomUUID().toString()

        val columnName = when (type) {
            "boolean" -> "Checkbox ${nextPosition + 1}"
            else -> "Coluna ${nextPosition + 1}"
        }

        val defaultValue = when (type) {
            "boolean" -> "false"
            else -> ""
        }

        val column = ColumnEntity(
            id = columnId,
            tableId = tableId,
            name = columnName,
            type = type,
            position = nextPosition,
            createdAt = now,
            updatedAt = now
        )

        val cells = rows.map { row ->
            CellEntity(
                id = UUID.randomUUID().toString(),
                tableId = tableId,
                rowId = row.id,
                columnId = columnId,
                value = defaultValue,
                createdAt = now,
                updatedAt = now
            )
        }

        database.withTransaction {
            columnDao.insertColumn(column)

            if (cells.isNotEmpty()) {
                cellDao.insertCells(cells)
            }

            tableDao.touchTable(
                tableId = tableId,
                updatedAt = now
            )
        }

        return columnId
    }

    suspend fun deleteRowFromTable(
        tableId: String,
        rowId: String
    ) {
        val now = System.currentTimeMillis()

        database.withTransaction {
            cellDao.deleteCellsByRowId(rowId)

            rowDao.softDeleteRow(
                rowId = rowId,
                deletedAt = now
            )

            tableDao.touchTable(
                tableId = tableId,
                updatedAt = now
            )
        }
    }

    suspend fun deleteColumnFromTable(
        tableId: String,
        columnId: String
    ) {
        val now = System.currentTimeMillis()

        database.withTransaction {
            val activeColumns = columnDao.getColumnsByTableId(tableId)

            require(activeColumns.any { column ->
                column.id == columnId
            }) {
                "Column not found."
            }

            require(activeColumns.size > 1) {
                "A table must have at least one column."
            }

            cellDao.deleteCellsByColumnId(columnId)

            columnDao.softDeleteColumn(
                columnId = columnId,
                deletedAt = now
            )

            tableDao.touchTable(
                tableId = tableId,
                updatedAt = now
            )
        }
    }

    suspend fun moveTableToTrash(tableId: String) {
        val now = System.currentTimeMillis()

        tableDao.moveTableToTrash(
            tableId = tableId,
            deletedAt = now
        )
    }

    suspend fun restoreTableFromTrash(tableId: String) {
        tableDao.restoreTableFromTrash(
            tableId = tableId,
            updatedAt = System.currentTimeMillis()
        )
    }

    suspend fun permanentlyDeleteTrashedTable(tableId: String) {
        tableDao.permanentlyDeleteTrashedTable(tableId)
    }

    suspend fun emptyTrash() {
        tableDao.emptyTrash()
    }

    suspend fun createTableWithColumns(
        name: String,
        templateKey: String,
        columnSpecs: List<TableColumnSpec>
    ): String {
        require(columnSpecs.isNotEmpty()) {
            "A table must have at least one column."
        }

        val now = System.currentTimeMillis()

        val tableId = UUID.randomUUID().toString()
        val rowId = UUID.randomUUID().toString()

        val table = TableEntity(
            id = tableId,
            name = name,
            templateKey = templateKey,
            createdAt = now,
            updatedAt = now
        )

        val columns = columnSpecs.mapIndexed { index, spec ->
            ColumnEntity(
                id = UUID.randomUUID().toString(),
                tableId = tableId,
                name = spec.name,
                type = spec.type,
                position = index,
                createdAt = now,
                updatedAt = now
            )
        }

        val row = RowEntity(
            id = rowId,
            tableId = tableId,
            position = 0,
            createdAt = now,
            updatedAt = now
        )

        val cells = columns.mapIndexed { index, column ->
            val spec = columnSpecs[index]

            CellEntity(
                id = UUID.randomUUID().toString(),
                tableId = tableId,
                rowId = rowId,
                columnId = column.id,
                value = spec.defaultValue,
                createdAt = now,
                updatedAt = now
            )
        }

        database.withTransaction {
            tableDao.insertTable(table)
            columnDao.insertColumns(columns)
            rowDao.insertRow(row)
            cellDao.insertCells(cells)
        }

        return tableId
    }

}

private fun TableEntity.toBackupTable(): BackupTable {
    return BackupTable(
        id = id,
        name = name,
        templateKey = templateKey,
        createdAt = createdAt,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
        folderId = folderId,
        isFavorite = isFavorite
    )
}

private fun ColumnEntity.toBackupColumn(): BackupColumn {
    return BackupColumn(
        id = id,
        tableId = tableId,
        name = name,
        type = type,
        position = position,
        createdAt = createdAt,
        updatedAt = updatedAt,
        deletedAt = deletedAt
    )
}

private fun RowEntity.toBackupRow(): BackupRow {
    return BackupRow(
        id = id,
        tableId = tableId,
        position = position,
        createdAt = createdAt,
        updatedAt = updatedAt,
        deletedAt = deletedAt
    )
}

private fun CellEntity.toBackupCell(): BackupCell {
    return BackupCell(
        id = id,
        tableId = tableId,
        rowId = rowId,
        columnId = columnId,
        value = value,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

private fun BackupTable.toTableEntity(): TableEntity {
    return TableEntity(
        id = id,
        name = name,
        templateKey = templateKey,
        createdAt = createdAt,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
        folderId = folderId,
        isFavorite = isFavorite
    )
}

private fun BackupColumn.toColumnEntity(): ColumnEntity {
    return ColumnEntity(
        id = id,
        tableId = tableId,
        name = name,
        type = type,
        position = position,
        createdAt = createdAt,
        updatedAt = updatedAt,
        deletedAt = deletedAt
    )
}

private fun BackupRow.toRowEntity(): RowEntity {
    return RowEntity(
        id = id,
        tableId = tableId,
        position = position,
        createdAt = createdAt,
        updatedAt = updatedAt,
        deletedAt = deletedAt
    )
}

private fun BackupCell.toCellEntity(): CellEntity {
    return CellEntity(
        id = id,
        tableId = tableId,
        rowId = rowId,
        columnId = columnId,
        value = value,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}
