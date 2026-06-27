package com.guild.grid.domain.usecase

import com.guild.grid.data.repository.TableRepository

class DeleteTableUseCase(
    private val tableRepository: TableRepository
) {
    suspend operator fun invoke(tableId: String) {
        require(tableId.isNotBlank()) {
            "Table id cannot be blank."
        }

        tableRepository.deleteTable(
            tableId = tableId
        )
    }
}