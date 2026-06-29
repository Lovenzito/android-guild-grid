package com.guild.grid.presentation.table

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.guild.grid.presentation.components.GuildScreenHeader
import androidx.compose.runtime.LaunchedEffect
import com.guild.grid.presentation.components.GuildTextInputDialog
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val TEXT_CELL_UPDATE_DEBOUNCE_MS = 600L

enum class TableScreenMode {
    VIEW,
    EDIT
}

private enum class TableViewKind {
    QUICK_NOTE,
    CHECKLIST,
    COMPACT_TABLE
}

data class TableColumnUiModel(
    val id: String,
    val name: String,
    val type: String = "text",
)

data class TableRowUiModel(
    val id: String,
    val values: Map<String, String>,
)

private data class PendingCellUpdate(
    val rowId: String,
    val columnId: String,
    val value: String,
)

@Composable
fun TableScreen(
    tableId: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    loadedTableName: String? = null,
    loadedTemplateKey: String? = null,
    loadedColumns: List<TableColumnUiModel>? = null,
    loadedRows: List<TableRowUiModel>? = null,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onCellValueChange: (rowId: String, columnId: String, value: String) -> Unit = { _, _, _ -> },
    onColumnNameChange: (columnId: String, name: String) -> Unit = { _, _ -> },
    onAddRowRequest: (() -> Unit)? = null,
    onAddColumnRequest: (() -> Unit)? = null,
    onAddBooleanColumnRequest: (() -> Unit)? = null,
    onDeleteRowRequest: ((rowId: String) -> Unit)? = null,
    onDeleteColumnRequest: ((columnId: String) -> Unit)? = null,
    onTableNameChange: (String) -> Unit = {},
) {
    var mode by rememberSaveable(tableId) {
        mutableStateOf(TableScreenMode.VIEW)
    }

    var columns by remember(tableId, loadedColumns) {
        mutableStateOf(
            loadedColumns ?: createFallbackColumns(tableId),
        )
    }

    var rows by remember(tableId, loadedRows) {
        mutableStateOf(
            loadedRows ?: createFallbackRows(tableId),
        )
    }

    val tableName = loadedTableName
        ?.takeIf { it.isNotBlank() }
        ?: remember(tableId) {
            createFallbackTableName(tableId)
        }

    var isRenameDialogVisible by rememberSaveable(tableId) {
        mutableStateOf(value = false)
    }

    var renameDraft by rememberSaveable(tableId) {
        mutableStateOf(tableName)
    }

    var menuExpanded by rememberSaveable(tableId) {
        mutableStateOf(false)
    }
    var editorActionsExpanded by rememberSaveable(tableId) {
        mutableStateOf(false)
    }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val currentOnCellValueChange by rememberUpdatedState(onCellValueChange)
    val pendingTextCellUpdates = remember(tableId) {
        mutableMapOf<String, PendingCellUpdate>()
    }
    val pendingTextCellJobs = remember(tableId) {
        mutableMapOf<String, Job>()
    }

    LaunchedEffect(tableId, tableName, isRenameDialogVisible) {
        if (!isRenameDialogVisible) {
            renameDraft = tableName
        }
    }

    if (isRenameDialogVisible) {
        GuildTextInputDialog(
            title = "Renomear tabela",
            label = "Nome da tabela",
            value = renameDraft,
            onValueChange = { value ->
                renameDraft = value
            },
            confirmText = "Salvar",
            confirmEnabled = renameDraft.trim().isNotEmpty(),
            onConfirm = {
                val trimmedName = renameDraft.trim()

                if ((trimmedName.isNotEmpty()) && (trimmedName != tableName)) {
                    onTableNameChange(trimmedName)
                }

                isRenameDialogVisible = false
            },
            onDismiss = {
                isRenameDialogVisible = false
            }
        )
    }

    val tableKind = remember(tableId, loadedTemplateKey) {
        createTableViewKind(loadedTemplateKey ?: tableId)
    }

    val resolvedTableKind = remember(tableKind, columns) {
        resolveTableKind(
            originalKind = tableKind,
            columns = columns
        )
    }

    fun cellUpdateKey(rowId: String, columnId: String): String {
        return "$rowId:$columnId"
    }

    fun flushPendingTextCellUpdates() {
        pendingTextCellJobs.values.forEach { job ->
            job.cancel()
        }
        pendingTextCellJobs.clear()

        val pendingUpdates = pendingTextCellUpdates.values.toList()
        pendingTextCellUpdates.clear()

        pendingUpdates.forEach { update ->
            currentOnCellValueChange(update.rowId, update.columnId, update.value)
        }
    }

    fun scheduleTextCellUpdate(
        rowId: String,
        columnId: String,
        value: String
    ) {
        val key = cellUpdateKey(rowId, columnId)

        pendingTextCellUpdates[key] = PendingCellUpdate(
            rowId = rowId,
            columnId = columnId,
            value = value
        )

        pendingTextCellJobs.remove(key)?.cancel()
        pendingTextCellJobs[key] = coroutineScope.launch {
            delay(TEXT_CELL_UPDATE_DEBOUNCE_MS)

            val pendingUpdate = pendingTextCellUpdates.remove(key)
            pendingTextCellJobs.remove(key)

            if (pendingUpdate != null) {
                currentOnCellValueChange(
                    pendingUpdate.rowId,
                    pendingUpdate.columnId,
                    pendingUpdate.value
                )
            }
        }
    }

    fun persistCellUpdate(
        rowId: String,
        columnId: String,
        value: String
    ) {
        val key = cellUpdateKey(rowId, columnId)

        pendingTextCellJobs.remove(key)?.cancel()
        pendingTextCellUpdates.remove(key)
        currentOnCellValueChange(rowId, columnId, value)
    }

    fun finishEditing() {
        flushPendingTextCellUpdates()
        editorActionsExpanded = false
        mode = TableScreenMode.VIEW
    }

    DisposableEffect(tableId) {
        onDispose {
            flushPendingTextCellUpdates()
        }
    }

    BackHandler(enabled = mode == TableScreenMode.EDIT) {
        finishEditing()
    }

    fun updateCell(rowId: String, columnId: String, value: String) {
        rows = rows.map { row ->
            if (row.id == rowId) {
                row.copy(
                    values = row.values + (columnId to value)
                )
            } else {
                row
            }
        }

        val columnType = columns.firstOrNull { column ->
            column.id == columnId
        }?.type

        if (columnType == "boolean") {
            persistCellUpdate(rowId, columnId, value)
        } else {
            scheduleTextCellUpdate(rowId, columnId, value)
        }
    }

    fun addRow() {
        flushPendingTextCellUpdates()

        if (onAddRowRequest != null) {
            onAddRowRequest()
            return
        }

        val rowNumber = rows.size + 1
        val newRow = TableRowUiModel(
            id = "row-$rowNumber",
            values = columns.associateBy({ it.id }) { "" },
        )

        rows += newRow
    }

    fun addColumn() {
        flushPendingTextCellUpdates()

        if (onAddColumnRequest != null) {
            onAddColumnRequest()
            return
        }

        val columnNumber = columns.size + 1
        val newColumn = TableColumnUiModel(
            id = "col-$columnNumber",
            name = "Coluna $columnNumber"
        )

        columns += newColumn

        rows = rows.map { row ->
            row.copy(
                values = row.values + (newColumn.id to "")
            )
        }
    }

    fun addBooleanColumn() {
        flushPendingTextCellUpdates()

        if (onAddBooleanColumnRequest != null) {
            onAddBooleanColumnRequest()
            return
        }

        val columnNumber = columns.size + 1
        val newColumn = TableColumnUiModel(
            id = "col-$columnNumber",
            name = "Checkbox $columnNumber",
            type = "boolean"
        )

        columns += newColumn

        rows = rows.map { row ->
            row.copy(
                values = row.values + (newColumn.id to "false")
            )
        }
    }

    fun deleteRow(rowId: String) {
        flushPendingTextCellUpdates()

        if (onDeleteRowRequest != null) {
            onDeleteRowRequest(rowId)
            return
        }

        rows = rows.filterNot { row ->
            row.id == rowId
        }
    }

    fun deleteColumn(columnId: String) {
        flushPendingTextCellUpdates()

        if (columns.size <= 1) {
            return
        }

        if (onDeleteColumnRequest != null) {
            onDeleteColumnRequest(columnId)
            return
        }

        columns = columns.filterNot { column ->
            column.id == columnId
        }

        rows = rows.map { row ->
            row.copy(
                values = row.values - columnId
            )
        }
    }

    fun renameColumn(columnId: String, name: String) {
        columns = columns.map { column ->
            if (column.id == columnId) {
                column.copy(name = name)
            } else {
                column
            }
        }

        onColumnNameChange(columnId, name)
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            when {
                isLoading -> {
                    TableHeader(
                        tableName = tableName,
                        mode = mode,
                        onRenameClick = {
                            renameDraft = tableName
                            isRenameDialogVisible = true
                        },
                        onBackClick = onBackClick,
                        onEditClick = {
                            mode = TableScreenMode.EDIT
                        },
                        onShareMessageClick = {
                            TableShareHelper.shareTableAsMessage(
                                context = context,
                                tableName = tableName,
                                columns = columns,
                                rows = rows
                            )
                        },
                        onShareCsvClick = {
                            TableShareHelper.shareTableAsCsv(
                                context = context,
                                tableName = tableName,
                                columns = columns,
                                rows = rows
                            )
                        },
                        onSharePdfClick = {
                            TableShareHelper.shareTableAsPdf(
                                context = context,
                                tableName = tableName,
                                columns = columns,
                                rows = rows
                            )
                        },
                        onDoneClick = {
                            finishEditing()
                        },
                        menuExpanded = menuExpanded,
                        onMenuToggle = { expanded -> menuExpanded = expanded }
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "Carregando tabela...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                errorMessage != null -> {
                    TableHeader(
                        tableName = tableName,
                        mode = mode,
                        onRenameClick = {
                            renameDraft = tableName
                            isRenameDialogVisible = true
                        },
                        onBackClick = onBackClick,
                        onEditClick = {
                            mode = TableScreenMode.EDIT
                        },
                        onShareMessageClick = {
                            TableShareHelper.shareTableAsMessage(
                                context = context,
                                tableName = tableName,
                                columns = columns,
                                rows = rows
                            )
                        },
                        onShareCsvClick = {
                            TableShareHelper.shareTableAsCsv(
                                context = context,
                                tableName = tableName,
                                columns = columns,
                                rows = rows
                            )
                        },
                        onSharePdfClick = {
                            TableShareHelper.shareTableAsPdf(
                                context = context,
                                tableName = tableName,
                                columns = columns,
                                rows = rows
                            )
                        },
                        onDoneClick = {
                            finishEditing()
                        },
                        menuExpanded = menuExpanded,
                        onMenuToggle = { expanded -> menuExpanded = expanded }
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                mode == TableScreenMode.VIEW -> {
                    TableHeader(
                        tableName = tableName,
                        mode = mode,
                        onRenameClick = {
                            renameDraft = tableName
                            isRenameDialogVisible = true
                        },
                        onBackClick = onBackClick,
                        onEditClick = {
                            mode = TableScreenMode.EDIT
                        },
                        onShareMessageClick = {
                            TableShareHelper.shareTableAsMessage(
                                context = context,
                                tableName = tableName,
                                columns = columns,
                                rows = rows
                            )
                        },
                        onShareCsvClick = {
                            TableShareHelper.shareTableAsCsv(
                                context = context,
                                tableName = tableName,
                                columns = columns,
                                rows = rows
                            )
                        },
                        onSharePdfClick = {
                            TableShareHelper.shareTableAsPdf(
                                context = context,
                                tableName = tableName,
                                columns = columns,
                                rows = rows
                            )
                        },
                        onDoneClick = {
                            finishEditing()
                        },
                        menuExpanded = menuExpanded,
                        onMenuToggle = { expanded -> menuExpanded = expanded }
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    TableViewContent(
                        tableKind = resolvedTableKind,
                        columns = columns,
                        rows = rows,
                    ) { rowId, columnId, checked ->
                        updateCell(rowId, columnId, checked.toString())
                    }
                }

                mode == TableScreenMode.EDIT -> {
                    val isQuickNote = resolvedTableKind == TableViewKind.QUICK_NOTE

                    Box(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        TableEditContent(
                            columns = columns,
                            rows = rows,
                            isQuickNote = isQuickNote,
                            onColumnNameChange = ::renameColumn,
                            onCellValueChange = ::updateCell,
                            onAddRowClick = ::addRow,
                            onDeleteRowClick = ::deleteRow,
                            onDeleteColumnClick = ::deleteColumn,
                            header = {
                                TableHeader(
                                    tableName = tableName,
                                    mode = mode,
                                    onRenameClick = {
                                        renameDraft = tableName
                                        isRenameDialogVisible = true
                                    },
                                    onBackClick = onBackClick,
                                    onEditClick = {
                                        mode = TableScreenMode.EDIT
                                    },
                                    onShareMessageClick = {
                                        TableShareHelper.shareTableAsMessage(
                                            context = context,
                                            tableName = tableName,
                                            columns = columns,
                                            rows = rows
                                        )
                                    },
                                    onShareCsvClick = {
                                        TableShareHelper.shareTableAsCsv(
                                            context = context,
                                            tableName = tableName,
                                            columns = columns,
                                            rows = rows
                                        )
                                    },
                                    onSharePdfClick = {
                                        TableShareHelper.shareTableAsPdf(
                                            context = context,
                                            tableName = tableName,
                                            columns = columns,
                                            rows = rows
                                        )
                                    },
                                    onDoneClick = {
                                        finishEditing()
                                    },
                                    menuExpanded = menuExpanded,
                                    onMenuToggle = { expanded -> menuExpanded = expanded }
                                )
                            }
                        )

                        if (!isQuickNote) {
                            TableEditorActionMenu(
                                expanded = editorActionsExpanded,
                                onExpandedChange = { expanded ->
                                    editorActionsExpanded = expanded
                                },
                                onAddRowClick = {
                                    addRow()
                                    editorActionsExpanded = false
                                },
                                onAddColumnClick = {
                                    addColumn()
                                    editorActionsExpanded = false
                                },
                                onAddBooleanColumnClick = {
                                    addBooleanColumn()
                                    editorActionsExpanded = false
                                },
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(bottom = 16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TableHeader(
    tableName: String,
    mode: TableScreenMode,
    onRenameClick: () -> Unit,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    onShareMessageClick: () -> Unit,
    onShareCsvClick: () -> Unit,
    onSharePdfClick: () -> Unit,
    onDoneClick: () -> Unit,
    menuExpanded: Boolean,
    onMenuToggle: (Boolean) -> Unit,
) {
    GuildScreenHeader(
        title = tableName,
        onBackClick = onBackClick,
        action = {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = if (mode == TableScreenMode.VIEW) {
                        onEditClick
                    } else {
                        onDoneClick
                    }
                ) {
                    Text(
                        text = if (mode == TableScreenMode.VIEW) {
                            "Editar"
                        } else {
                            "Feito"
                        }
                    )
                }

                Box {
                    IconButton(
                        onClick = { onMenuToggle(!menuExpanded) }
                    ) {
                        Icon(
                            Icons.Default.MoreVert,
                            contentDescription = "Mais ações"
                        )
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { onMenuToggle(false) }
                    ) {
                        if (mode == TableScreenMode.VIEW) {
                            DropdownMenuItem(
                                text = { Text("Compartilhar mensagem") },
                                onClick = {
                                    onShareMessageClick()
                                    onMenuToggle(false)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Compartilhar como CSV") },
                                onClick = {
                                    onShareCsvClick()
                                    onMenuToggle(false)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Compartilhar como PDF") },
                                onClick = {
                                    onSharePdfClick()
                                    onMenuToggle(false)
                                }
                            )
                        } else {
                            DropdownMenuItem(
                                text = { Text("Renomear tabela") },
                                onClick = {
                                    onRenameClick()
                                    onMenuToggle(false)
                                }
                            )
                        }
                    }
                }
            }
        }
    )
}

@Composable
private fun TableEditorActionMenu(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onAddRowClick: () -> Unit,
    onAddColumnClick: () -> Unit,
    onAddBooleanColumnClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
    ) {
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                onExpandedChange(false)
            }
        ) {
            DropdownMenuItem(
                text = { Text("Adicionar linha") },
                onClick = onAddRowClick
            )
            DropdownMenuItem(
                text = { Text("Adicionar coluna de texto") },
                onClick = onAddColumnClick
            )
            DropdownMenuItem(
                text = { Text("Adicionar coluna de checkbox") },
                onClick = onAddBooleanColumnClick
            )
        }

        ExtendedFloatingActionButton(
            onClick = {
                onExpandedChange(!expanded)
            },
            icon = {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null
                )
            },
            text = {
                Text(text = "Adicionar")
            }
        )
    }
}

@Composable
private fun TableViewContent(
    tableKind: TableViewKind,
    columns: List<TableColumnUiModel>,
    rows: List<TableRowUiModel>,
    onBooleanCellToggle: (rowId: String, columnId: String, checked: Boolean) -> Unit,
) {
    if (rows.isEmpty()) {
        Text(
            text = "Esta tabela ainda não tem linhas.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        return
    }

    when (tableKind) {
        TableViewKind.CHECKLIST -> {
            ChecklistViewContent(
                columns = columns,
                rows = rows,
                onBooleanCellToggle = onBooleanCellToggle,
            )
        }

        TableViewKind.QUICK_NOTE -> {
            QuickNoteViewContent(
                columns = columns,
                rows = rows,
            )
        }

        TableViewKind.COMPACT_TABLE -> {
            CompactTableViewContent(
                columns = columns,
                rows = rows,
                onBooleanCellToggle = onBooleanCellToggle,
            )
        }
    }
}

private fun createFallbackTableName(tableId: String): String {
    return when {
        "quick_note" in tableId -> "Nota rápida"
        "checklist" in tableId -> "Checklist de viagem"
        "shopping" in tableId -> "Compras do mês"
        "inventory" in tableId -> "Inventário da casa"
        "finance" in tableId -> "Finanças simples"
        "stock" in tableId -> "Estoque simples"
        else -> "Tabela sem título"
    }
}

private fun createTableViewKind(tableId: String): TableViewKind {
    return when {
        "checklist" in tableId -> TableViewKind.CHECKLIST
        "quick_note" in tableId -> TableViewKind.QUICK_NOTE
        else -> TableViewKind.COMPACT_TABLE
    }
}

private fun createFallbackColumns(tableId: String): List<TableColumnUiModel> {
    return when {
        "checklist" in tableId -> listOf(
            TableColumnUiModel(id = "done", name = "Feito", type = "boolean"),
            TableColumnUiModel(id = "item", name = "Item"),
        )

        "shopping" in tableId -> listOf(
            TableColumnUiModel(id = "item", name = "Item"),
            TableColumnUiModel(id = "qty", name = "Qtd"),
            TableColumnUiModel(id = "category", name = "Categoria"),
        )

        "inventory" in tableId -> listOf(
            TableColumnUiModel(id = "item", name = "Item"),
            TableColumnUiModel(id = "qty", name = "Qtd"),
            TableColumnUiModel(id = "location", name = "Local"),
        )

        "finance" in tableId -> listOf(
            TableColumnUiModel(id = "date", name = "Data"),
            TableColumnUiModel(id = "description", name = "Descrição"),
            TableColumnUiModel(id = "type", name = "Tipo"),
            TableColumnUiModel(id = "value", name = "Valor"),
        )

        "stock" in tableId -> listOf(
            TableColumnUiModel(id = "product", name = "Produto"),
            TableColumnUiModel(id = "qty", name = "Qtd"),
            TableColumnUiModel(id = "location", name = "Local"),
            TableColumnUiModel(id = "status", name = "Status"),
        )

        else -> listOf(
            TableColumnUiModel(id = "content", name = "Conteúdo"),
        )
    }
}

private fun createFallbackRows(tableId: String): List<TableRowUiModel> {
    return when {
        "checklist" in tableId -> listOf(
            TableRowUiModel(
                id = "row-1",
                values = mapOf(
                    "done" to "false",
                    "item" to "Separar documentos",
                ),
            ),
            TableRowUiModel(
                id = "row-2",
                values = mapOf(
                    "done" to "true",
                    "item" to "Carregar celular",
                ),
            ),
            TableRowUiModel(
                id = "row-3",
                values = mapOf(
                    "done" to "false",
                    "item" to "Conferir mala",
                ),
            ),
        )

        "shopping" in tableId -> listOf(
            TableRowUiModel(
                id = "row-1",
                values = mapOf(
                    "item" to "Arroz",
                    "qty" to "2",
                    "category" to "Mercado",
                ),
            ),
            TableRowUiModel(
                id = "row-2",
                values = mapOf(
                    "item" to "Café",
                    "qty" to "1",
                    "category" to "Cozinha",
                ),
            ),
        )

        "inventory" in tableId -> listOf(
            TableRowUiModel(
                id = "row-1",
                values = mapOf(
                    "item" to "Extensão elétrica",
                    "qty" to "3",
                    "location" to "Oficina",
                ),
            ),
            TableRowUiModel(
                id = "row-2",
                values = mapOf(
                    "item" to "Caixa de ferramentas",
                    "qty" to "1",
                    "location" to "Garagem",
                ),
            ),
        )

        else -> listOf(
            TableRowUiModel(
                id = "row-1",
                values = mapOf(
                    "content" to "Primeira anotação",
                ),
            ),
        )
    }
}

private fun resolveTableKind(
    originalKind: TableViewKind,
    columns: List<TableColumnUiModel>,
): TableViewKind {
    if (originalKind == TableViewKind.CHECKLIST) {
        return TableViewKind.CHECKLIST
    }

    if (originalKind == TableViewKind.QUICK_NOTE) {
        return TableViewKind.QUICK_NOTE
    }

    val booleanColumns = columns.count { column ->
        column.type == "boolean"
    }

    val textColumns = columns.count { column ->
        column.type != "boolean"
    }

    val canRenderAsChecklist = (columns.size == 2) &&
            (booleanColumns == 1) &&
            (textColumns == 1)

    return if (canRenderAsChecklist) {
        TableViewKind.CHECKLIST
    } else {
        originalKind
    }
}
