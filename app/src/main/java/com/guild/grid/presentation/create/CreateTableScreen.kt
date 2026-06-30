package com.guild.grid.presentation.create

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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
    val templateDisabledMessage = if (uiState.isCreating) {
        "Aguarde a criação atual."
    } else {
        null
    }
    val blankTableDisabledMessage = when {
        uiState.isCreating -> "Aguarde a criação atual."
        trimmedName.isEmpty() -> "Digite um nome acima para criar."
        else -> null
    }

    GuildScreen(
        modifier = modifier
    ) {
        item {
            CreateTableHeader(
                tableName = uiState.tableName,
                isCreating = uiState.isCreating,
                onTableNameChange = onTableNameChange,
                onBackClick = onBackClick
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
            BlankTableSection(
                enabled = uiState.canCreateBlankTable,
                disabledMessage = blankTableDisabledMessage,
                onCreateBlankClick = onCreateBlankClick
            )
        }

        item {
            TemplateSectionHeader(
                waitingForName = trimmedName.isEmpty() && !uiState.isCreating
            )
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
                disabledMessage = templateDisabledMessage,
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
    isCreating: Boolean,
    onTableNameChange: (String) -> Unit,
    onBackClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        GuildScreenHeader(
            title = "Nova tabela",
            onBackClick = onBackClick
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Dê um nome à sua tabela",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            modifier = Modifier.padding(top = 2.dp),
            text = "Você poderá alterá-lo depois.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f)
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = tableName,
            onValueChange = onTableNameChange,
            label = {
                Text(text = "Nome da tabela")
            },
            placeholder = {
                Text(text = "Ex.: Compras da semana")
            },
            singleLine = true,
            enabled = !isCreating
        )
    }
}

@Composable
private fun BlankTableSection(
    enabled: Boolean,
    disabledMessage: String?,
    onCreateBlankClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        GuildSectionTitle(text = "Começar do zero")

        Spacer(modifier = Modifier.height(8.dp))

        GuildTemplateCard(
            title = "Tabela do zero",
            description = "Crie uma tabela vazia para personalizar depois.",
            columnsPreview = "Coluna 1 · Coluna 2 · Coluna 3",
            enabled = enabled,
            disabledMessage = disabledMessage,
            onClick = onCreateBlankClick
        )
    }
}

@Composable
private fun TemplateSectionHeader(
    waitingForName: Boolean
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        GuildSectionTitle(text = "Escolha um template")

        if (waitingForName) {
            Text(
                modifier = Modifier.padding(top = 2.dp),
                text = "Digite um nome acima para liberar os modelos.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f)
            )
        }
    }
}
