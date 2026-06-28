package com.guild.grid.presentation.table

/**
 * Formata uma tabela no formato CSV (valores separados por vírgula).
 * Respeita a ordem das colunas e linhas, e escapa caracteres especiais.
 */
object TableCsvFormatter {

    /**
     * Gera o conteúdo CSV para a tabela.
     * @param tableName Nome da tabela (não incluso no CSV, mas pode ser usado para título)
     * @param columns Lista de colunas na ordem correta
     * @param rows Lista de linhas na ordem correta
     * @param delimiter Separador de colunas (padrão: vírgula)
     * @return String no formato CSV
     */
    fun formatTableAsCsv(
        tableName: String,
        columns: List<TableColumnUiModel>,
        rows: List<TableRowUiModel>,
        delimiter: String = ",",
    ): String {
        if (columns.isEmpty()) {
            return ""
        }

        val header = columns.joinToString(separator = delimiter) { column ->
            escapeCsvValue(column.name.ifBlank { "Coluna" })
        }

        val rowsContent = rows.joinToString(separator = "\n") { row ->
            columns.joinToString(separator = delimiter) { column ->
                val value = row.values[column.id].orEmpty()
                escapeCsvValue(value)
            }
        }

        return buildString {
            appendLine(header)
            if (rowsContent.isNotEmpty()) {
                append(rowsContent)
            }
        }
    }

    /**
     * Escapa um valor para CSV:
     * - Se contiver vírgula, aspas ou quebra de linha, envolve em aspas duplas.
     * - Escapa aspas duplas internas com "".
     */
    private fun escapeCsvValue(value: String): String {
        val needsQuoting = value.contains(Regex("[$,\"\n\r]"))
        return if (needsQuoting) {
            val escaped = value.replace("\"", "\"\"")
            "\"$escaped\""
        } else {
            value
        }
    }
}