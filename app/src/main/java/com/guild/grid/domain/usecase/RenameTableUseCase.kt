package com.guild.grid.domain.usecase

import com.guild.grid.data.repository.TableRepository

class RenameTableUseCase(
    private val tableRepository: TableRepository
) {
    suspend operator fun invoke(
        tableId: String,
        name: String
    ) {
        val trimmedName = name.trim()

        require(tableId.isNotBlank()) {
            "Table id cannot be blank."
        }

        require(trimmedName.isNotEmpty()) {
            "Table name cannot be empty."
        }

        tableRepository.renameTable(
            tableId = tableId,
            name = trimmedName,
            updatedAt = System.currentTimeMillis()
        )
    }
}