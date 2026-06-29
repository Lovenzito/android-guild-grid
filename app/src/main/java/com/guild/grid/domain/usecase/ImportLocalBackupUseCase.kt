package com.guild.grid.domain.usecase

import com.guild.grid.data.backup.BackupJsonParser
import com.guild.grid.data.repository.TableRepository

class ImportLocalBackupUseCase(
    private val tableRepository: TableRepository
) {
    suspend operator fun invoke(content: String) {
        val backup = BackupJsonParser.decode(content)

        tableRepository.importBackup(
            backup = backup
        )
    }
}
