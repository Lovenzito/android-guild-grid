package com.guild.grid.domain.usecase

import com.guild.grid.data.repository.TableRepository

class SetTableFavoriteUseCase(
    private val tableRepository: TableRepository
) {
    suspend operator fun invoke(
        tableId: String,
        isFavorite: Boolean
    ) {
        require(tableId.isNotBlank()) {
            "Table id cannot be blank."
        }

        tableRepository.setFavorite(
            tableId = tableId,
            isFavorite = isFavorite,
            updatedAt = System.currentTimeMillis()
        )
    }
}
