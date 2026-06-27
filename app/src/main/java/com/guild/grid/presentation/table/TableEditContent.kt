package com.guild.grid.presentation.table

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Checkbox
import androidx.compose.ui.Alignment

@Composable
fun TableEditContent(
    columns: List<MockTableColumn>,
    rows: List<MockTableRow>,
    onColumnNameChange: (columnId: String, name: String) -> Unit,
    onCellValueChange: (rowId: String, columnId: String, value: String) -> Unit,
    onAddRowClick: () -> Unit,
    onAddColumnClick: () -> Unit,
    onAddBooleanColumnClick: () -> Unit,
    onDeleteRowClick: (rowId: String) -> Unit,
    onDeleteColumnClick: (columnId: String) -> Unit,
    header: (@Composable () -> Unit)? = null
) {
    val horizontalScrollState = rememberScrollState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        if (header != null) {
            item {
                header()
            }
        }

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
                            Row(
                                modifier = Modifier.width(112.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = value.equals("true", ignoreCase = true),
                                    onCheckedChange = { checked ->
                                        onCellValueChange(row.id, column.id, checked.toString())
                                    }
                                )

                                Text(
                                    text = column.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onBackground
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