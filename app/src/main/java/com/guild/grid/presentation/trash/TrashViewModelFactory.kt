package com.guild.grid.presentation.trash

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.guild.grid.data.local.database.GuildGridDatabaseProvider
import com.guild.grid.data.repository.TableRepository
import com.guild.grid.domain.usecase.EmptyTrashUseCase
import com.guild.grid.domain.usecase.PermanentlyDeleteTrashedTableUseCase
import com.guild.grid.domain.usecase.RestoreTableFromTrashUseCase

class TrashViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>,
        extras: CreationExtras
    ): T {
        if (modelClass.isAssignableFrom(TrashViewModel::class.java)) {
            val database = GuildGridDatabaseProvider.getDatabase(context.applicationContext)
            val tableRepository = TableRepository(database)
            val emptyTrashUseCase = EmptyTrashUseCase(tableRepository)
            val permanentlyDeleteTrashedTableUseCase =
                PermanentlyDeleteTrashedTableUseCase(tableRepository)
            val restoreTableFromTrashUseCase = RestoreTableFromTrashUseCase(tableRepository)

            return TrashViewModel(
                tableRepository = tableRepository,
                emptyTrashUseCase = emptyTrashUseCase,
                permanentlyDeleteTrashedTableUseCase = permanentlyDeleteTrashedTableUseCase,
                restoreTableFromTrashUseCase = restoreTableFromTrashUseCase
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
