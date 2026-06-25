package com.guild.grid.presentation.table

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

enum class TableScreenMode {
    VIEW,
    EDIT
}

private enum class MockTableKind {
    QUICK_NOTE,
    CHECKLIST,
    COMPACT_TABLE
}

data class MockTableColumn(
    val id: String,
    val name: String,
    val type: String = "text"
)

data class MockTableRow(
    val id: String,
    val values: Map<String, String>
)

@Composable
fun TableScreen(
    tableId: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var mode by rememberSaveable(tableId) {
        mutableStateOf(TableScreenMode.VIEW)
    }

    var columns by remember(tableId) {
        mutableStateOf(createMockColumns(tableId))
    }

    var rows by remember(tableId) {
        mutableStateOf(createMockRows(tableId))
    }

    val tableName = remember(tableId) {
        createMockTableName(tableId)
    }

    val tableKind = remember(tableId) {
        createMockTableKind(tableId)
    }

    BackHandler(enabled = mode == TableScreenMode.EDIT) {
        mode = TableScreenMode.VIEW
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
    }

    fun addRow() {
        val rowNumber = rows.size + 1
        val newRow = MockTableRow(
            id = "row-$rowNumber",
            values = columns.associate { column ->
                column.id to ""
            }
        )

        rows = rows + newRow
    }

    fun addColumn() {
        val columnNumber = columns.size + 1
        val newColumn = MockTableColumn(
            id = "col-$columnNumber",
            name = "Coluna $columnNumber"
        )

        columns = columns + newColumn

        rows = rows.map { row ->
            row.copy(
                values = row.values + (newColumn.id to "")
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
            TableHeader(
                tableName = tableName,
                mode = mode,
                onBackClick = onBackClick,
                onEditClick = {
                    mode = TableScreenMode.EDIT
                },
                onDoneClick = {
                    mode = TableScreenMode.VIEW
                }
            )

            Spacer(modifier = Modifier.height(20.dp))

            when (mode) {
                TableScreenMode.VIEW -> {
                    TableViewContent(
                        tableKind = tableKind,
                        columns = columns,
                        rows = rows,
                        onBooleanCellToggle = { rowId, columnId, checked ->
                            updateCell(rowId, columnId, checked.toString())
                        }
                    )
                }

                TableScreenMode.EDIT -> {
                    TableEditContent(
                        columns = columns,
                        rows = rows,
                        onColumnNameChange = ::renameColumn,
                        onCellValueChange = ::updateCell,
                        onAddRowClick = ::addRow,
                        onAddColumnClick = ::addColumn
                    )
                }
            }
        }
    }
}

@Composable
private fun TableHeader(
    tableName: String,
    mode: TableScreenMode,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    onDoneClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedButton(
            onClick = onBackClick
        ) {
            Text(text = "Voltar")
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = tableName,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = if (mode == TableScreenMode.VIEW) {
                        "Modo visualização"
                    } else {
                        "Modo edição"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Button(
                onClick = if (mode == TableScreenMode.VIEW) onEditClick else onDoneClick
            ) {
                Text(
                    text = if (mode == TableScreenMode.VIEW) {
                        "Editar"
                    } else {
                        "Feito"
                    }
                )
            }
        }
    }
}

@Composable
private fun TableViewContent(
    tableKind: MockTableKind,
    columns: List<MockTableColumn>,
    rows: List<MockTableRow>,
    onBooleanCellToggle: (rowId: String, columnId: String, checked: Boolean) -> Unit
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
        MockTableKind.CHECKLIST -> {
            ChecklistViewContent(
                columns = columns,
                rows = rows,
                onBooleanCellToggle = onBooleanCellToggle
            )
        }

        MockTableKind.QUICK_NOTE -> {
            QuickNoteViewContent(
                columns = columns,
                rows = rows
            )
        }

        MockTableKind.COMPACT_TABLE -> {
            CompactTableViewContent(
                columns = columns,
                rows = rows
            )
        }
    }
}

@Composable
private fun ChecklistViewContent(
    columns: List<MockTableColumn>,
    rows: List<MockTableRow>,
    onBooleanCellToggle: (rowId: String, columnId: String, checked: Boolean) -> Unit
) {
    val booleanColumn = columns.firstOrNull { column ->
        column.type == "boolean"
    }

    val textColumn = columns.firstOrNull { column ->
        column.type != "boolean"
    }

    if (booleanColumn == null || textColumn == null) {
        CompactTableViewContent(
            columns = columns,
            rows = rows
        )
        return
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp)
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

@Composable
private fun QuickNoteViewContent(
    columns: List<MockTableColumn>,
    rows: List<MockTableRow>
) {
    val contentColumn = columns.firstOrNull()

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(
            items = rows,
            key = { row -> row.id }
        ) { row ->
            val text = contentColumn
                ?.let { column -> row.values[column.id] }
                .orEmpty()

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    modifier = Modifier.padding(16.dp),
                    text = text.ifBlank { "Nota vazia" },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun CompactTableViewContent(
    columns: List<MockTableColumn>,
    rows: List<MockTableRow>
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .horizontalScroll(rememberScrollState())
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            columns.forEach { column ->
                Text(
                    modifier = Modifier.width(150.dp),
                    text = column.name,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = rows,
                key = { row -> row.id }
            ) { row ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    columns.forEach { column ->
                        Card(
                            modifier = Modifier.width(150.dp)
                        ) {
                            Text(
                                modifier = Modifier.padding(16.dp),
                                text = row.values[column.id]
                                    .orEmpty()
                                    .ifBlank { "—" },
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TableEditContent(
    columns: List<MockTableColumn>,
    rows: List<MockTableRow>,
    onColumnNameChange: (columnId: String, name: String) -> Unit,
    onCellValueChange: (rowId: String, columnId: String, value: String) -> Unit,
    onAddRowClick: () -> Unit,
    onAddColumnClick: () -> Unit
) {
    val horizontalScrollState = rememberScrollState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(onClick = onAddRowClick) {
                    Text(text = "+ Linha")
                }

                OutlinedButton(onClick = onAddColumnClick) {
                    Text(text = "+ Coluna")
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
                columns.forEach { column ->
                    OutlinedTextField(
                        modifier = Modifier.width(160.dp),
                        value = column.name,
                        onValueChange = { newName ->
                            onColumnNameChange(column.id, newName)
                        },
                        label = {
                            Text(text = "Coluna")
                        },
                        singleLine = true
                    )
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

        items(
            items = rows,
            key = { row -> row.id }
        ) { row ->
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Linha ${row.id.removePrefix("row-")}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(
                    modifier = Modifier.horizontalScroll(horizontalScrollState),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    columns.forEach { column ->
                        val value = row.values[column.id].orEmpty()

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

private fun createMockTableName(tableId: String): String {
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

private fun createMockTableKind(tableId: String): MockTableKind {
    return when {
        "checklist" in tableId -> MockTableKind.CHECKLIST
        "quick_note" in tableId -> MockTableKind.QUICK_NOTE
        else -> MockTableKind.COMPACT_TABLE
    }
}

private fun createMockColumns(tableId: String): List<MockTableColumn> {
    return when {
        "checklist" in tableId -> listOf(
            MockTableColumn(id = "done", name = "Feito", type = "boolean"),
            MockTableColumn(id = "item", name = "Item")
        )

        "shopping" in tableId -> listOf(
            MockTableColumn(id = "item", name = "Item"),
            MockTableColumn(id = "qty", name = "Qtd"),
            MockTableColumn(id = "category", name = "Categoria")
        )

        "inventory" in tableId -> listOf(
            MockTableColumn(id = "item", name = "Item"),
            MockTableColumn(id = "qty", name = "Qtd"),
            MockTableColumn(id = "location", name = "Local")
        )

        "finance" in tableId -> listOf(
            MockTableColumn(id = "date", name = "Data"),
            MockTableColumn(id = "description", name = "Descrição"),
            MockTableColumn(id = "type", name = "Tipo"),
            MockTableColumn(id = "value", name = "Valor")
        )

        "stock" in tableId -> listOf(
            MockTableColumn(id = "product", name = "Produto"),
            MockTableColumn(id = "qty", name = "Qtd"),
            MockTableColumn(id = "location", name = "Local"),
            MockTableColumn(id = "status", name = "Status")
        )

        else -> listOf(
            MockTableColumn(id = "content", name = "Conteúdo")
        )
    }
}

private fun createMockRows(tableId: String): List<MockTableRow> {
    return when {
        "checklist" in tableId -> listOf(
            MockTableRow(
                id = "row-1",
                values = mapOf(
                    "done" to "false",
                    "item" to "Separar documentos"
                )
            ),
            MockTableRow(
                id = "row-2",
                values = mapOf(
                    "done" to "true",
                    "item" to "Carregar celular"
                )
            ),
            MockTableRow(
                id = "row-3",
                values = mapOf(
                    "done" to "false",
                    "item" to "Conferir mala"
                )
            )
        )

        "shopping" in tableId -> listOf(
            MockTableRow(
                id = "row-1",
                values = mapOf(
                    "item" to "Arroz",
                    "qty" to "2",
                    "category" to "Mercado"
                )
            ),
            MockTableRow(
                id = "row-2",
                values = mapOf(
                    "item" to "Café",
                    "qty" to "1",
                    "category" to "Cozinha"
                )
            )
        )

        "inventory" in tableId -> listOf(
            MockTableRow(
                id = "row-1",
                values = mapOf(
                    "item" to "Extensão elétrica",
                    "qty" to "3",
                    "location" to "Oficina"
                )
            ),
            MockTableRow(
                id = "row-2",
                values = mapOf(
                    "item" to "Caixa de ferramentas",
                    "qty" to "1",
                    "location" to "Garagem"
                )
            )
        )

        else -> listOf(
            MockTableRow(
                id = "row-1",
                values = mapOf(
                    "content" to "Primeira anotação"
                )
            )
        )
    }
}