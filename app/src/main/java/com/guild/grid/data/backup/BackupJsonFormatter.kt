package com.guild.grid.data.backup

object BackupJsonFormatter {

    fun encode(backup: GuildGridBackup): String {
        return buildString {
            append('{')
            appendJsonProperty("version", backup.version)
            append(',')
            appendJsonArray("tables", backup.tables) { table ->
                appendBackupTable(table)
            }
            append(',')
            appendJsonArray("columns", backup.columns) { column ->
                appendBackupColumn(column)
            }
            append(',')
            appendJsonArray("rows", backup.rows) { row ->
                appendBackupRow(row)
            }
            append(',')
            appendJsonArray("cells", backup.cells) { cell ->
                appendBackupCell(cell)
            }
            append(',')
            appendJsonArray("folders", backup.folders) { folder ->
                appendBackupFolder(folder)
            }
            append('}')
        }
    }
}

private fun StringBuilder.appendBackupTable(table: BackupTable) {
    append('{')
    appendJsonProperty("id", table.id)
    append(',')
    appendJsonProperty("name", table.name)
    append(',')
    appendJsonProperty("templateKey", table.templateKey)
    append(',')
    appendJsonProperty("createdAt", table.createdAt)
    append(',')
    appendJsonProperty("updatedAt", table.updatedAt)
    append(',')
    appendJsonProperty("deletedAt", table.deletedAt)
    append(',')
    appendJsonProperty("folderId", table.folderId)
    append(',')
    appendJsonProperty("isFavorite", table.isFavorite)
    append('}')
}

private fun StringBuilder.appendBackupColumn(column: BackupColumn) {
    append('{')
    appendJsonProperty("id", column.id)
    append(',')
    appendJsonProperty("tableId", column.tableId)
    append(',')
    appendJsonProperty("name", column.name)
    append(',')
    appendJsonProperty("type", column.type)
    append(',')
    appendJsonProperty("position", column.position)
    append(',')
    appendJsonProperty("createdAt", column.createdAt)
    append(',')
    appendJsonProperty("updatedAt", column.updatedAt)
    append(',')
    appendJsonProperty("deletedAt", column.deletedAt)
    append('}')
}

private fun StringBuilder.appendBackupRow(row: BackupRow) {
    append('{')
    appendJsonProperty("id", row.id)
    append(',')
    appendJsonProperty("tableId", row.tableId)
    append(',')
    appendJsonProperty("position", row.position)
    append(',')
    appendJsonProperty("createdAt", row.createdAt)
    append(',')
    appendJsonProperty("updatedAt", row.updatedAt)
    append(',')
    appendJsonProperty("deletedAt", row.deletedAt)
    append('}')
}

private fun StringBuilder.appendBackupCell(cell: BackupCell) {
    append('{')
    appendJsonProperty("id", cell.id)
    append(',')
    appendJsonProperty("tableId", cell.tableId)
    append(',')
    appendJsonProperty("rowId", cell.rowId)
    append(',')
    appendJsonProperty("columnId", cell.columnId)
    append(',')
    appendJsonProperty("value", cell.value)
    append(',')
    appendJsonProperty("createdAt", cell.createdAt)
    append(',')
    appendJsonProperty("updatedAt", cell.updatedAt)
    append('}')
}

private fun StringBuilder.appendBackupFolder(folder: BackupFolder) {
    append('{')
    appendJsonProperty("id", folder.id)
    append(',')
    appendJsonProperty("name", folder.name)
    append(',')
    appendJsonProperty("createdAt", folder.createdAt)
    append(',')
    appendJsonProperty("updatedAt", folder.updatedAt)
    append(',')
    appendJsonProperty("deletedAt", folder.deletedAt)
    append('}')
}

private fun <T> StringBuilder.appendJsonArray(
    name: String,
    items: List<T>,
    appendItem: StringBuilder.(T) -> Unit
) {
    appendJsonName(name)
    append('[')
    items.forEachIndexed { index, item ->
        if (index > 0) {
            append(',')
        }
        appendItem(item)
    }
    append(']')
}

private fun StringBuilder.appendJsonProperty(name: String, value: String?) {
    appendJsonName(name)
    if (value == null) {
        append("null")
    } else {
        appendJsonString(value)
    }
}

private fun StringBuilder.appendJsonProperty(name: String, value: Long?) {
    appendJsonName(name)
    append(value ?: "null")
}

private fun StringBuilder.appendJsonProperty(name: String, value: Int) {
    appendJsonName(name)
    append(value)
}

private fun StringBuilder.appendJsonProperty(name: String, value: Boolean) {
    appendJsonName(name)
    append(value)
}

private fun StringBuilder.appendJsonName(name: String) {
    appendJsonString(name)
    append(':')
}

private fun StringBuilder.appendJsonString(value: String) {
    append('"')
    value.forEach { char ->
        when (char) {
            '"' -> append("\\\"")
            '\\' -> append("\\\\")
            '\b' -> append("\\b")
            '\u000C' -> append("\\f")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            else -> {
                if (char.code < 0x20) {
                    append("\\u")
                    append(char.code.toString(16).padStart(4, '0'))
                } else {
                    append(char)
                }
            }
        }
    }
    append('"')
}
