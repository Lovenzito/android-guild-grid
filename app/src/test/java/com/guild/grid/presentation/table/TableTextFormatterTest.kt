package com.guild.grid.presentation.table

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TableTextFormatterTest {

    @Test
    fun formatTableAsPlainText_formatsCompactTableAsStructuredMessage() {
        val columns = listOf(
            TableColumnUiModel(id = "name", name = "Nome"),
            TableColumnUiModel(id = "age", name = "Idade"),
            TableColumnUiModel(id = "sleepy", name = "Com sono", type = "boolean"),
        )

        val rows = listOf(
            TableRowUiModel(
                id = "row-1",
                values = mapOf(
                    "name" to "Alan",
                    "age" to "26",
                    "sleepy" to "true",
                )
            ),
            TableRowUiModel(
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

        assertTrue(text.contains("*teste de export*"))
        assertTrue(text.contains("1.\nNome: Alan\nIdade: 26\nCom sono: sim"))
        assertTrue(text.contains("2.\nNome: Emanuel\nIdade: 5\nCom sono: sim"))
        assertFalse(text.contains("Nome | Idade | Com sono"))
        assertFalse(text.contains("┌"))
    }
}
