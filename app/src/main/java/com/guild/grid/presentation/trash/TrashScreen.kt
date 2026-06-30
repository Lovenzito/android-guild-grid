package com.guild.grid.presentation.trash

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.guild.grid.presentation.components.GuildConfirmDialog
import com.guild.grid.presentation.components.GuildScreen
import com.guild.grid.presentation.components.GuildScreenHeader
import com.guild.grid.presentation.components.GuildSectionTitle
import com.guild.grid.presentation.components.GuildSecondaryButton
import kotlinx.coroutines.launch

data class TrashTableItem(
    val id: String,
    val name: String,
    val templateLabel: String,
    val statusLabel: String
)

@Composable
fun TrashScreen(
    tables: List<TrashTableItem>,
    onBackClick: () -> Unit,
    onEmptyTrashClick: (() -> Unit) -> Unit,
    onPermanentlyDeleteTableClick: (String, () -> Unit) -> Unit,
    onRestoreTableClick: (String, () -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    var isEmptyTrashConfirmationVisible by remember {
        mutableStateOf(false)
    }
    var tablePendingPermanentDeletion by remember {
        mutableStateOf<TrashTableItem?>(null)
    }
    val snackbarHostState = remember {
        SnackbarHostState()
    }
    val coroutineScope = rememberCoroutineScope()

    fun showFeedback(message: String) {
        coroutineScope.launch {
            snackbarHostState.showSnackbar(
                message = message,
                withDismissAction = true
            )
        }
    }

    val pendingTable = tablePendingPermanentDeletion

    if (isEmptyTrashConfirmationVisible) {
        GuildConfirmDialog(
            title = "Esvaziar lixeira?",
            message = "Todas as tabelas na lixeira serao apagadas definitivamente do dispositivo.",
            confirmText = "Esvaziar",
            dismissText = "Cancelar",
            isDestructive = true,
            onConfirm = {
                onEmptyTrashClick {
                    showFeedback("Lixeira esvaziada.")
                }
                isEmptyTrashConfirmationVisible = false
            },
            onDismiss = {
                isEmptyTrashConfirmationVisible = false
            }
        )
    }

    if (pendingTable != null) {
        GuildConfirmDialog(
            title = "Excluir definitivamente?",
            message = "A tabela \"${pendingTable.name}\" e seus dados serão apagados do dispositivo.",
            confirmText = "Excluir",
            dismissText = "Cancelar",
            isDestructive = true,
            onConfirm = {
                onPermanentlyDeleteTableClick(pendingTable.id) {
                    showFeedback("Tabela excluída definitivamente.")
                }
                tablePendingPermanentDeletion = null
            },
            onDismiss = {
                tablePendingPermanentDeletion = null
            }
        )
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        GuildScreen {
            item {
                GuildScreenHeader(
                    title = "Lixeira",
                    description = "Tabelas removidas da Home ficam aqui.",
                    onBackClick = onBackClick,
                    action = if (tables.isEmpty()) {
                        null
                    } else {
                        {
                            GuildSecondaryButton(
                                text = "Esvaziar",
                                onClick = {
                                    isEmptyTrashConfirmationVisible = true
                                }
                            )
                        }
                    }
                )
            }

            if (tables.isEmpty()) {
                item {
                    TrashEmptyState()
                }
            } else {
                item {
                    GuildSectionTitle(text = "Tabelas na lixeira")
                }

                items(
                    items = tables,
                    key = { table -> table.id }
                ) { table ->
                    TrashTableCard(
                        name = table.name,
                        templateLabel = table.templateLabel,
                        statusLabel = table.statusLabel,
                        onRestoreClick = {
                            onRestoreTableClick(table.id) {
                                showFeedback("Tabela restaurada.")
                            }
                        },
                        onDeleteClick = {
                            tablePendingPermanentDeletion = table
                        }
                    )
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
    }
}

@Composable
private fun TrashEmptyState(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 56.dp, horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.size(72.dp),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "A lixeira esta vazia",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "As tabelas removidas aparecerao aqui e poderao ser restauradas.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun TrashTableCard(
    name: String,
    templateLabel: String,
    statusLabel: String,
    onDeleteClick: () -> Unit,
    onRestoreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isMenuExpanded by remember {
        mutableStateOf(false)
    }

    Card(
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "$templateLabel · $statusLabel",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onRestoreClick
                ) {
                    Text(text = "Restaurar")
                }

                Box {
                    IconButton(
                        onClick = {
                            isMenuExpanded = true
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Mais ações",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    DropdownMenu(
                        expanded = isMenuExpanded,
                        onDismissRequest = {
                            isMenuExpanded = false
                        }
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "Excluir definitivamente",
                                    color = MaterialTheme.colorScheme.error
                                )
                            },
                            onClick = {
                                isMenuExpanded = false
                                onDeleteClick()
                            }
                        )
                    }
                }
            }
        }
    }
}
