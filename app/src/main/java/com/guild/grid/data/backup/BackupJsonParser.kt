package com.guild.grid.data.backup

open class BackupValidationException(
    message: String
) : IllegalArgumentException(message)

class UnsupportedBackupVersionException : BackupValidationException(
    message = "Backup version is not supported."
)

object BackupJsonParser {

    fun decode(content: String): GuildGridBackup {
        val root = JsonParser(content)
            .parse()
            .asObject("backup")

        val version = root.requiredInt("version", "backup")
        if (version != GUILD_GRID_BACKUP_VERSION) {
            throw UnsupportedBackupVersionException()
        }

        return GuildGridBackup(
            version = version,
            tables = root.requiredArray("tables", "backup").mapIndexed { index, item ->
                item.asObject("backup.tables[$index]").toBackupTable("backup.tables[$index]")
            },
            columns = root.requiredArray("columns", "backup").mapIndexed { index, item ->
                item.asObject("backup.columns[$index]").toBackupColumn("backup.columns[$index]")
            },
            rows = root.requiredArray("rows", "backup").mapIndexed { index, item ->
                item.asObject("backup.rows[$index]").toBackupRow("backup.rows[$index]")
            },
            cells = root.requiredArray("cells", "backup").mapIndexed { index, item ->
                item.asObject("backup.cells[$index]").toBackupCell("backup.cells[$index]")
            },
            folders = root.requiredArray("folders", "backup").mapIndexed { index, item ->
                item.asObject("backup.folders[$index]").toBackupFolder("backup.folders[$index]")
            }
        )
    }
}

private typealias JsonObject = Map<String, Any?>
private typealias JsonArray = List<Any?>

private fun JsonObject.toBackupTable(path: String): BackupTable {
    return BackupTable(
        id = requiredString("id", path),
        name = requiredString("name", path),
        templateKey = requiredString("templateKey", path),
        createdAt = requiredLong("createdAt", path),
        updatedAt = requiredLong("updatedAt", path),
        deletedAt = requiredNullableLong("deletedAt", path),
        folderId = requiredNullableString("folderId", path),
        isFavorite = requiredBoolean("isFavorite", path)
    )
}

private fun JsonObject.toBackupColumn(path: String): BackupColumn {
    return BackupColumn(
        id = requiredString("id", path),
        tableId = requiredString("tableId", path),
        name = requiredString("name", path),
        type = requiredString("type", path),
        position = requiredInt("position", path),
        createdAt = requiredLong("createdAt", path),
        updatedAt = requiredLong("updatedAt", path),
        deletedAt = requiredNullableLong("deletedAt", path)
    )
}

private fun JsonObject.toBackupRow(path: String): BackupRow {
    return BackupRow(
        id = requiredString("id", path),
        tableId = requiredString("tableId", path),
        position = requiredInt("position", path),
        createdAt = requiredLong("createdAt", path),
        updatedAt = requiredLong("updatedAt", path),
        deletedAt = requiredNullableLong("deletedAt", path)
    )
}

private fun JsonObject.toBackupCell(path: String): BackupCell {
    return BackupCell(
        id = requiredString("id", path),
        tableId = requiredString("tableId", path),
        rowId = requiredString("rowId", path),
        columnId = requiredString("columnId", path),
        value = requiredString("value", path),
        createdAt = requiredLong("createdAt", path),
        updatedAt = requiredLong("updatedAt", path)
    )
}

private fun JsonObject.toBackupFolder(path: String): BackupFolder {
    return BackupFolder(
        id = requiredString("id", path),
        name = requiredString("name", path),
        createdAt = requiredLong("createdAt", path),
        updatedAt = requiredLong("updatedAt", path),
        deletedAt = requiredNullableLong("deletedAt", path)
    )
}

@Suppress("UNCHECKED_CAST")
private fun Any?.asObject(path: String): JsonObject {
    return this as? JsonObject
        ?: throw BackupValidationException("$path must be an object.")
}

@Suppress("UNCHECKED_CAST")
private fun Any?.asArray(path: String): JsonArray {
    return this as? JsonArray
        ?: throw BackupValidationException("$path must be an array.")
}

private fun JsonObject.requiredArray(
    name: String,
    path: String
): JsonArray {
    return requiredValue(name, path).asArray("$path.$name")
}

private fun JsonObject.requiredString(
    name: String,
    path: String
): String {
    return requiredValue(name, path) as? String
        ?: throw BackupValidationException("$path.$name must be a string.")
}

private fun JsonObject.requiredNullableString(
    name: String,
    path: String
): String? {
    val value = requiredValue(name, path)
    return when (value) {
        null -> null
        is String -> value
        else -> throw BackupValidationException("$path.$name must be a string or null.")
    }
}

private fun JsonObject.requiredLong(
    name: String,
    path: String
): Long {
    return requiredValue(name, path) as? Long
        ?: throw BackupValidationException("$path.$name must be an integer.")
}

private fun JsonObject.requiredNullableLong(
    name: String,
    path: String
): Long? {
    val value = requiredValue(name, path)
    return when (value) {
        null -> null
        is Long -> value
        else -> throw BackupValidationException("$path.$name must be an integer or null.")
    }
}

private fun JsonObject.requiredInt(
    name: String,
    path: String
): Int {
    val value = requiredLong(name, path)
    if (value !in Int.MIN_VALUE..Int.MAX_VALUE) {
        throw BackupValidationException("$path.$name must fit in an integer.")
    }
    return value.toInt()
}

private fun JsonObject.requiredBoolean(
    name: String,
    path: String
): Boolean {
    return requiredValue(name, path) as? Boolean
        ?: throw BackupValidationException("$path.$name must be true or false.")
}

private fun JsonObject.requiredValue(
    name: String,
    path: String
): Any? {
    if (!containsKey(name)) {
        throw BackupValidationException("$path.$name is required.")
    }
    return this[name]
}

private class JsonParser(
    private val source: String
) {
    private var index = 0

    fun parse(): Any? {
        val value = parseValue()
        skipWhitespace()
        if (index != source.length) {
            fail("Unexpected content after JSON value.")
        }
        return value
    }

    private fun parseValue(): Any? {
        skipWhitespace()
        if (index >= source.length) {
            fail("Unexpected end of JSON.")
        }

        return when (source[index]) {
            '{' -> parseObject()
            '[' -> parseArray()
            '"' -> parseString()
            't' -> parseLiteral("true", true)
            'f' -> parseLiteral("false", false)
            'n' -> parseLiteral("null", null)
            '-', in '0'..'9' -> parseNumber()
            else -> fail("Unexpected JSON value.")
        }
    }

    private fun parseObject(): JsonObject {
        expect('{')
        skipWhitespace()
        val values = linkedMapOf<String, Any?>()

        if (peek('}')) {
            index++
            return values
        }

        while (true) {
            skipWhitespace()
            if (!peek('"')) {
                fail("Expected object key.")
            }

            val key = parseString()
            if (values.containsKey(key)) {
                fail("Duplicate object key.")
            }

            skipWhitespace()
            expect(':')
            values[key] = parseValue()
            skipWhitespace()

            when {
                peek(',') -> index++
                peek('}') -> {
                    index++
                    return values
                }
                else -> fail("Expected ',' or '}'.")
            }
        }
    }

    private fun parseArray(): JsonArray {
        expect('[')
        skipWhitespace()
        val values = mutableListOf<Any?>()

        if (peek(']')) {
            index++
            return values
        }

        while (true) {
            values.add(parseValue())
            skipWhitespace()

            when {
                peek(',') -> index++
                peek(']') -> {
                    index++
                    return values
                }
                else -> fail("Expected ',' or ']'.")
            }
        }
    }

    private fun parseString(): String {
        expect('"')
        val value = StringBuilder()

        while (index < source.length) {
            val char = source[index++]
            when {
                char == '"' -> return value.toString()
                char == '\\' -> value.append(parseEscapedCharacter())
                char < ' ' -> fail("String contains an invalid control character.")
                else -> value.append(char)
            }
        }

        fail("Unterminated string.")
    }

    private fun parseEscapedCharacter(): Char {
        if (index >= source.length) {
            fail("Unterminated escape sequence.")
        }

        return when (val escaped = source[index++]) {
            '"' -> '"'
            '\\' -> '\\'
            '/' -> '/'
            'b' -> '\b'
            'f' -> '\u000C'
            'n' -> '\n'
            'r' -> '\r'
            't' -> '\t'
            'u' -> parseUnicodeEscape()
            else -> fail("Invalid escape sequence.")
        }
    }

    private fun parseUnicodeEscape(): Char {
        if (index + 4 > source.length) {
            fail("Invalid unicode escape sequence.")
        }

        val hex = source.substring(index, index + 4)
        if (!hex.all { char -> char in '0'..'9' || char in 'a'..'f' || char in 'A'..'F' }) {
            fail("Invalid unicode escape sequence.")
        }

        index += 4
        return hex.toInt(16).toChar()
    }

    private fun parseNumber(): Long {
        val start = index

        if (peek('-')) {
            index++
        }

        when {
            index >= source.length -> fail("Invalid number.")
            source[index] == '0' -> index++
            source[index] in '1'..'9' -> {
                while (index < source.length && source[index] in '0'..'9') {
                    index++
                }
            }
            else -> fail("Invalid number.")
        }

        if (index < source.length && (source[index] == '.' || source[index] == 'e' || source[index] == 'E')) {
            fail("Backup numbers must be integers.")
        }

        return source.substring(start, index).toLongOrNull()
            ?: fail("Invalid number.")
    }

    private fun parseLiteral(
        literal: String,
        value: Any?
    ): Any? {
        if (!source.startsWith(literal, startIndex = index)) {
            fail("Invalid literal.")
        }
        index += literal.length
        return value
    }

    private fun skipWhitespace() {
        while (index < source.length && source[index].isWhitespace()) {
            index++
        }
    }

    private fun expect(char: Char) {
        if (!peek(char)) {
            fail("Expected '$char'.")
        }
        index++
    }

    private fun peek(char: Char): Boolean {
        return index < source.length && source[index] == char
    }

    private fun fail(message: String): Nothing {
        throw BackupValidationException("$message Position $index.")
    }
}
