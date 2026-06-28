package com.guild.grid.presentation.table

fun formatTableAsPlainText(
    tableName: String,
    columns: List<MockTableColumn>,
    rows: List<MockTableRow>,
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
        formatChecklistTable(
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
    columns: List<MockTableColumn>,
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

private fun formatChecklistTable(
    tableName: String,
    columns: List<MockTableColumn>,
    rows: List<MockTableRow>,
): String {
    val booleanColumn = columns.first { column ->
        column.type == "boolean"
    }

    val textColumn = columns.first { column ->
        column.type != "boolean"
    }

    return buildString {
        appendLine(tableName)
        appendLine()

        rows.forEach { row ->
            val checked = row.values[booleanColumn.id]
                .orEmpty()
                .equals("true", ignoreCase = true)

            val marker = if (checked) {
                "☑"
            } else {
                "☐"
            }

            val text = row.values[textColumn.id]
                .orEmpty()
                .ifBlank { "Item sem nome" }

            appendLine("$marker $text")
        }
    }.trim()
}

private fun formatCompactTable(
    tableName: String,
    columns: List<MockTableColumn>,
    rows: List<MockTableRow>,
): String {
    val headers = columns.map { column ->
        column.name
            .toSingleLine()
            .ifBlank { "Coluna" }
    }

    val tableRows = rows.map { row ->
        columns.map { column ->
            formatCellValue(
                column = column,
                value = row.values[column.id].orEmpty()
            )
        }
    }

    val columnWidths = headers.mapIndexed { index, header ->
        val rowMaxWidth = tableRows.maxOfOrNull { row ->
            row[index].length
        } ?: 0

        maxOf(header.length, rowMaxWidth)
    }

    return buildString {
        appendLine(tableName)
        appendLine()

        appendLine(buildTableBorder("┌", "┬", "┐", columnWidths))
        appendLine(buildTableRow(headers, columnWidths))
        appendLine(buildTableBorder("├", "┼", "┤", columnWidths))

        tableRows.forEach { row ->
            appendLine(buildTableRow(row, columnWidths))
        }

        appendLine(buildTableBorder("└", "┴", "┘", columnWidths))
    }.trim()
}

private fun buildTableBorder(
    start: String,
    separator: String,
    end: String,
    columnWidths: List<Int>,
): String {
    return columnWidths.joinToString(
        separator = separator,
        prefix = start,
        postfix = end
    ) { columnWidth ->
        "─".repeat(columnWidth + 2)
    }
}

private fun buildTableRow(
    values: List<String>,
    columnWidths: List<Int>,
): String {
    return values.zip(columnWidths).joinToString(
        separator = "│",
        prefix = "│",
        postfix = "│"
    ) { (value, columnWidth) ->
        " ${value.padEnd(columnWidth)} "
    }
}

private fun formatCellValue(
    column: MockTableColumn,
    value: String,
): String {
    if (column.type == "boolean") {
        return if (value.equals("true", ignoreCase = true)) {
            "☑"
        } else {
            "☐"
        }
    }

    return value.toSingleLine().ifBlank {
        "—"
    }
}

private fun String.toSingleLine(): String {
    return trim()
        .replace(Regex("\\s+"), " ")
}
