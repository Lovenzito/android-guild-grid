package com.guild.grid.domain.usecase

import com.guild.grid.data.backup.BackupJsonFormatter
import com.guild.grid.data.repository.TableRepository

class ExportLocalBackupUseCase(
    private val tableRepository: TableRepository
) {
    suspend operator fun invoke(): String {
        return BackupJsonFormatter.encode(
            backup = tableRepository.createBackup()
        )
    }
}
