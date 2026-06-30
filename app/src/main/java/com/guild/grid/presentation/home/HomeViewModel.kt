package com.guild.grid.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.guild.grid.data.local.entity.TableEntity
import com.guild.grid.data.repository.TableRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import com.guild.grid.domain.usecase.DuplicateTableUseCase
import com.guild.grid.domain.usecase.ExportLocalBackupUseCase
import com.guild.grid.domain.usecase.ImportLocalBackupUseCase
import com.guild.grid.domain.usecase.MoveTableToTrashUseCase
import com.guild.grid.domain.usecase.RestoreTableFromTrashUseCase
import com.guild.grid.domain.usecase.SetTableFavoriteUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow

data class HomeUiState(
    val tables: List<HomeTableItem> = emptyList()
)

private const val HOME_UPDATED_LABEL_TICK_MS = 60_000L

class HomeViewModel(
    tableRepository: TableRepository,
    private val duplicateTableUseCase: DuplicateTableUseCase,
    private val exportLocalBackupUseCase: ExportLocalBackupUseCase,
    private val importLocalBackupUseCase: ImportLocalBackupUseCase,
    private val moveTableToTrashUseCase: MoveTableToTrashUseCase,
    private val restoreTableFromTrashUseCase: RestoreTableFromTrashUseCase,
    private val setTableFavoriteUseCase: SetTableFavoriteUseCase
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = tableRepository
        .observeActiveTables()
        .combine(homeUpdatedLabelTicker()) { tables, nowMillis ->
            HomeUiState(
                tables = tables.map { table ->
                    table.toHomeTableItem(nowMillis = nowMillis)
                }
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState()
        )

    fun moveTableToTrash(tableId: String) {
        moveTableToTrash(
            tableId = tableId,
            onMoved = {}
        )
    }

    fun moveTableToTrash(
        tableId: String,
        onMoved: () -> Unit
    ) {
        viewModelScope.launch {
            runCatching {
                moveTableToTrashUseCase(tableId)
            }.onSuccess {
                onMoved()
            }
        }
    }

    fun duplicateTable(tableId: String) {
        duplicateTable(
            tableId = tableId,
            onDuplicated = {}
        )
    }

    fun duplicateTable(
        tableId: String,
        onDuplicated: () -> Unit
    ) {
        viewModelScope.launch {
            runCatching {
                duplicateTableUseCase(tableId)
            }.onSuccess {
                onDuplicated()
            }
        }
    }

    fun restoreTableFromTrash(tableId: String) {
        restoreTableFromTrash(
            tableId = tableId,
            onRestored = {}
        )
    }

    fun restoreTableFromTrash(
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

    fun exportBackup(
        onExported: (String) -> Unit,
        onFailed: () -> Unit
    ) {
        viewModelScope.launch {
            runCatching {
                exportLocalBackupUseCase()
            }.onSuccess { backupContent ->
                onExported(backupContent)
            }.onFailure {
                onFailed()
            }
        }
    }

    fun importBackup(
        content: String,
        onImported: () -> Unit,
        onFailed: (Throwable) -> Unit
    ) {
        viewModelScope.launch {
            runCatching {
                importLocalBackupUseCase(content)
            }.onSuccess {
                onImported()
            }.onFailure { error ->
                onFailed(error)
            }
        }
    }

    fun setTableFavorite(
        tableId: String,
        isFavorite: Boolean
    ) {
        viewModelScope.launch {
            runCatching {
                setTableFavoriteUseCase(
                    tableId = tableId,
                    isFavorite = isFavorite
                )
            }
        }
    }
}

private fun homeUpdatedLabelTicker() = flow {
    while (true) {
        emit(System.currentTimeMillis())
        delay(HOME_UPDATED_LABEL_TICK_MS)
    }
}

private fun TableEntity.toHomeTableItem(
    nowMillis: Long
): HomeTableItem {
    return HomeTableItem(
        id = id,
        name = name,
        templateLabel = templateKey.toTemplateLabel(),
        summary = templateKey.toSummary(),
        updatedLabel = formatRelativeUpdatedLabel(
            updatedAtMillis = updatedAt,
            nowMillis = nowMillis
        ),
        isFavorite = isFavorite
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

private fun String.toSummary(): String {
    return when (this) {
        "blank" -> "Personalizado"
        "quick_note" -> "Nota rápida"
        "checklist" -> "Lista com itens marcáveis"
        "shopping" -> "Item, quantidade e categoria"
        "inventory" -> "Controle simples de itens e locais"
        "finance" -> "Entradas, saídas e valores"
        "stock" -> "Produtos, quantidades e locais"
        else -> "Tabela personalizada"
    }
}
