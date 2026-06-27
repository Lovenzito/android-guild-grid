package com.guild.grid.presentation.table

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.guild.grid.data.local.entity.CellEntity
import com.guild.grid.data.local.entity.ColumnEntity
import com.guild.grid.data.local.entity.RowEntity
import com.guild.grid.data.repository.TableRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import com.guild.grid.domain.usecase.UpdateCellValueUseCase
import kotlinx.coroutines.launch
import com.guild.grid.domain.usecase.RenameColumnUseCase
import com.guild.grid.domain.usecase.AddRowUseCase
import com.guild.grid.domain.usecase.AddColumnUseCase
import com.guild.grid.domain.usecase.DeleteRowUseCase
import com.guild.grid.domain.usecase.DeleteColumnUseCase
import com.guild.grid.domain.usecase.RenameTableUseCase

data class TableDetailUiState(
    val isLoading: Boolean = true,
    val tableName: String = "",
    val templateKey: String = "blank",
    val columns: List<MockTableColumn> = emptyList(),
    val rows: List<MockTableRow> = emptyList(),
    val errorMessage: String? = null
)

class TableDetailViewModel(
    private val tableId: String,
    tableRepository: TableRepository,
    private val updateCellValueUseCase: UpdateCellValueUseCase,
    private val renameColumnUseCase: RenameColumnUseCase,
    private val addRowUseCase: AddRowUseCase,
    private val addColumnUseCase: AddColumnUseCase,
    private val deleteRowUseCase: DeleteRowUseCase,
    private val deleteColumnUseCase: DeleteColumnUseCase,
    private val renameTableUseCase: RenameTableUseCase
) : ViewModel() {

    val uiState: StateFlow<TableDetailUiState> = combine(
        tableRepository.observeTableById(tableId),
        tableRepository.observeColumnsByTableId(tableId),
        tableRepository.observeRowsByTableId(tableId),
        tableRepository.observeCellsByTableId(tableId)
    ) { table, columns, rows, cells ->
        if (table == null) {
            TableDetailUiState(
                isLoading = false,
                errorMessage = "Tabela não encontrada."
            )
        } else {
            TableDetailUiState(
                isLoading = false,
                tableName = table.name,
                templateKey = table.templateKey,
                columns = columns.toMockColumns(),
                rows = rows.toMockRows(cells)
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TableDetailUiState()
    )

    fun updateCellValue(
        rowId: String,
        columnId: String,
        value: String
    ) {
        viewModelScope.launch {
            runCatching {
                updateCellValueUseCase(
                    tableId = tableId,
                    rowId = rowId,
                    columnId = columnId,
                    value = value
                )
            }
        }
    }

    fun renameColumn(
        columnId: String,
        name: String
    ) {
        viewModelScope.launch {
            runCatching {
                renameColumnUseCase(
                    tableId = tableId,
                    columnId = columnId,
                    name = name
                )
            }
        }
    }

    fun addRow() {
        viewModelScope.launch {
            runCatching {
                addRowUseCase(tableId)
            }
        }
    }

    fun addColumn() {
        viewModelScope.launch {
            runCatching {
                addColumnUseCase(tableId)
            }
        }
    }

    fun addBooleanColumn() {
        viewModelScope.launch {
            runCatching {
                addColumnUseCase(
                    tableId = tableId,
                    type = "boolean"
                )
            }
        }
    }

    fun deleteRow(rowId: String) {
        viewModelScope.launch {
            runCatching {
                deleteRowUseCase(
                    tableId = tableId,
                    rowId = rowId
                )
            }
        }
    }

    fun deleteColumn(columnId: String) {
        viewModelScope.launch {
            runCatching {
                deleteColumnUseCase(
                    tableId = tableId,
                    columnId = columnId
                )
            }
        }
    }

    fun renameTable(name: String) {
        viewModelScope.launch {
            runCatching {
                renameTableUseCase(
                    tableId = tableId,
                    name = name
                )
            }
        }
    }
}

private fun List<ColumnEntity>.toMockColumns(): List<MockTableColumn> {
    return map { column ->
        MockTableColumn(
            id = column.id,
            name = column.name,
            type = column.type
        )
    }
}

private fun List<RowEntity>.toMockRows(
    cells: List<CellEntity>
): List<MockTableRow> {
    val cellsByRowId = cells.groupBy { cell ->
        cell.rowId
    }

    return map { row ->
        val rowCells = cellsByRowId[row.id].orEmpty()

        MockTableRow(
            id = row.id,
            values = rowCells.associate { cell ->
                cell.columnId to cell.value
            }
        )
    }
}