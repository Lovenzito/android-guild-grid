package com.guild.grid.presentation.table

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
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

    val visibleRows = rows.filter { row ->
        row.values[textColumn.id].orEmpty().isNotBlank()
    }

    if (visibleRows.isEmpty()) {
        Text(
            text = "Nenhum item ainda.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f)
        )
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        items(
            items = visibleRows,
            key = { row -> row.id }
        ) { row ->
            val checked = row.values[booleanColumn.id]
                .equals("true", ignoreCase = true)

            val itemText = row.values[textColumn.id].orEmpty().trim()

            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { newValue ->
                            onBooleanCellToggle(row.id, booleanColumn.id, newValue)
                        }
                    )

                    Text(
                        modifier = Modifier.weight(1f),
                        text = itemText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (checked) {
                            MaterialTheme.colorScheme.onBackground.copy(alpha = 0.56f)
                        } else {
                            MaterialTheme.colorScheme.onBackground
                        },
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        textDecoration = if (checked) {
                            TextDecoration.LineThrough
                        } else {
                            TextDecoration.None
                        }
                    )
                }

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.10f)
                )
            }
        }
    }
}
