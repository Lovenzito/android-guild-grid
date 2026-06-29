package com.guild.grid.presentation.table

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun CompactTableViewContent(
    columns: List<TableColumnUiModel>,
    rows: List<TableRowUiModel>,
    onBooleanCellToggle: (rowId: String, columnId: String, checked: Boolean) -> Unit = { _, _, _ -> },
) {
    if (columns.isEmpty()) {
        Text(
            text = "Esta tabela ainda nao tem colunas.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        return
    }

    val horizontalScrollState = rememberScrollState()
    val baseColumnWidths = columns.map { column ->
        compactColumnWidth(column)
    }

    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth()
    ) {
        val baseTableWidth = baseColumnWidths.fold(0.dp) { total, width ->
            total + width
        }
        val extraWidth = if (baseTableWidth < maxWidth && baseColumnWidths.isNotEmpty()) {
            maxWidth - baseTableWidth
        } else {
            0.dp
        }
        val columnWidths = baseColumnWidths.mapIndexed { index, width ->
            if (index == baseColumnWidths.lastIndex) {
                width + extraWidth
            } else {
                width
            }
        }
        val tableWidth = columnWidths.fold(0.dp) { total, width ->
            total + width
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(horizontalScrollState)
        ) {
            Surface(
                modifier = Modifier.width(tableWidth),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        CompactTableHeaderRow(
                            columns = columns,
                            columnWidths = columnWidths
                        )

                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                        )
                    }

                    items(
                        items = rows,
                        key = { row -> row.id }
                    ) { row ->
                        CompactTableDataRow(
                            columns = columns,
                            columnWidths = columnWidths,
                            row = row,
                            onBooleanCellToggle = onBooleanCellToggle
                        )

                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactTableHeaderRow(
    columns: List<TableColumnUiModel>,
    columnWidths: List<Dp>
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        columns.forEachIndexed { index, column ->
            Text(
                modifier = Modifier
                    .width(columnWidths[index])
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                text = column.name,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CompactTableDataRow(
    columns: List<TableColumnUiModel>,
    columnWidths: List<Dp>,
    row: TableRowUiModel,
    onBooleanCellToggle: (rowId: String, columnId: String, checked: Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        columns.forEachIndexed { index, column ->
            val columnWidth = columnWidths[index]

            if (column.type == "boolean") {
                Box(
                    modifier = Modifier
                        .width(columnWidth)
                        .heightIn(min = 52.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Checkbox(
                        checked = row.values[column.id]
                            .orEmpty()
                            .equals("true", ignoreCase = true),
                        onCheckedChange = { checked ->
                            onBooleanCellToggle(row.id, column.id, checked)
                        }
                    )
                }
            } else {
                Text(
                    modifier = Modifier
                        .width(columnWidth)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    text = row.values[column.id]
                        .orEmpty()
                        .ifBlank { "-" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun compactColumnWidth(column: TableColumnUiModel): Dp {
    val normalizedName = column.name.trim().lowercase()

    return when {
        column.type == "boolean" -> 72.dp
        normalizedName in setOf("qtd", "qty", "tipo") -> 84.dp
        normalizedName in setOf("data", "valor", "status") -> 112.dp
        normalizedName.contains("descr") -> 184.dp
        else -> 152.dp
    }
}
