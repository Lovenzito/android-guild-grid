package com.guild.grid.domain.usecase

import com.guild.grid.data.repository.TableRepository

class PermanentlyDeleteTrashedTableUseCase(
    private val tableRepository: TableRepository
) {
    suspend operator fun invoke(tableId: String) {
        require(tableId.isNotBlank()) {
            "Table id cannot be blank."
        }

        tableRepository.permanentlyDeleteTrashedTable(
            tableId = tableId
        )
    }
}
