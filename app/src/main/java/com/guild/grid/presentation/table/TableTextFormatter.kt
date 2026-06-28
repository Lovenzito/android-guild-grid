package com.guild.grid.presentation.table

fun formatTableAsPlainText(
    tableName: String,
    columns: List<TableColumnUiModel>,
    rows: List<TableRowUiModel>,
): String {
    val title = tableName.ifBlank {
        "Tabela"
    }

    if (columns.isEmpty()) {
        return title
    }

    if (rows.isEmpty()) {
        return buildString {
            appendLine(title)
            appendLine()
            appendLine("Sem linhas.")
        }.trim()
    }

    return if (canFormatAsChecklist(columns)) {
        formatChecklistMessage(
            tableName = title,
            columns = columns,
            rows = rows
        )
    } else {
        formatCompactTable(
            tableName = title,
            columns = columns,
            rows = rows
        )
    }
}

private fun canFormatAsChecklist(
    columns: List<TableColumnUiModel>,
): Boolean {
    val booleanColumns = columns.count { column ->
        column.type == "boolean"
    }

    val textColumns = columns.count { column ->
        column.type != "boolean"
    }

    return columns.size == 2 &&
            booleanColumns == 1 &&
            textColumns == 1
}

private fun formatChecklistMessage(
    tableName: String,
    columns: List<TableColumnUiModel>,
    rows: List<TableRowUiModel>,
): String {
    val booleanColumn = columns.first { column ->
        column.type == "boolean"
    }

    val textColumn = columns.first { column ->
        column.type != "boolean"
    }

    return buildString {
        appendLine("*$tableName*")
        appendLine()

        rows.forEach { row ->
            val checked = row.values[booleanColumn.id]
                .orEmpty()
                .equals("true", ignoreCase = true)

            val marker = if (checked) {
                "- [x]"
            } else {
                "- [ ]"
            }

            val text = row.values[textColumn.id]
                .orEmpty()
                .toSingleLine()
                .ifBlank { "Item sem nome" }

            appendLine("$marker $text")
        }
    }.trim()
}

private fun formatCompactTable(
    tableName: String,
    columns: List<TableColumnUiModel>,
    rows: List<TableRowUiModel>,
): String {
    return buildString {
        appendLine("*$tableName*")
        appendLine()

        rows.forEachIndexed { index, row ->
            appendLine("${index + 1}.")

            columns.forEach { column ->
                val columnName = column.name
                    .toSingleLine()
                    .ifBlank { "Coluna" }

                val value = formatCellValue(
                    column = column,
                    value = row.values[column.id].orEmpty()
                )

                appendLine("$columnName: $value")
            }

            if (index != rows.lastIndex) {
                appendLine()
            }
        }
    }.trim()
}

private fun formatCellValue(
    column: TableColumnUiModel,
    value: String,
): String {
    if (column.type == "boolean") {
        return if (value.equals("true", ignoreCase = true)) {
            "sim"
        } else {
            "não"
        }
    }

    return value.toSingleLine().ifBlank {
        "-"
    }
}

private fun String.toSingleLine(): String {
    return trim()
        .replace(Regex("\\s+"), " ")
}
