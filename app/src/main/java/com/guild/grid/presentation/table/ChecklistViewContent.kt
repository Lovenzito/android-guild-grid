package com.guild.grid.presentation.table

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ChecklistViewContent(
    columns: List<TableColumnUiModel>,
    rows: List<TableRowUiModel>,
    onBooleanCellToggle: (rowId: String, columnId: String, checked: Boolean) -> Unit,
) {
    val booleanColumn = columns.firstOrNull { column ->
        column.type == "boolean"
    }

    val textColumn = columns.firstOrNull { column ->
        column.type != "boolean"
    }

    if ((booleanColumn == null) || (textColumn == null)) {
        CompactTableViewContent(
            columns = columns,
            rows = rows,
        )
        return
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(
            items = rows,
            key = { row -> row.id }
        ) { row ->
            val checked = row.values[booleanColumn.id]
                .equals("true", ignoreCase = true)

            val itemText = row.values[textColumn.id].orEmpty()

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { newValue ->
                            onBooleanCellToggle(row.id, booleanColumn.id, newValue)
                        }
                    )

                    Text(
                        text = itemText.ifBlank { "Item sem nome" },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}