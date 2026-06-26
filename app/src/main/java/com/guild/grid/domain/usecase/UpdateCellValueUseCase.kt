package com.guild.grid.domain.usecase

import com.guild.grid.data.repository.TableRepository

class UpdateCellValueUseCase(
    private val tableRepository: TableRepository
) {
    suspend operator fun invoke(
        tableId: String,
        rowId: String,
        columnId: String,
        value: String
    ) {
        require(tableId.isNotBlank()) {
            "Table id cannot be blank."
        }

        require(rowId.isNotBlank()) {
            "Row id cannot be blank."
        }

        require(columnId.isNotBlank()) {
            "Column id cannot be blank."
        }

        tableRepository.updateCellValueInTable(
            tableId = tableId,
            rowId = rowId,
            columnId = columnId,
            value = value
        )
    }
}