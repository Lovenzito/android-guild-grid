package com.guild.grid.presentation.table

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun TableEditContent(
    columns: List<TableColumnUiModel>,
    rows: List<TableRowUiModel>,
    isQuickNote: Boolean = false,
    onColumnNameChange: (columnId: String, name: String) -> Unit,
    onCellValueChange: (rowId: String, columnId: String, value: String) -> Unit,
    onAddRowClick: () -> Unit,
    onAddColumnClick: () -> Unit,
    onAddBooleanColumnClick: () -> Unit,
    onDeleteRowClick: (rowId: String) -> Unit,
    onDeleteColumnClick: (columnId: String) -> Unit,
    header: (@Composable () -> Unit)? = null,
) {
    val horizontalScrollState = rememberScrollState()
    val quickNoteColumn = columns.firstOrNull { column ->
        column.type != "boolean"
    } ?: columns.firstOrNull()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (header != null) {
            item {
                header()
            }
        }

        if (isQuickNote) {
            when {
                quickNoteColumn == null -> {
                    item {
                        Text(
                            text = "Esta nota ainda nao tem uma coluna de conteudo.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                rows.isEmpty() -> {
                    item {
                        Button(onClick = onAddRowClick) {
                            Text(text = "+ Nota")
                        }
                    }
                }

                else -> {
                    itemsIndexed(
                        items = rows,
                        key = { _, row -> row.id }
                    ) { index, row ->
                        OutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = row.values[quickNoteColumn.id].orEmpty(),
                            onValueChange = { newValue ->
                                onCellValueChange(row.id, quickNoteColumn.id, newValue)
                            },
                            label = {
                                Text(
                                    text = if (rows.size == 1) {
                                        quickNoteColumn.name
                                    } else {
                                        "${quickNoteColumn.name} ${index + 1}"
                                    }
                                )
                            },
                            minLines = 6,
                            maxLines = Int.MAX_VALUE
                        )
                    }
                }
            }
        } else {
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(onClick = onAddRowClick) {
                        Text(text = "+ Linha")
                    }

                    OutlinedButton(onClick = onAddColumnClick) {
                        Text(text = "+ Coluna")
                    }

                    OutlinedButton(onClick = onAddBooleanColumnClick) {
                        Text(text = "+ Checkbox")
                    }
                }
            }

            item {
                Text(
                    text = "Colunas",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            item {
                Row(
                    modifier = Modifier.horizontalScroll(horizontalScrollState),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val canDeleteColumns = columns.size > 1

                    columns.forEach { column ->
                        val columnWidth = if (column.type == "boolean") {
                            128.dp
                        } else {
                            160.dp
                        }

                        Column(
                            modifier = Modifier.width(columnWidth),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                modifier = Modifier.fillMaxWidth(),
                                value = column.name,
                                onValueChange = { newName ->
                                    onColumnNameChange(column.id, newName)
                                },
                                label = {
                                    Text(text = "Coluna")
                                },
                                singleLine = true
                            )

                            OutlinedButton(
                                modifier = Modifier.fillMaxWidth(),
                                enabled = canDeleteColumns,
                                onClick = {
                                    onDeleteColumnClick(column.id)
                                }
                            ) {
                                Text(text = "Excluir")
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Linhas",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            itemsIndexed(
                items = rows,
                key = { _, row -> row.id }
            ) { index, row ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Linha ${index + 1}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        OutlinedButton(
                            onClick = {
                                onDeleteRowClick(row.id)
                            }
                        ) {
                            Text(text = "Excluir linha")
                        }
                    }

                    Row(
                        modifier = Modifier.horizontalScroll(horizontalScrollState),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        columns.forEach { column ->
                            val value = row.values[column.id].orEmpty()

                            if (column.type == "boolean") {
                                Box(
                                    modifier = Modifier
                                        .width(112.dp)
                                        .height(64.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Checkbox(
                                        modifier = Modifier.size(40.dp),
                                        checked = value.equals("true", ignoreCase = true),
                                        onCheckedChange = { checked ->
                                            onCellValueChange(row.id, column.id, checked.toString())
                                        }
                                    )
                                }
                            } else {
                                OutlinedTextField(
                                    modifier = Modifier.width(160.dp),
                                    value = value,
                                    onValueChange = { newValue ->
                                        onCellValueChange(row.id, column.id, newValue)
                                    },
                                    label = {
                                        Text(text = column.name)
                                    },
                                    singleLine = true
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
