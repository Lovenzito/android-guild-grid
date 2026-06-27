package com.guild.grid.presentation.create

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.guild.grid.data.local.database.GuildGridDatabaseProvider
import com.guild.grid.data.repository.TableRepository
import com.guild.grid.domain.usecase.CreateBlankTableUseCase
import com.guild.grid.domain.usecase.CreateTableFromTemplateUseCase

class CreateTableViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>,
        extras: CreationExtras
    ): T {
        if (modelClass.isAssignableFrom(CreateTableViewModel::class.java)) {
            val database = GuildGridDatabaseProvider.getDatabase(context.applicationContext)
            val tableRepository = TableRepository(database)
            val createBlankTableUseCase = CreateBlankTableUseCase(tableRepository)
            val createTableFromTemplateUseCase = CreateTableFromTemplateUseCase(tableRepository)

            return CreateTableViewModel(
                createBlankTableUseCase = createBlankTableUseCase,
                createTableFromTemplateUseCase = createTableFromTemplateUseCase
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}