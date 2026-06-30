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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

private val TableEditRowCellWidth = 160.dp
private val TableEditStructureCellWidth = 163.dp
private val TableEditColumnAccentPalette = listOf(
    Color(0xFF3B82F6),
    Color(0xFF14B8A6),
    Color(0xFFA855F7),
    Color(0xFFF59E0B),
    Color(0xFF22C55E),
    Color(0xFF38BDF8)
)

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
    val isChecklistEditor = isChecklist &&
            checklistBooleanColumn != null &&
            checklistTextColumn != null

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                bottom = if (isChecklistEditor) {
                    16.dp
                } else {
                    112.dp
                }
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (header != null) {
                item {
                    header()
                }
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

                isChecklistEditor -> {
                    item {
                        ChecklistEditPanel(
                            booleanColumn = checkNotNull(checklistBooleanColumn),
                            textColumn = checkNotNull(checklistTextColumn),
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

                        item {
                            AddRowFooter(
                                onAddRowClick = onAddRowClick
                            )
                        }
                    }
                }
            }
        }

        if (!isChecklistEditor) {
            TableEditBottomActionMenu(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 16.dp)
                    .navigationBarsPadding()
                    .imePadding(),
                isQuickNote = isQuickNote,
                isChecklist = isChecklist,
                onAddRowClick = onAddRowClick,
                onAddColumnClick = onAddColumnClick,
                onAddBooleanColumnClick = onAddBooleanColumnClick
            )
        }
    }
}

@Composable
private fun TableEditBottomActionMenu(
    modifier: Modifier = Modifier,
    isQuickNote: Boolean,
    isChecklist: Boolean,
    onAddRowClick: () -> Unit,
    onAddColumnClick: () -> Unit,
    onAddBooleanColumnClick: () -> Unit
) {
    if (isQuickNote) {
        ExtendedFloatingActionButton(
            modifier = modifier,
            icon = {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null
                )
            },
            text = {
                Text(text = "Nota")
            },
            onClick = onAddRowClick
        )
        return
    }

    if (isChecklist) {
        ExtendedFloatingActionButton(
            modifier = modifier,
            icon = {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null
                )
            },
            text = {
                Text(text = "Item")
            },
            onClick = onAddRowClick
        )
        return
    }

    var menuExpanded by remember {
        mutableStateOf(false)
    }

    Box(
        modifier = modifier
    ) {
        ExtendedFloatingActionButton(
            icon = {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null
                )
            },
            text = {
                Text(text = "Adicionar")
            },
            onClick = {
                menuExpanded = true
            }
        )

        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = {
                menuExpanded = false
            }
        ) {
            DropdownMenuItem(
                text = {
                    Text(text = "Linha")
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null
                    )
                },
                onClick = {
                    menuExpanded = false
                    onAddRowClick()
                }
            )
            DropdownMenuItem(
                text = {
                    Text(text = "Coluna")
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null
                    )
                },
                onClick = {
                    menuExpanded = false
                    onAddColumnClick()
                }
            )
            DropdownMenuItem(
                text = {
                    Text(text = "Checkbox")
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null
                    )
                },
                onClick = {
                    menuExpanded = false
                    onAddBooleanColumnClick()
                }
            )
        }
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
    var knownRowIds by remember {
        mutableStateOf(rows.map { row -> row.id }.toSet())
    }
    var shouldFocusAddedRow by remember {
        mutableStateOf(false)
    }
    var focusedRowId by remember {
        mutableStateOf<String?>(null)
    }

    LaunchedEffect(rows) {
        val currentRowIds = rows.map { row -> row.id }.toSet()

        if (shouldFocusAddedRow) {
            val addedRow = rows.firstOrNull { row ->
                row.id !in knownRowIds
            }

            if (addedRow != null) {
                focusedRowId = addedRow.id
                shouldFocusAddedRow = false
            }
        }

        knownRowIds = currentRowIds
    }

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
                            requestFocus = row.id == focusedRowId,
                            onCheckedChange = { checked ->
                                onCellValueChange(row.id, booleanColumn.id, checked.toString())
                            },
                            onTextChange = { text ->
                                onCellValueChange(row.id, textColumn.id, text)
                            },
                            onDeleteClick = {
                                onDeleteRowClick(row.id)
                            },
                            onFocusRequested = {
                                focusedRowId = null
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
            onClick = {
                shouldFocusAddedRow = true
                onAddRowClick()
            }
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
    requestFocus: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onTextChange: (String) -> Unit,
    onDeleteClick: () -> Unit,
    onFocusRequested: () -> Unit
) {
    val focusRequester = remember {
        FocusRequester()
    }

    LaunchedEffect(requestFocus) {
        if (requestFocus) {
            focusRequester.requestFocus()
            onFocusRequested()
        }
    }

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
            modifier = Modifier
                .weight(1f)
                .focusRequester(focusRequester),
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
            columns.forEachIndexed { index, column ->
                val accentColor = tableEditColumnAccent(index, column)

                ColumnEditCard(
                    column = column,
                    accentColor = accentColor,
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
    accentColor: Color,
    enabledDelete: Boolean,
    onColumnNameChange: (columnId: String, name: String) -> Unit,
    onDeleteColumnClick: (columnId: String) -> Unit
) {
    Surface(
        modifier = Modifier.width(TableEditStructureCellWidth),
        shape = MaterialTheme.shapes.medium,
        color = accentColor.copy(alpha = 0.10f),
        border = BorderStroke(
            width = 1.dp,
            color = accentColor.copy(alpha = 0.42f)
        )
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
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accentColor,
                    unfocusedBorderColor = accentColor.copy(alpha = 0.58f),
                    focusedLabelColor = accentColor,
                    cursorColor = accentColor
                ),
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
                border = BorderStroke(
                    width = 1.dp,
                    color = accentColor.copy(alpha = 0.42f)
                ),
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
                columns.forEachIndexed { columnIndex, column ->
                    val accentColor = tableEditColumnAccent(columnIndex, column)

                    TableCellEditor(
                        column = column,
                        value = row.values[column.id].orEmpty(),
                        accentColor = accentColor,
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
    accentColor: Color,
    onValueChange: (String) -> Unit
) {
    if (column.type == "boolean") {
        Surface(
            modifier = Modifier
                .width(TableEditStructureCellWidth)
                .height(56.dp),
            shape = MaterialTheme.shapes.small,
            color = accentColor.copy(alpha = 0.10f),
            border = BorderStroke(
                width = 1.dp,
                color = accentColor.copy(alpha = 0.58f)
            )
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Checkbox(
                    modifier = Modifier.size(40.dp),
                    checked = value.equals("true", ignoreCase = true),
                    colors = CheckboxDefaults.colors(
                        checkedColor = accentColor,
                        uncheckedColor = accentColor.copy(alpha = 0.72f)
                    ),
                    onCheckedChange = { checked ->
                        onValueChange(checked.toString())
                    }
                )
            }
        }
    } else {
        OutlinedTextField(
            modifier = Modifier.width(TableEditRowCellWidth),
            value = value,
            onValueChange = onValueChange,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = accentColor,
                unfocusedBorderColor = accentColor.copy(alpha = 0.58f),
                focusedLabelColor = accentColor,
                cursorColor = accentColor
            ),
            label = {
                Text(text = column.name)
            },
            singleLine = true
        )
    }
}

private fun tableEditColumnAccent(
    index: Int,
    column: TableColumnUiModel
): Color {
    val normalizedName = column.name.trim().lowercase()

    return when {
        column.type == "boolean" -> Color(0xFF22C55E)
        normalizedName.contains("produto") ||
                normalizedName.contains("item") ||
                normalizedName.contains("nome") -> Color(0xFF3B82F6)
        normalizedName.contains("qtd") ||
                normalizedName.contains("quant") -> Color(0xFF14B8A6)
        normalizedName.contains("categoria") ||
                normalizedName.contains("tipo") ||
                normalizedName.contains("local") -> Color(0xFFA855F7)
        normalizedName.contains("preco") ||
                normalizedName.contains("valor") ||
                normalizedName.contains("total") -> Color(0xFFF59E0B)
        normalizedName.contains("data") ||
                normalizedName.contains("status") -> Color(0xFF38BDF8)
        normalizedName.contains("pago") ||
                normalizedName.contains("feito") -> Color(0xFF22C55E)
        else -> TableEditColumnAccentPalette[index % TableEditColumnAccentPalette.size]
    }
}

@Composable
private fun AddRowFooter(
    onAddRowClick: () -> Unit
) {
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
            text = "Adicionar linha"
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
