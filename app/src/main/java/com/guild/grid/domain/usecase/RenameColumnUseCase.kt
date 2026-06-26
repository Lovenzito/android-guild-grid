package com.guild.grid.domain.usecase

import com.guild.grid.data.repository.TableRepository

class RenameColumnUseCase(
    private val tableRepository: TableRepository
) {
    suspend operator fun invoke(
        tableId: String,
        columnId: String,
        name: String
    ) {
        val trimmedName = name.trim()

        require(tableId.isNotBlank()) {
            "Table id cannot be blank."
        }

        require(columnId.isNotBlank()) {
            "Column id cannot be blank."
        }

        require(trimmedName.isNotEmpty()) {
            "Column name cannot be empty."
        }

        tableRepository.renameColumnInTable(
            tableId = tableId,
            columnId = columnId,
            name = trimmedName
        )
    }
}