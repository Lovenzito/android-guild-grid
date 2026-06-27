package com.guild.grid.domain.usecase

import com.guild.grid.data.repository.TableRepository

class DeleteRowUseCase(
    private val tableRepository: TableRepository
) {
    suspend operator fun invoke(
        tableId: String,
        rowId: String
    ) {
        require(tableId.isNotBlank()) {
            "Table id cannot be blank."
        }

        require(rowId.isNotBlank()) {
            "Row id cannot be blank."
        }

        tableRepository.deleteRowFromTable(
            tableId = tableId,
            rowId = rowId
        )
    }
}