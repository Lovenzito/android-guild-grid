package com.guild.grid.presentation.table

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.guild.grid.data.local.database.GuildGridDatabaseProvider
import com.guild.grid.data.repository.TableRepository
import com.guild.grid.domain.usecase.UpdateCellValueUseCase
import com.guild.grid.domain.usecase.RenameColumnUseCase

class TableDetailViewModelFactory(
    private val context: Context,
    private val tableId: String
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>,
        extras: CreationExtras
    ): T {
        if (modelClass.isAssignableFrom(TableDetailViewModel::class.java)) {
            val database = GuildGridDatabaseProvider.getDatabase(context.applicationContext)
            val tableRepository = TableRepository(database)
            val updateCellValueUseCase = UpdateCellValueUseCase(tableRepository)
            val renameColumnUseCase = RenameColumnUseCase(tableRepository)

            return TableDetailViewModel(
                tableId = tableId,
                tableRepository = tableRepository,
                updateCellValueUseCase = updateCellValueUseCase,
                renameColumnUseCase = renameColumnUseCase
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}