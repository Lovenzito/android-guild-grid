package com.guild.grid.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.guild.grid.data.local.entity.TableEntity
import com.guild.grid.data.repository.TableRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import com.guild.grid.domain.usecase.DeleteTableUseCase
import kotlinx.coroutines.launch

data class HomeUiState(
    val tables: List<HomeTableItem> = emptyList()
)

class HomeViewModel(
    tableRepository: TableRepository,
    private val deleteTableUseCase: DeleteTableUseCase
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

    fun deleteTable(tableId: String) {
        viewModelScope.launch {
            runCatching {
                deleteTableUseCase(tableId)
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
        updatedLabel = "Atualizado recentemente"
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
        "blank" -> "Tabela em branco"
        "quick_note" -> "Nota rápida"
        "checklist" -> "Lista com itens marcáveis"
        "shopping" -> "Item, quantidade e categoria"
        "inventory" -> "Controle simples de itens e locais"
        "finance" -> "Entradas, saídas e valores"
        "stock" -> "Produtos, quantidades e locais"
        else -> "Tabela personalizada"
    }
}