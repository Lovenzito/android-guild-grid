package com.guild.grid.presentation.trash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.guild.grid.data.local.entity.TableEntity
import com.guild.grid.data.repository.TableRepository
import com.guild.grid.domain.usecase.EmptyTrashUseCase
import com.guild.grid.domain.usecase.PermanentlyDeleteTrashedTableUseCase
import com.guild.grid.domain.usecase.RestoreTableFromTrashUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TrashUiState(
    val tables: List<TrashTableItem> = emptyList()
)

class TrashViewModel(
    tableRepository: TableRepository,
    private val emptyTrashUseCase: EmptyTrashUseCase,
    private val permanentlyDeleteTrashedTableUseCase: PermanentlyDeleteTrashedTableUseCase,
    private val restoreTableFromTrashUseCase: RestoreTableFromTrashUseCase
) : ViewModel() {

    val uiState: StateFlow<TrashUiState> = tableRepository
        .observeTrashedTables()
        .map { tables ->
            TrashUiState(
                tables = tables.map { table ->
                    table.toTrashTableItem()
                }
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TrashUiState()
        )

    fun restoreTable(tableId: String) {
        restoreTable(
            tableId = tableId,
            onRestored = {}
        )
    }

    fun restoreTable(
        tableId: String,
        onRestored: () -> Unit
    ) {
        viewModelScope.launch {
            runCatching {
                restoreTableFromTrashUseCase(tableId)
            }.onSuccess {
                onRestored()
            }
        }
    }

    fun permanentlyDeleteTable(tableId: String) {
        permanentlyDeleteTable(
            tableId = tableId,
            onDeleted = {}
        )
    }

    fun permanentlyDeleteTable(
        tableId: String,
        onDeleted: () -> Unit
    ) {
        viewModelScope.launch {
            runCatching {
                permanentlyDeleteTrashedTableUseCase(tableId)
            }.onSuccess {
                onDeleted()
            }
        }
    }

    fun emptyTrash() {
        emptyTrash(
            onEmptied = {}
        )
    }

    fun emptyTrash(
        onEmptied: () -> Unit
    ) {
        viewModelScope.launch {
            runCatching {
                emptyTrashUseCase()
            }.onSuccess {
                onEmptied()
            }
        }
    }
}

private fun TableEntity.toTrashTableItem(): TrashTableItem {
    return TrashTableItem(
        id = id,
        name = name,
        templateLabel = templateKey.toTemplateLabel(),
        statusLabel = "Na lixeira"
    )
}

private fun String.toTemplateLabel(): String {
    return when (this) {
        "blank" -> "Tabela"
        "quick_note" -> "Nota"
        "checklist" -> "Checklist"
        "shopping" -> "Compras"
        "inventory" -> "Inventário"
        "finance" -> "Finanças"
        "stock" -> "Estoque"
        else -> "Tabela"
    }
}
