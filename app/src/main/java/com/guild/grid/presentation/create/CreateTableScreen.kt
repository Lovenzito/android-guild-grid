package com.guild.grid.presentation.create

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.guild.grid.presentation.components.GuildFullWidthPrimaryButton
import com.guild.grid.presentation.components.GuildScreen
import com.guild.grid.presentation.components.GuildScreenHeader
import com.guild.grid.presentation.components.GuildSectionTitle
import com.guild.grid.presentation.components.GuildTemplateCard

data class CreateTableTemplateItem(
    val id: String,
    val title: String,
    val description: String,
    val columnsPreview: String
)

private val MockCreateTemplates = listOf(
    CreateTableTemplateItem(
        id = "quick_note",
        title = "Nota rápida",
        description = "Uma estrutura simples para anotações curtas.",
        columnsPreview = "Conteúdo"
    ),
    CreateTableTemplateItem(
        id = "checklist",
        title = "Checklist",
        description = "Lista com itens marcáveis.",
        columnsPreview = "Feito · Item"
    ),
    CreateTableTemplateItem(
        id = "shopping",
        title = "Compras",
        description = "Organize item, quantidade e categoria.",
        columnsPreview = "Item · Qtd · Categoria"
    ),
    CreateTableTemplateItem(
        id = "inventory",
        title = "Inventário",
        description = "Controle itens, quantidade e local.",
        columnsPreview = "Item · Qtd · Local"
    ),
    CreateTableTemplateItem(
        id = "finance",
        title = "Finanças simples",
        description = "Registre entradas, saídas e valores.",
        columnsPreview = "Data · Descrição · Tipo · Valor"
    ),
    CreateTableTemplateItem(
        id = "stock",
        title = "Estoque simples",
        description = "Controle produtos e status de reposição.",
        columnsPreview = "Produto · Qtd · Local · Status"
    )
)

@Composable
fun CreateTableScreen(
    uiState: CreateTableUiState,
    onTableNameChange: (String) -> Unit,
    onBackClick: () -> Unit,
    onCreateBlankClick: () -> Unit,
    onTemplateClick: (templateId: String, tableName: String) -> Unit,
    modifier: Modifier = Modifier,
    templates: List<CreateTableTemplateItem> = MockCreateTemplates
) {
    val trimmedName = uiState.tableName.trim()
    val canUseTemplate = trimmedName.isNotEmpty() && !uiState.isCreating

    GuildScreen(
        modifier = modifier
    ) {
        item {
            CreateTableHeader(
                tableName = uiState.tableName,
                canCreate = uiState.canCreateBlankTable,
                isCreating = uiState.isCreating,
                onTableNameChange = onTableNameChange,
                onBackClick = onBackClick,
                onCreateBlankClick = onCreateBlankClick
            )
        }

        if (uiState.errorMessage != null) {
            item {
                Text(
                    text = uiState.errorMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        item {
            GuildSectionTitle(text = "Templates")
        }

        items(
            items = templates,
            key = { template -> template.id }
        ) { template ->
            GuildTemplateCard(
                title = template.title,
                description = template.description,
                columnsPreview = template.columnsPreview,
                enabled = canUseTemplate,
                disabledMessage = if (uiState.isCreating) {
                    "Aguarde a criação atual."
                } else {
                    null
                },
                onClick = {
                    onTemplateClick(template.id, trimmedName)
                }
            )
        }
    }
}

@Composable
private fun CreateTableHeader(
    tableName: String,
    canCreate: Boolean,
    isCreating: Boolean,
    onTableNameChange: (String) -> Unit,
    onBackClick: () -> Unit,
    onCreateBlankClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        GuildScreenHeader(
            title = "Nova tabela",
            description = "Dê um nome e escolha como quer começar.",
            onBackClick = onBackClick
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = tableName,
            onValueChange = onTableNameChange,
            label = {
                Text(text = "Nome da tabela")
            },
            singleLine = true,
            enabled = !isCreating
        )

        if (tableName.trim().isEmpty() && !isCreating) {
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Digite um nome para continuar.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        GuildFullWidthPrimaryButton(
            text = if (isCreating) {
                "Criando..."
            } else {
                "Criar em branco"
            },
            enabled = canCreate,
            onClick = onCreateBlankClick
        )
    }
}
