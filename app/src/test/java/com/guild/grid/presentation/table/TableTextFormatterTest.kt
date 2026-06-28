package com.guild.grid.presentation.table

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TableTextFormatterTest {

    @Test
    fun formatTableAsPlainText_drawsCompactTableWithColumnBorders() {
        val columns = listOf(
            MockTableColumn(id = "name", name = "Nome"),
            MockTableColumn(id = "age", name = "Idade"),
            MockTableColumn(id = "sleepy", name = "Com sono", type = "boolean"),
        )

        val rows = listOf(
            MockTableRow(
                id = "row-1",
                values = mapOf(
                    "name" to "Alan",
                    "age" to "26",
                    "sleepy" to "true",
                )
            ),
            MockTableRow(
                id = "row-2",
                values = mapOf(
                    "name" to "Emanuel",
                    "age" to "5",
                    "sleepy" to "true",
                )
            ),
        )

        val text = formatTableAsPlainText(
            tableName = "teste de export",
            columns = columns,
            rows = rows
        )

        assertTrue(text.contains("┌─────────┬───────┬──────────┐"))
        assertTrue(text.contains("│ Nome    │ Idade │ Com sono │"))
        assertTrue(text.contains("│ Alan    │ 26    │ ☑        │"))
        assertTrue(text.contains("│ Emanuel │ 5     │ ☑        │"))
        assertFalse(text.contains("Nome | Idade | Com sono"))
    }
}
