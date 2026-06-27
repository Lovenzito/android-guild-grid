package com.guild.grid.presentation.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.guild.grid.domain.usecase.CreateBlankTableUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.guild.grid.domain.usecase.CreateTableFromTemplateUseCase

data class CreateTableUiState(
    val tableName: String = "",
    val isCreating: Boolean = false,
    val errorMessage: String? = null,
    val createdTableId: String? = null
) {
    val canCreateBlankTable: Boolean
        get() = tableName.trim().isNotEmpty() && !isCreating
}

class CreateTableViewModel(
    private val createBlankTableUseCase: CreateBlankTableUseCase,
    private val createTableFromTemplateUseCase: CreateTableFromTemplateUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateTableUiState())
    val uiState: StateFlow<CreateTableUiState> = _uiState.asStateFlow()

    fun onTableNameChange(value: String) {
        _uiState.update { currentState ->
            currentState.copy(
                tableName = value,
                errorMessage = null
            )
        }
    }

    fun createBlankTable() {
        val currentState = _uiState.value

        if (currentState.isCreating) {
            return
        }

        val tableName = currentState.tableName.trim()

        if (tableName.isEmpty()) {
            _uiState.update { state ->
                state.copy(
                    errorMessage = "Informe um nome para criar a tabela."
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    isCreating = true,
                    errorMessage = null,
                    createdTableId = null
                )
            }

            runCatching {
                createBlankTableUseCase(tableName)
            }.onSuccess { tableId ->
                _uiState.update { state ->
                    state.copy(
                        isCreating = false,
                        createdTableId = tableId
                    )
                }
            }.onFailure { error ->
                _uiState.update { state ->
                    state.copy(
                        isCreating = false,
                        errorMessage = error.message ?: "Não foi possível criar a tabela."
                    )
                }
            }
        }
    }

    fun consumeCreatedTableId() {
        _uiState.update { state ->
            state.copy(
                createdTableId = null
            )
        }
    }

    fun createTableFromTemplate(templateKey: String) {
        val currentState = _uiState.value

        if (currentState.isCreating) {
            return
        }

        val tableName = currentState.tableName.trim()

        if (tableName.isEmpty()) {
            _uiState.update { state ->
                state.copy(
                    errorMessage = "Informe um nome para criar a tabela."
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    isCreating = true,
                    errorMessage = null,
                    createdTableId = null
                )
            }

            runCatching {
                createTableFromTemplateUseCase(
                    name = tableName,
                    templateKey = templateKey
                )
            }.onSuccess { tableId ->
                _uiState.update { state ->
                    state.copy(
                        isCreating = false,
                        createdTableId = tableId
                    )
                }
            }.onFailure { error ->
                _uiState.update { state ->
                    state.copy(
                        isCreating = false,
                        errorMessage = error.message ?: "Não foi possível criar a tabela."
                    )
                }
            }
        }
    }
}