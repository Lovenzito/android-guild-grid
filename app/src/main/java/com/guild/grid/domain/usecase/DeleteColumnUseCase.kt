package com.guild.grid.domain.usecase

import com.guild.grid.data.repository.TableRepository

class DeleteColumnUseCase(
    private val tableRepository: TableRepository
) {
    suspend operator fun invoke(
        tableId: String,
        columnId: String
    ) {
        require(tableId.isNotBlank()) {
            "Table id cannot be blank."
        }

        require(columnId.isNotBlank()) {
            "Column id cannot be blank."
        }

        tableRepository.deleteColumnFromTable(
            tableId = tableId,
            columnId = columnId
        )
    }
}