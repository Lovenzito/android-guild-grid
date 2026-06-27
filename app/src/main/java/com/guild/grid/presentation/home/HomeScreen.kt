package com.guild.grid.presentation.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.guild.grid.presentation.components.GuildFullWidthPrimaryButton
import com.guild.grid.presentation.components.GuildScreen
import com.guild.grid.presentation.components.GuildSectionTitle
import com.guild.grid.presentation.components.GuildEmptyState
import com.guild.grid.presentation.components.GuildTableCard
import com.guild.grid.presentation.components.GuildScreenHeader
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.guild.grid.presentation.components.GuildConfirmDialog

data class HomeTableItem(
    val id: String,
    val name: String,
    val templateLabel: String,
    val summary: String,
    val updatedLabel: String
)

@Composable
fun HomeScreen(
    tables: List<HomeTableItem>,
    onCreateTableClick: () -> Unit,
    onTableClick: (String) -> Unit,
    onDeleteTableClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {

    var tablePendingDeletion by remember {
        mutableStateOf<HomeTableItem?>(null)
    }

    val pendingTable = tablePendingDeletion

    if (pendingTable != null) {
        GuildConfirmDialog(
            title = "Excluir tabela?",
            message = "A tabela \"${pendingTable.name}\" será removida da Home. Esta ação poderá ser melhorada depois com lixeira e restauração.",
            confirmText = "Excluir",
            dismissText = "Cancelar",
            isDestructive = true,
            onConfirm = {
                onDeleteTableClick(pendingTable.id)
                tablePendingDeletion = null
            },
            onDismiss = {
                tablePendingDeletion = null
            }
        )
    }

    GuildScreen(
        modifier = modifier
    ) {
        item {
            HomeHeader(
                onCreateTableClick = onCreateTableClick,
                showCreateButton = tables.isNotEmpty()
            )
        }

        if (tables.isEmpty()) {
            item {
                GuildEmptyState(
                    title = "Nada por aqui ainda",
                    description = "Crie sua primeira tabela, checklist ou lista estruturada.",
                    actionText = "Criar primeira tabela",
                    onActionClick = onCreateTableClick
                )
            }
        } else {
            item {
                GuildSectionTitle(text = "Recentes")
            }

            items(
                items = tables,
                key = { table -> table.id }
            ) { table ->
                GuildTableCard(
                    name = table.name,
                    templateLabel = table.templateLabel,
                    summary = table.summary,
                    updatedLabel = table.updatedLabel,
                    onClick = {
                        onTableClick(table.id)
                    },
                    onDeleteClick = {
                        tablePendingDeletion = table
                    }
                )
            }
        }
    }
}

@Composable
private fun HomeHeader(
    onCreateTableClick: () -> Unit,
    showCreateButton: Boolean
)  {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        GuildScreenHeader(
            title = "Guild Grid",
            description = "Tabelas, listas e notas estruturadas. Offline, simples e rápido."
        )

        if (showCreateButton) {
            Spacer(modifier = Modifier.height(20.dp))

            GuildFullWidthPrimaryButton(
                text = "+ Nova tabela",
                onClick = onCreateTableClick
            )
        }
    }
}