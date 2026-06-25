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
import com.guild.grid.presentation.components.GuildScreenDescription
import com.guild.grid.presentation.components.GuildScreenTitle
import com.guild.grid.presentation.components.GuildSectionTitle
import com.guild.grid.presentation.components.GuildEmptyState
import com.guild.grid.presentation.components.GuildTableCard

data class HomeTableItem(
    val id: String,
    val name: String,
    val templateLabel: String,
    val summary: String,
    val updatedLabel: String
)

private val MockHomeTables = listOf(
    HomeTableItem(
        id = "mock-checklist",
        name = "Checklist de viagem",
        templateLabel = "Checklist",
        summary = "4 itens para revisar antes de sair",
        updatedLabel = "Atualizado agora"
    ),
    HomeTableItem(
        id = "mock-shopping",
        name = "Compras do mês",
        templateLabel = "Compras",
        summary = "Item, quantidade e categoria",
        updatedLabel = "Atualizado ontem"
    ),
    HomeTableItem(
        id = "mock-inventory",
        name = "Inventário da casa",
        templateLabel = "Inventário",
        summary = "Controle simples de itens e locais",
        updatedLabel = "Atualizado há 3 dias"
    )
)

@Composable
fun HomeScreen(
    onCreateTableClick: () -> Unit,
    onTableClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    tables: List<HomeTableItem> = MockHomeTables
) {
    GuildScreen(
        modifier = modifier
    ) {
        item {
            HomeHeader(
                onCreateTableClick = onCreateTableClick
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
                    }
                )
            }
        }
    }
}

@Composable
private fun HomeHeader(
    onCreateTableClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        GuildScreenTitle(text = "Guild Grid")

        Spacer(modifier = Modifier.height(8.dp))

        GuildScreenDescription(
            text = "Tabelas, listas e notas estruturadas. Offline, simples e rápido."
        )

        Spacer(modifier = Modifier.height(20.dp))

        GuildFullWidthPrimaryButton(
            text = "+ Nova tabela",
            onClick = onCreateTableClick
        )
    }
}