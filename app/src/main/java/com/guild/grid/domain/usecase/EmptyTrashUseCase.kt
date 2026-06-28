package com.guild.grid.domain.usecase

import com.guild.grid.data.repository.TableRepository

class EmptyTrashUseCase(
    private val tableRepository: TableRepository
) {
    suspend operator fun invoke() {
        tableRepository.emptyTrash()
    }
}
