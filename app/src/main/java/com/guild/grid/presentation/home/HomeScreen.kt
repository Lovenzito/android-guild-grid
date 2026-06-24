package com.guild.grid.presentation.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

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
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                HomeHeader(
                    onCreateTableClick = onCreateTableClick
                )
            }

            if (tables.isEmpty()) {
                item {
                    HomeEmptyState(
                        onCreateTableClick = onCreateTableClick
                    )
                }
            } else {
                item {
                    Text(
                        text = "Recentes",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                items(
                    items = tables,
                    key = { table -> table.id }
                ) { table ->
                    HomeTableCard(
                        table = table,
                        onClick = {
                            onTableClick(table.id)
                        }
                    )
                }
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
        Text(
            text = "Guild Grid",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Tabelas, listas e notas estruturadas. Offline, simples e rápido.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = onCreateTableClick
        ) {
            Text(text = "+ Nova tabela")
        }
    }
}

@Composable
private fun HomeEmptyState(
    onCreateTableClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Nada por aqui ainda",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Crie sua primeira tabela, checklist ou lista estruturada.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = onCreateTableClick) {
                Text(text = "Criar primeira tabela")
            }
        }
    }
}

@Composable
private fun HomeTableCard(
    table: HomeTableItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = table.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = table.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = table.templateLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = table.updatedLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}