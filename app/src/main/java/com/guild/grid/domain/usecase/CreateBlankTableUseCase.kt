package com.guild.grid.domain.usecase

import com.guild.grid.data.repository.TableRepository

class CreateBlankTableUseCase(
    private val tableRepository: TableRepository
) {
    suspend operator fun invoke(name: String): String {
        val trimmedName = name.trim()

        require(trimmedName.isNotEmpty()) {
            "Table name cannot be empty."
        }

        return tableRepository.createBlankTable(
            name = trimmedName
        )
    }
}