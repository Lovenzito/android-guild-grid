package com.guild.grid.data.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class BackupJsonParserTest {

    @Test
    fun decodeAcceptsVersionedBackupJson() {
        val backup = GuildGridBackup(
            tables = listOf(
                BackupTable(
                    id = "table-1",
                    name = "Tabela",
                    templateKey = "blank",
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
                    name = "Nome",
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

        val decodedBackup = BackupJsonParser.decode(
            content = BackupJsonFormatter.encode(backup)
        )

        assertEquals(backup, decodedBackup)
    }

    @Test
    fun decodeRejectsUnsupportedVersion() {
        val error = assertThrows(UnsupportedBackupVersionException::class.java) {
            BackupJsonParser.decode(
                content = """
                    {
                      "version": 2,
                      "tables": [],
                      "columns": [],
                      "rows": [],
                      "cells": [],
                      "folders": []
                    }
                """.trimIndent()
            )
        }

        assertEquals("Backup version is not supported.", error.message)
    }

    @Test
    fun decodeRejectsMissingRequiredSection() {
        val error = assertThrows(BackupValidationException::class.java) {
            BackupJsonParser.decode(
                content = """
                    {
                      "version": 1,
                      "tables": [],
                      "rows": [],
                      "cells": [],
                      "folders": []
                    }
                """.trimIndent()
            )
        }

        assertEquals("backup.columns is required.", error.message)
    }

    @Test
    fun decodeRejectsInvalidFieldType() {
        val error = assertThrows(BackupValidationException::class.java) {
            BackupJsonParser.decode(
                content = """
                    {
                      "version": 1,
                      "tables": [
                        {
                          "id": "table-1",
                          "name": "Tabela",
                          "templateKey": "blank",
                          "createdAt": 10,
                          "updatedAt": "20",
                          "deletedAt": null,
                          "folderId": null,
                          "isFavorite": false
                        }
                      ],
                      "columns": [],
                      "rows": [],
                      "cells": [],
                      "folders": []
                    }
                """.trimIndent()
            )
        }

        assertEquals("backup.tables[0].updatedAt must be an integer.", error.message)
    }

    @Test
    fun decodeRejectsInvalidJson() {
        val error = assertThrows(BackupValidationException::class.java) {
            BackupJsonParser.decode(
                content = "{"
            )
        }

        assertEquals("Expected object key. Position 1.", error.message)
    }
}
