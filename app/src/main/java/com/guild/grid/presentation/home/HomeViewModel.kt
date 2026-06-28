package com.guild.grid.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.guild.grid.data.local.entity.TableEntity
import com.guild.grid.data.repository.TableRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import com.guild.grid.domain.usecase.DuplicateTableUseCase
import com.guild.grid.domain.usecase.MoveTableToTrashUseCase
import com.guild.grid.domain.usecase.SetTableFavoriteUseCase
import kotlinx.coroutines.launch

data class HomeUiState(
    val tables: List<HomeTableItem> = emptyList()
)

class HomeViewModel(
    tableRepository: TableRepository,
    private val duplicateTableUseCase: DuplicateTableUseCase,
    private val moveTableToTrashUseCase: MoveTableToTrashUseCase,
    private val setTableFavoriteUseCase: SetTableFavoriteUseCase
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = tableRepository
        .observeActiveTables()
        .map { tables ->
            HomeUiState(
                tables = tables.map { table ->
                    table.toHomeTableItem()
                }
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState()
        )

    fun moveTableToTrash(tableId: String) {
        viewModelScope.launch {
            runCatching {
                moveTableToTrashUseCase(tableId)
            }
        }
    }

    fun duplicateTable(tableId: String) {
        viewModelScope.launch {
            runCatching {
                duplicateTableUseCase(tableId)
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

private fun TableEntity.toHomeTableItem(): HomeTableItem {
    return HomeTableItem(
        id = id,
        name = name,
        templateLabel = templateKey.toTemplateLabel(),
        summary = templateKey.toSummary(),
        updatedLabel = "Atualizado recentemente",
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
