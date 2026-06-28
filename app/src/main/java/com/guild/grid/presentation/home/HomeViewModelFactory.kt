package com.guild.grid.presentation.home

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.guild.grid.data.local.database.GuildGridDatabaseProvider
import com.guild.grid.data.repository.TableRepository
import com.guild.grid.domain.usecase.DeleteTableUseCase
import com.guild.grid.domain.usecase.DuplicateTableUseCase
import com.guild.grid.domain.usecase.SetTableFavoriteUseCase

class HomeViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>,
        extras: CreationExtras
    ): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            val database = GuildGridDatabaseProvider.getDatabase(context.applicationContext)
            val tableRepository = TableRepository(database)
            val deleteTableUseCase = DeleteTableUseCase(tableRepository)
            val duplicateTableUseCase = DuplicateTableUseCase(tableRepository)
            val setTableFavoriteUseCase = SetTableFavoriteUseCase(tableRepository)

            return HomeViewModel(
                tableRepository = tableRepository,
                deleteTableUseCase = deleteTableUseCase,
                duplicateTableUseCase = duplicateTableUseCase,
                setTableFavoriteUseCase = setTableFavoriteUseCase
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
