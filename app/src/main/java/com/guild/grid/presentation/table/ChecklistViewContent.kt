package com.guild.grid.presentation.table

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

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
        ChecklistEmptyState()
        return
    }

    val completedCount = visibleRows.count { row ->
        row.values[booleanColumn.id].equals("true", ignoreCase = true)
    }
    val completionProgress = completedCount.toFloat() / visibleRows.size.toFloat()

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            ChecklistProgressSummary(
                completedCount = completedCount,
                totalCount = visibleRows.size,
                progress = completionProgress
            )
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    visibleRows.forEachIndexed { index, row ->
                        val checked = row.values[booleanColumn.id]
                            .equals("true", ignoreCase = true)

                        ChecklistItemRow(
                            checked = checked,
                            itemText = row.values[textColumn.id].orEmpty().trim(),
                            onCheckedChange = { newValue ->
                                onBooleanCellToggle(row.id, booleanColumn.id, newValue)
                            }
                        )

                        if (index < visibleRows.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 52.dp),
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChecklistProgressSummary(
    completedCount: Int,
    totalCount: Int,
    progress: Float
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                modifier = Modifier.weight(1f),
                text = "$completedCount de $totalCount concluídos",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f)
            )

            Text(
                text = "${(progress * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f)
            )
        }

        LinearProgressIndicator(
            modifier = Modifier.fillMaxWidth(),
            progress = { progress },
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.12f)
        )
    }
}

@Composable
private fun ChecklistItemRow(
    checked: Boolean,
    itemText: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .padding(end = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange
        )

        Text(
            modifier = Modifier.weight(1f),
            text = itemText,
            style = MaterialTheme.typography.bodyMedium,
            color = if (checked) {
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.56f)
            } else {
                MaterialTheme.colorScheme.onSurface
            },
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textDecoration = if (checked) {
                TextDecoration.LineThrough
            } else {
                TextDecoration.None
            }
        )
    }
}

@Composable
private fun ChecklistEmptyState() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 112.dp),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Checklist vazio",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "Toque em Editar para adicionar itens.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
