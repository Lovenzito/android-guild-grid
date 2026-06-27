package com.guild.grid.presentation.table

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.guild.grid.data.local.database.GuildGridDatabaseProvider
import com.guild.grid.data.repository.TableRepository
import com.guild.grid.domain.usecase.UpdateCellValueUseCase
import com.guild.grid.domain.usecase.RenameColumnUseCase
import com.guild.grid.domain.usecase.AddRowUseCase
import com.guild.grid.domain.usecase.AddColumnUseCase
import com.guild.grid.domain.usecase.DeleteRowUseCase
import com.guild.grid.domain.usecase.DeleteColumnUseCase
import com.guild.grid.domain.usecase.RenameTableUseCase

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
            val addRowUseCase = AddRowUseCase(tableRepository)
            val addColumnUseCase = AddColumnUseCase(tableRepository)
            val deleteRowUseCase = DeleteRowUseCase(tableRepository)
            val deleteColumnUseCase = DeleteColumnUseCase(tableRepository)
            val renameTableUseCase = RenameTableUseCase(tableRepository)

            return TableDetailViewModel(
                tableId = tableId,
                tableRepository = tableRepository,
                updateCellValueUseCase = updateCellValueUseCase,
                renameColumnUseCase = renameColumnUseCase,
                addRowUseCase = addRowUseCase,
                addColumnUseCase = addColumnUseCase,
                deleteRowUseCase = deleteRowUseCase,
                deleteColumnUseCase = deleteColumnUseCase,
                renameTableUseCase = renameTableUseCase
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}