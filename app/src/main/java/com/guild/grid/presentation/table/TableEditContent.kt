package com.guild.grid.presentation.table

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun TableEditContent(
    columns: List<TableColumnUiModel>,
    rows: List<TableRowUiModel>,
    isQuickNote: Boolean = false,
    isChecklist: Boolean = false,
    onColumnNameChange: (columnId: String, name: String) -> Unit,
    onCellValueChange: (rowId: String, columnId: String, value: String) -> Unit,
    onAddRowClick: () -> Unit,
    onAddColumnClick: () -> Unit,
    onAddBooleanColumnClick: () -> Unit,
    onDeleteRowClick: (rowId: String) -> Unit,
    onDeleteColumnClick: (columnId: String) -> Unit,
    header: (@Composable () -> Unit)? = null,
) {
    val quickNoteColumn = columns.firstOrNull { column ->
        column.type != "boolean"
    } ?: columns.firstOrNull()

    val checklistBooleanColumn = columns.firstOrNull { column ->
        column.type == "boolean"
    }
    val checklistTextColumn = columns.firstOrNull { column ->
        column.type != "boolean"
    }
    val tableHorizontalScrollState = rememberScrollState()
    val shouldShowTableScrollHint = columns.size > 2

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (header != null) {
            item {
                header()
            }
        }

        item {
            TableEditActionBar(
                isQuickNote = isQuickNote,
                isChecklist = isChecklist,
                onAddRowClick = onAddRowClick,
                onAddColumnClick = onAddColumnClick,
                onAddBooleanColumnClick = onAddBooleanColumnClick
            )
        }

        when {
            isQuickNote -> {
                item {
                    QuickNoteEditPanel(
                        column = quickNoteColumn,
                        rows = rows,
                        onCellValueChange = onCellValueChange,
                        onAddRowClick = onAddRowClick
                    )
                }
            }

            isChecklist && checklistBooleanColumn != null && checklistTextColumn != null -> {
                item {
                    ChecklistEditPanel(
                        booleanColumn = checklistBooleanColumn,
                        textColumn = checklistTextColumn,
                        rows = rows,
                        onCellValueChange = onCellValueChange,
                        onDeleteRowClick = onDeleteRowClick,
                        onAddRowClick = onAddRowClick
                    )
                }
            }

            else -> {
                item {
                    TableColumnEditor(
                        columns = columns,
                        horizontalScrollState = tableHorizontalScrollState,
                        showScrollHint = shouldShowTableScrollHint,
                        onColumnNameChange = onColumnNameChange,
                        onDeleteColumnClick = onDeleteColumnClick
                    )
                }

                if (rows.isEmpty()) {
                    item {
                        EmptyRowsEditor(
                            onAddRowClick = onAddRowClick
                        )
                    }
                } else {
                    itemsIndexed(
                        items = rows,
                        key = { _, row -> row.id }
                    ) { index, row ->
                        TableRowEditor(
                            index = index,
                            columns = columns,
                            row = row,
                            horizontalScrollState = tableHorizontalScrollState,
                            onCellValueChange = onCellValueChange,
                            onDeleteRowClick = onDeleteRowClick
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TableEditActionBar(
    isQuickNote: Boolean,
    isChecklist: Boolean,
    onAddRowClick: () -> Unit,
    onAddColumnClick: () -> Unit,
    onAddBooleanColumnClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        when {
            isQuickNote -> {
                TableEditActionButton(
                    modifier = Modifier.weight(1f),
                    text = "Nota",
                    onClick = onAddRowClick
                )
            }

            isChecklist -> {
                TableEditActionButton(
                    modifier = Modifier.weight(1f),
                    text = "Item",
                    onClick = onAddRowClick
                )
            }

            else -> {
                TableEditActionButton(
                    modifier = Modifier.weight(1f),
                    text = "Linha",
                    onClick = onAddRowClick
                )
                TableEditActionButton(
                    modifier = Modifier.weight(1f),
                    text = "Coluna",
                    onClick = onAddColumnClick
                )
                TableEditActionButton(
                    modifier = Modifier.weight(1f),
                    text = "Checkbox",
                    onClick = onAddBooleanColumnClick
                )
            }
        }
    }
}

@Composable
private fun TableEditActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        modifier = modifier.heightIn(min = 48.dp),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.42f)
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f),
            contentColor = MaterialTheme.colorScheme.primary
        ),
        onClick = onClick
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = null
        )

        Text(
            modifier = Modifier.padding(start = 6.dp),
            text = text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun QuickNoteEditPanel(
    column: TableColumnUiModel?,
    rows: List<TableRowUiModel>,
    onCellValueChange: (rowId: String, columnId: String, value: String) -> Unit,
    onAddRowClick: () -> Unit
) {
    if (column == null) {
        EditMessageCard(
            title = "Nota sem coluna",
            description = "Adicione uma estrutura de texto para continuar."
        )
        return
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 320.dp),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (rows.isEmpty()) {
                EditMessageCard(
                    title = "Nota vazia",
                    description = "Crie uma nota para começar a escrever.",
                    actionText = "Adicionar nota",
                    onActionClick = onAddRowClick
                )
            } else {
                rows.forEachIndexed { index, row ->
                    OutlinedTextField(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = if (rows.size == 1) 260.dp else 180.dp),
                        value = row.values[column.id].orEmpty(),
                        onValueChange = { newValue ->
                            onCellValueChange(row.id, column.id, newValue)
                        },
                        label = {
                            Text(
                                text = if (rows.size == 1) {
                                    column.name
                                } else {
                                    "${column.name} ${index + 1}"
                                }
                            )
                        },
                        minLines = if (rows.size == 1) 10 else 6,
                        maxLines = Int.MAX_VALUE
                    )
                }
            }
        }
    }
}

@Composable
private fun ChecklistEditPanel(
    booleanColumn: TableColumnUiModel,
    textColumn: TableColumnUiModel,
    rows: List<TableRowUiModel>,
    onCellValueChange: (rowId: String, columnId: String, value: String) -> Unit,
    onDeleteRowClick: (rowId: String) -> Unit,
    onAddRowClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainer
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                if (rows.isEmpty()) {
                    EditMessageCard(
                        title = "Checklist vazio",
                        description = "Adicione um item para começar."
                    )
                } else {
                    rows.forEachIndexed { index, row ->
                        ChecklistEditRow(
                            checked = row.values[booleanColumn.id]
                                .equals("true", ignoreCase = true),
                            itemText = row.values[textColumn.id].orEmpty(),
                            onCheckedChange = { checked ->
                                onCellValueChange(row.id, booleanColumn.id, checked.toString())
                            },
                            onTextChange = { text ->
                                onCellValueChange(row.id, textColumn.id, text)
                            },
                            onDeleteClick = {
                                onDeleteRowClick(row.id)
                            }
                        )

                        if (index < rows.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 56.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.72f)
                            )
                        }
                    }
                }
            }
        }

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp),
            onClick = onAddRowClick
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null
            )
            Text(
                modifier = Modifier.padding(start = 8.dp),
                text = "Adicionar item"
            )
        }
    }
}

@Composable
private fun ChecklistEditRow(
    checked: Boolean,
    itemText: String,
    onCheckedChange: (Boolean) -> Unit,
    onTextChange: (String) -> Unit,
    onDeleteClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .padding(end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange
        )

        OutlinedTextField(
            modifier = Modifier.weight(1f),
            value = itemText,
            onValueChange = onTextChange,
            singleLine = true
        )

        IconButton(
            modifier = Modifier.size(44.dp),
            onClick = onDeleteClick
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Excluir item",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TableColumnEditor(
    columns: List<TableColumnUiModel>,
    horizontalScrollState: ScrollState,
    showScrollHint: Boolean,
    onColumnNameChange: (columnId: String, name: String) -> Unit,
    onDeleteColumnClick: (columnId: String) -> Unit
) {
    val canDeleteColumns = columns.size > 1

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Colunas",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Row(
            modifier = Modifier.horizontalScroll(horizontalScrollState),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            columns.forEach { column ->
                ColumnEditCard(
                    column = column,
                    enabledDelete = canDeleteColumns,
                    onColumnNameChange = onColumnNameChange,
                    onDeleteColumnClick = onDeleteColumnClick
                )
            }
        }

        if (showScrollHint) {
            TableEditScrollHint(
                text = "Deslize para editar mais colunas >"
            )
        }
    }
}

@Composable
private fun ColumnEditCard(
    column: TableColumnUiModel,
    enabledDelete: Boolean,
    onColumnNameChange: (columnId: String, name: String) -> Unit,
    onDeleteColumnClick: (columnId: String) -> Unit
) {
    val columnWidth = if (column.type == "boolean") {
        144.dp
    } else {
        176.dp
    }

    Surface(
        modifier = Modifier.width(columnWidth),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = column.name,
                onValueChange = { newName ->
                    onColumnNameChange(column.id, newName)
                },
                label = {
                    Text(
                        text = if (column.type == "boolean") {
                            "Checkbox"
                        } else {
                            "Coluna"
                        }
                    )
                },
                singleLine = true
            )

            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                enabled = enabledDelete,
                onClick = {
                    onDeleteColumnClick(column.id)
                }
            ) {
                Text(text = "Excluir")
            }
        }
    }
}

@Composable
private fun TableRowEditor(
    index: Int,
    columns: List<TableColumnUiModel>,
    row: TableRowUiModel,
    horizontalScrollState: ScrollState,
    onCellValueChange: (rowId: String, columnId: String, value: String) -> Unit,
    onDeleteRowClick: (rowId: String) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    modifier = Modifier.weight(1f),
                    text = "Linha ${index + 1}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )

                IconButton(
                    modifier = Modifier.size(40.dp),
                    onClick = {
                        onDeleteRowClick(row.id)
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Excluir linha",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.horizontalScroll(horizontalScrollState),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                columns.forEach { column ->
                    TableCellEditor(
                        column = column,
                        value = row.values[column.id].orEmpty(),
                        onValueChange = { newValue ->
                            onCellValueChange(row.id, column.id, newValue)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TableEditScrollHint(
    text: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.64f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TableCellEditor(
    column: TableColumnUiModel,
    value: String,
    onValueChange: (String) -> Unit
) {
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
                    onValueChange(checked.toString())
                }
            )
        }
    } else {
        OutlinedTextField(
            modifier = Modifier.width(160.dp),
            value = value,
            onValueChange = onValueChange,
            label = {
                Text(text = column.name)
            },
            singleLine = true
        )
    }
}

@Composable
private fun EmptyRowsEditor(
    onAddRowClick: () -> Unit
) {
    EditMessageCard(
        title = "Tabela sem linhas",
        description = "Adicione uma linha para começar a preencher.",
        actionText = "Adicionar linha",
        onActionClick = onAddRowClick
    )
}

@Composable
private fun EditMessageCard(
    title: String,
    description: String,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (actionText != null && onActionClick != null) {
                Button(
                    onClick = onActionClick
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null
                    )
                    Text(
                        modifier = Modifier.padding(start = 8.dp),
                        text = actionText
                    )
                }
            }
        }
    }
}
