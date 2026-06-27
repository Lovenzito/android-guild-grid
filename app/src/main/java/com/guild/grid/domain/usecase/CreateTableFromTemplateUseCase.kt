package com.guild.grid.domain.usecase

import com.guild.grid.data.repository.TableColumnSpec
import com.guild.grid.data.repository.TableRepository

class CreateTableFromTemplateUseCase(
    private val tableRepository: TableRepository
) {
    suspend operator fun invoke(
        name: String,
        templateKey: String
    ): String {
        val trimmedName = name.trim()

        require(trimmedName.isNotEmpty()) {
            "Table name cannot be empty."
        }

        return tableRepository.createTableWithColumns(
            name = trimmedName,
            templateKey = templateKey,
            columnSpecs = columnsForTemplate(templateKey)
        )
    }

    private fun columnsForTemplate(templateKey: String): List<TableColumnSpec> {
        return when (templateKey) {
            "quick_note" -> listOf(
                TableColumnSpec(name = "Conteúdo")
            )

            "checklist" -> listOf(
                TableColumnSpec(
                    name = "Feito",
                    type = "boolean",
                    defaultValue = "false"
                ),
                TableColumnSpec(name = "Item")
            )

            "shopping" -> listOf(
                TableColumnSpec(name = "Item"),
                TableColumnSpec(name = "Qtd"),
                TableColumnSpec(name = "Categoria")
            )

            "inventory" -> listOf(
                TableColumnSpec(name = "Item"),
                TableColumnSpec(name = "Qtd"),
                TableColumnSpec(name = "Local")
            )

            "finance" -> listOf(
                TableColumnSpec(name = "Data"),
                TableColumnSpec(name = "Descrição"),
                TableColumnSpec(name = "Tipo"),
                TableColumnSpec(name = "Valor")
            )

            "stock" -> listOf(
                TableColumnSpec(name = "Produto"),
                TableColumnSpec(name = "Qtd"),
                TableColumnSpec(name = "Local"),
                TableColumnSpec(name = "Status")
            )

            else -> listOf(
                TableColumnSpec(name = "Coluna 1")
            )
        }
    }
}