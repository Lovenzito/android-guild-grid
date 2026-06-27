package com.guild.grid.domain.usecase

import com.guild.grid.data.repository.TableRepository

class AddColumnUseCase(
    private val tableRepository: TableRepository
) {
    suspend operator fun invoke(
        tableId: String,
        type: String = "text"
    ): String {
        require(tableId.isNotBlank()) {
            "Table id cannot be blank."
        }

        require(type.isNotBlank()) {
            "Column type cannot be blank."
        }

        return tableRepository.addColumnToTable(
            tableId = tableId,
            type = type
        )
    }
}