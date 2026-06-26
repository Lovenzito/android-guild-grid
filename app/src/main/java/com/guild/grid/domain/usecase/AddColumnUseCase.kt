package com.guild.grid.domain.usecase

import com.guild.grid.data.repository.TableRepository

class AddColumnUseCase(
    private val tableRepository: TableRepository
) {
    suspend operator fun invoke(tableId: String): String {
        require(tableId.isNotBlank()) {
            "Table id cannot be blank."
        }

        return tableRepository.addColumnToTable(
            tableId = tableId
        )
    }
}