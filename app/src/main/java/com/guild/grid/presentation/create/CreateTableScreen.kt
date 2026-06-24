package com.guild.grid.presentation.create

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class CreateTableTemplateItem (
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
    onBackClick: () -> Unit,
    onCreateBlankClick: (tableName: String) -> Unit,
    onTemplateClick: (templateId: String, tableName: String) -> Unit,
    modifier: Modifier = Modifier,
    templates: List<CreateTableTemplateItem> = MockCreateTemplates
) {
    var tableName by rememberSaveable {
        mutableStateOf("")
    }

    val trimmedName = tableName.trim()
    val canCreate = trimmedName.isNotEmpty()

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                CreateTableHeader(
                    tableName = tableName,
                    canCreate = canCreate,
                    onTableNameChange = { value ->
                        tableName = value
                    },
                    onBackClick = onBackClick,
                    onCreateBlankClick = {
                        onCreateBlankClick(trimmedName)
                    }
                )
            }

            item {
                Text(
                    text = "Templates",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            items(
                items = templates,
                key = { template -> template.id }
            ) { template ->
                TemplateCard(
                    template = template,
                    enabled = canCreate,
                    onClick = {
                        onTemplateClick(template.id, trimmedName)
                    }
                )
            }
        }
    }
}

@Composable
private fun CreateTableHeader(
    tableName: String,
    canCreate: Boolean,
    onTableNameChange: (String) -> Unit,
    onBackClick: () -> Unit,
    onCreateBlankClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedButton(
            onClick = onBackClick
        ) {
            Text(text = "Voltar")
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Nova tabela",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Dê um nome e escolha como quer começar.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = tableName,
            onValueChange = onTableNameChange,
            label = {
                Text(text = "Nome da tabela")
            },
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            modifier = Modifier.fillMaxWidth(),
            enabled = canCreate,
            onClick = onCreateBlankClick
        ) {
            Text(text = "Criar em branco")
        }
    }
}

@Composable
private fun TemplateCard(
    template: CreateTableTemplateItem,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                enabled = enabled,
                onClick = onClick
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = template.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = template.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = template.columnsPreview,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )

            if (!enabled) {
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Informe um nome para usar este template.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}