package com.guild.grid.presentation.home

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.guild.grid.presentation.components.GuildFullWidthPrimaryButton
import com.guild.grid.presentation.components.GuildScreen
import com.guild.grid.presentation.components.GuildSectionTitle
import com.guild.grid.presentation.components.GuildEmptyState
import com.guild.grid.presentation.components.GuildTableCard
import com.guild.grid.presentation.components.GuildScreenHeader
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.guild.grid.data.backup.BackupValidationException
import com.guild.grid.data.backup.UnsupportedBackupVersionException
import com.guild.grid.presentation.components.GuildConfirmDialog
import kotlinx.coroutines.launch

private const val BackupDocumentMimeType = "application/octet-stream"
private const val BackupDocumentName = "guild-grid-backup.gnt"

data class HomeTableItem(
    val id: String,
    val name: String,
    val templateLabel: String,
    val summary: String,
    val updatedLabel: String,
    val isFavorite: Boolean
)

@Composable
fun HomeScreen(
    tables: List<HomeTableItem>,
    onCreateTableClick: () -> Unit,
    onTrashClick: () -> Unit,
    onExportBackupClick: ((String) -> Unit, () -> Unit) -> Unit,
    onImportBackupClick: (String, () -> Unit, (Throwable) -> Unit) -> Unit,
    onTableClick: (String) -> Unit,
    onDuplicateTableClick: (String, () -> Unit) -> Unit,
    onMoveTableToTrashClick: (String, () -> Unit) -> Unit,
    onRestoreTableFromTrashClick: (String, () -> Unit) -> Unit,
    onFavoriteTableClick: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {

    var tablePendingMoveToTrash by remember {
        mutableStateOf<HomeTableItem?>(null)
    }
    var backupPendingImport by remember {
        mutableStateOf<String?>(null)
    }
    var searchQuery by rememberSaveable {
        mutableStateOf("")
    }
    val snackbarHostState = remember {
        SnackbarHostState()
    }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    fun showFeedback(message: String) {
        coroutineScope.launch {
            snackbarHostState.showSnackbar(
                message = message,
                withDismissAction = true
            )
        }
    }

    val openBackupDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val backupContent = readBackupDocument(
                context = context,
                uri = uri
            )

            if (backupContent == null) {
                showFeedback("Nao foi possivel ler o backup.")
            } else {
                backupPendingImport = backupContent
            }
        }
    }

    val createBackupDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(BackupDocumentMimeType)
    ) { uri ->
        if (uri != null) {
            onExportBackupClick(
                { backupContent ->
                    val wasSaved = writeBackupDocument(
                        context = context,
                        uri = uri,
                        content = backupContent
                    )

                    if (wasSaved) {
                        showFeedback("Backup salvo.")
                    } else {
                        showFeedback("Nao foi possivel salvar o backup.")
                    }
                },
                {
                    showFeedback("Nao foi possivel gerar o backup.")
                }
            )
        }
    }

    val pendingTable = tablePendingMoveToTrash
    val pendingBackupContent = backupPendingImport
    val normalizedSearchQuery = searchQuery.trim()
    val visibleTables = remember(tables, normalizedSearchQuery) {
        if (normalizedSearchQuery.isBlank()) {
            tables
        } else {
            tables.filter { table ->
                table.name.contains(normalizedSearchQuery, ignoreCase = true)
            }
        }
    }
    val favoriteTables = remember(visibleTables, normalizedSearchQuery) {
        if (normalizedSearchQuery.isBlank()) {
            visibleTables.filter { table -> table.isFavorite }
        } else {
            emptyList()
        }
    }
    val recentTables = remember(visibleTables, normalizedSearchQuery) {
        if (normalizedSearchQuery.isBlank()) {
            visibleTables.filterNot { table -> table.isFavorite }
        } else {
            visibleTables
        }
    }

    if (pendingTable != null) {
        GuildConfirmDialog(
            title = "Mover para lixeira?",
            message = "A tabela \"${pendingTable.name}\" sairá da Home e ficará separada das tabelas ativas.",
            confirmText = "Mover",
            dismissText = "Cancelar",
            isDestructive = true,
            onConfirm = {
                onMoveTableToTrashClick(pendingTable.id) {
                    coroutineScope.launch {
                        val result = snackbarHostState.showSnackbar(
                            message = "Tabela movida para a lixeira.",
                            actionLabel = "Desfazer",
                            withDismissAction = true
                        )

                        if (result == SnackbarResult.ActionPerformed) {
                            onRestoreTableFromTrashClick(pendingTable.id) {
                                showFeedback("Tabela restaurada.")
                            }
                        }
                    }
                }
                tablePendingMoveToTrash = null
            },
            onDismiss = {
                tablePendingMoveToTrash = null
            }
        )
    }

    if (pendingBackupContent != null) {
        GuildConfirmDialog(
            title = "Restaurar backup?",
            message = "Os dados atuais serao substituidos pelo arquivo escolhido.",
            confirmText = "Restaurar",
            dismissText = "Cancelar",
            isDestructive = true,
            onConfirm = {
                onImportBackupClick(
                    pendingBackupContent,
                    {
                        showFeedback("Backup restaurado.")
                    },
                    { error ->
                        showFeedback(error.toBackupRestoreMessage())
                    }
                )
                backupPendingImport = null
            },
            onDismiss = {
                backupPendingImport = null
            }
        )
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        GuildScreen {
            item {
                HomeHeader(
                    onCreateTableClick = onCreateTableClick,
                    onTrashClick = onTrashClick,
                    onExportBackupClick = {
                        createBackupDocumentLauncher.launch(BackupDocumentName)
                    },
                    onImportBackupClick = {
                        openBackupDocumentLauncher.launch(arrayOf(BackupDocumentMimeType, "*/*"))
                    },
                    showCreateButton = tables.isNotEmpty()
                )
            }

            if (tables.isEmpty()) {
                item {
                    GuildEmptyState(
                        title = "Nada por aqui ainda",
                        description = "Crie sua primeira tabela, checklist ou lista estruturada.",
                        actionText = "Criar primeira tabela",
                        onActionClick = onCreateTableClick
                    )
                }
            } else {
                item {
                    OutlinedTextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = searchQuery,
                        onValueChange = { newValue ->
                            searchQuery = newValue
                        },
                        label = {
                            Text(text = "Buscar tabela")
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null
                            )
                        },
                        singleLine = true
                    )
                }

                if (visibleTables.isEmpty()) {
                    item {
                        GuildSectionTitle(text = "Resultados")
                    }

                    item {
                        GuildEmptyState(
                            title = "Nenhuma tabela encontrada",
                            description = "Tente buscar por outro nome."
                        )
                    }
                } else if (normalizedSearchQuery.isBlank()) {
                    if (favoriteTables.isNotEmpty()) {
                        item {
                            GuildSectionTitle(text = "Favoritos")
                        }

                        tableCardItems(
                            tables = favoriteTables,
                            onTableClick = onTableClick,
                            onFavoriteTableClick = onFavoriteTableClick,
                            onDuplicateTableClick = { table ->
                                onDuplicateTableClick(table.id) {
                                    showFeedback("Tabela duplicada.")
                                }
                            },
                            onMoveTableToTrashClick = { table ->
                                tablePendingMoveToTrash = table
                            }
                        )
                    }

                    if (recentTables.isNotEmpty()) {
                        item {
                            GuildSectionTitle(text = "Recentes")
                        }

                        tableCardItems(
                            tables = recentTables,
                            onTableClick = onTableClick,
                            onFavoriteTableClick = onFavoriteTableClick,
                            onDuplicateTableClick = { table ->
                                onDuplicateTableClick(table.id) {
                                    showFeedback("Tabela duplicada.")
                                }
                            },
                            onMoveTableToTrashClick = { table ->
                                tablePendingMoveToTrash = table
                            }
                        )
                    }
                } else {
                    item {
                        GuildSectionTitle(text = "Resultados")
                    }

                    tableCardItems(
                        tables = recentTables,
                        onTableClick = onTableClick,
                        onFavoriteTableClick = onFavoriteTableClick,
                        onDuplicateTableClick = { table ->
                            onDuplicateTableClick(table.id) {
                                showFeedback("Tabela duplicada.")
                            }
                        },
                        onMoveTableToTrashClick = { table ->
                            tablePendingMoveToTrash = table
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

private fun writeBackupDocument(
    context: Context,
    uri: Uri,
    content: String
): Boolean {
    return runCatching {
        val outputStream = context.contentResolver.openOutputStream(uri)
            ?: error("Could not open backup document.")

        outputStream.use { stream ->
            stream.write(content.toByteArray(Charsets.UTF_8))
        }
    }.isSuccess
}

private fun readBackupDocument(
    context: Context,
    uri: Uri
): String? {
    return runCatching {
        val inputStream = context.contentResolver.openInputStream(uri)
            ?: error("Could not open backup document.")

        inputStream.bufferedReader(Charsets.UTF_8).use { reader ->
            reader.readText()
        }
    }.getOrNull()
}

private fun Throwable.toBackupRestoreMessage(): String {
    return when (this) {
        is UnsupportedBackupVersionException -> {
            "Backup criado por outra versao do app."
        }
        is BackupValidationException -> {
            "Arquivo de backup invalido."
        }
        else -> {
            "Nao foi possivel restaurar. Seus dados nao foram alterados."
        }
    }
}

private fun LazyListScope.tableCardItems(
    tables: List<HomeTableItem>,
    onTableClick: (String) -> Unit,
    onFavoriteTableClick: (String, Boolean) -> Unit,
    onDuplicateTableClick: (HomeTableItem) -> Unit,
    onMoveTableToTrashClick: (HomeTableItem) -> Unit
) {
    items(
        items = tables,
        key = { table -> table.id }
    ) { table ->
        GuildTableCard(
            name = table.name,
            templateLabel = table.templateLabel,
            summary = table.summary,
            updatedLabel = table.updatedLabel,
            isFavorite = table.isFavorite,
            onClick = {
                onTableClick(table.id)
            },
            onFavoriteClick = {
                onFavoriteTableClick(table.id, !table.isFavorite)
            },
            onDuplicateClick = {
                onDuplicateTableClick(table)
            },
            onMoveToTrashClick = {
                onMoveTableToTrashClick(table)
            }
        )
    }
}

@Composable
private fun HomeHeader(
    onCreateTableClick: () -> Unit,
    onTrashClick: () -> Unit,
    onExportBackupClick: () -> Unit,
    onImportBackupClick: () -> Unit,
    showCreateButton: Boolean
)  {
    var menuExpanded by rememberSaveable {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        GuildScreenHeader(
            title = "Guild Grid",
            description = "Tabelas, listas e notas estruturadas. Offline, simples e rápido.",
            action = {
                Box {
                    IconButton(
                        onClick = {
                            menuExpanded = !menuExpanded
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Mais opções"
                        )
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = {
                            menuExpanded = false
                        }
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(text = "Lixeira")
                            },
                            onClick = {
                                menuExpanded = false
                                onTrashClick()
                            }
                        )

                        DropdownMenuItem(
                            text = {
                                Text(text = "Salvar backup")
                            },
                            onClick = {
                                menuExpanded = false
                                onExportBackupClick()
                            }
                        )

                        DropdownMenuItem(
                            text = {
                                Text(text = "Restaurar backup")
                            },
                            onClick = {
                                menuExpanded = false
                                onImportBackupClick()
                            }
                        )
                    }
                }
            }
        )

        if (showCreateButton) {
            Spacer(modifier = Modifier.height(20.dp))

            GuildFullWidthPrimaryButton(
                text = "+ Nova tabela",
                onClick = onCreateTableClick
            )
        }
    }
}
