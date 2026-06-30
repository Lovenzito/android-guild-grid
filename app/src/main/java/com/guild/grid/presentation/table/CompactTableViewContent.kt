package com.guild.grid.presentation.table

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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

private val CompactDefaultColumnWidth = 152.dp
private val CompactBooleanColumnWidth = 155.dp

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
        val availableWidth = maxWidth
        val dividerWidth = (columns.size - 1).coerceAtLeast(0).dp
        val baseColumnsWidth = baseColumnWidths.fold(0.dp) { total, width ->
            total + width
        }
        val baseTableWidth = baseColumnsWidth + dividerWidth
        val extraWidth = if (baseTableWidth < availableWidth && baseColumnWidths.isNotEmpty()) {
            availableWidth - baseTableWidth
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
        } + dividerWidth

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(horizontalScrollState)
            ) {
                Surface(
                    modifier = Modifier.width(tableWidth),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainer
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
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                        }

                        if (rows.isEmpty()) {
                            item {
                                CompactTableEmptyRow()
                            }
                        } else {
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
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.72f)
                                )
                            }
                        }
                    }
                }
            }

            if (tableWidth > availableWidth) {
                CompactTableOverflowHint()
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
            CompactTableHeaderCell(
                text = column.name,
                width = columnWidths[index]
            )

            if (index < columns.lastIndex) {
                CompactTableVerticalDivider(height = 44.dp)
            }
        }
    }
}

@Composable
private fun CompactTableHeaderCell(
    text: String,
    width: Dp
) {
    Box(
        modifier = Modifier
            .width(width)
            .heightIn(min = 44.dp)
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.52f)),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CompactTableDataCell(
    text: String,
    width: Dp
) {
    Text(
        modifier = Modifier
            .width(width)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        text = text.ifBlank { "-" },
        style = MaterialTheme.typography.bodyMedium,
        color = if (text.isBlank()) {
            MaterialTheme.colorScheme.onSurfaceVariant
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun CompactTableVerticalDivider(
    height: Dp
) {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(height)
            .background(MaterialTheme.colorScheme.outlineVariant)
    )
}

@Composable
private fun CompactTableEmptyRow() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 96.dp)
            .padding(16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = "Nenhuma linha ainda.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun CompactTableOverflowHint() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        Text(
            text = "Deslize para ver mais colunas >",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.64f)
        )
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
                CompactTableDataCell(
                    width = columnWidth,
                    text = row.values[column.id].orEmpty()
                )
            }

            if (index < columns.lastIndex) {
                CompactTableVerticalDivider(height = 52.dp)
            }
        }
    }
}

private fun compactColumnWidth(column: TableColumnUiModel): Dp {
    val normalizedName = column.name.trim().lowercase()

    return when {
        column.type == "boolean" -> CompactBooleanColumnWidth
        normalizedName in setOf("qtd", "qty", "tipo") -> 84.dp
        normalizedName in setOf("data", "valor", "status") -> 112.dp
        normalizedName.contains("descr") -> 184.dp
        else -> CompactDefaultColumnWidth
    }
}
