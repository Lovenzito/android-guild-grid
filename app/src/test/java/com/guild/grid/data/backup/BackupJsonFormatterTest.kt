package com.guild.grid.data.backup

import org.junit.Assert.assertEquals
import org.junit.Test

class BackupJsonFormatterTest {

    @Test
    fun encodeCreatesVersionedBackupJson() {
        val backup = GuildGridBackup(
            tables = listOf(
                BackupTable(
                    id = "table-1",
                    name = "Compras \"sexta\"",
                    templateKey = "shopping",
                    createdAt = 10L,
                    updatedAt = 20L,
                    deletedAt = null,
                    folderId = null,
                    isFavorite = true
                )
            ),
            columns = listOf(
                BackupColumn(
                    id = "column-1",
                    tableId = "table-1",
                    name = "Produto",
                    type = "text",
                    position = 0,
                    createdAt = 11L,
                    updatedAt = 21L,
                    deletedAt = null
                )
            ),
            rows = listOf(
                BackupRow(
                    id = "row-1",
                    tableId = "table-1",
                    position = 0,
                    createdAt = 12L,
                    updatedAt = 22L,
                    deletedAt = null
                )
            ),
            cells = listOf(
                BackupCell(
                    id = "cell-1",
                    tableId = "table-1",
                    rowId = "row-1",
                    columnId = "column-1",
                    value = "Cafe\n7",
                    createdAt = 13L,
                    updatedAt = 23L
                )
            )
        )

        val json = BackupJsonFormatter.encode(backup)

        assertEquals(
            "{" +
                "\"version\":1," +
                "\"tables\":[{" +
                "\"id\":\"table-1\"," +
                "\"name\":\"Compras \\\"sexta\\\"\"," +
                "\"templateKey\":\"shopping\"," +
                "\"createdAt\":10," +
                "\"updatedAt\":20," +
                "\"deletedAt\":null," +
                "\"folderId\":null," +
                "\"isFavorite\":true" +
                "}]," +
                "\"columns\":[{" +
                "\"id\":\"column-1\"," +
                "\"tableId\":\"table-1\"," +
                "\"name\":\"Produto\"," +
                "\"type\":\"text\"," +
                "\"position\":0," +
                "\"createdAt\":11," +
                "\"updatedAt\":21," +
                "\"deletedAt\":null" +
                "}]," +
                "\"rows\":[{" +
                "\"id\":\"row-1\"," +
                "\"tableId\":\"table-1\"," +
                "\"position\":0," +
                "\"createdAt\":12," +
                "\"updatedAt\":22," +
                "\"deletedAt\":null" +
                "}]," +
                "\"cells\":[{" +
                "\"id\":\"cell-1\"," +
                "\"tableId\":\"table-1\"," +
                "\"rowId\":\"row-1\"," +
                "\"columnId\":\"column-1\"," +
                "\"value\":\"Cafe\\n7\"," +
                "\"createdAt\":13," +
                "\"updatedAt\":23" +
                "}]," +
                "\"folders\":[]" +
                "}",
            json
        )
    }
}
