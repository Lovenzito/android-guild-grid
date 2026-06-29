package com.guild.grid.core.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHost
import androidx.navigation.NavType
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.guild.grid.presentation.home.HomeScreen
import com.guild.grid.presentation.create.CreateTableScreen
import com.guild.grid.presentation.table.TableScreen
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.guild.grid.presentation.create.CreateTableViewModel
import com.guild.grid.presentation.create.CreateTableViewModelFactory
import androidx.lifecycle.viewmodel.compose.viewModel
import com.guild.grid.presentation.home.HomeViewModel
import com.guild.grid.presentation.home.HomeViewModelFactory
import com.guild.grid.presentation.table.TableDetailViewModel
import com.guild.grid.presentation.table.TableDetailViewModelFactory
import com.guild.grid.presentation.trash.TrashScreen
import com.guild.grid.presentation.trash.TrashViewModel
import com.guild.grid.presentation.trash.TrashViewModelFactory

@Composable
fun GuildNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = GuildRoutes.HOME,
        modifier = modifier
    ) {

        composable(route = GuildRoutes.HOME) {
            val context = LocalContext.current

            val viewModelFactory = remember(context) {
                HomeViewModelFactory(context.applicationContext)
            }

            val homeViewModel: HomeViewModel = viewModel(
                factory = viewModelFactory
            )

            val uiState by homeViewModel.uiState.collectAsState()

            HomeScreen(
                tables = uiState.tables,
                onCreateTableClick = {
                    navController.navigate(GuildRoutes.CREATE_TABLE)
                },
                onTrashClick = {
                    navController.navigate(GuildRoutes.TRASH)
                },
                onExportBackupClick = { onExported, onFailed ->
                    homeViewModel.exportBackup(
                        onExported = onExported,
                        onFailed = onFailed
                    )
                },
                onImportBackupClick = { content, onImported, onFailed ->
                    homeViewModel.importBackup(
                        content = content,
                        onImported = onImported,
                        onFailed = onFailed
                    )
                },
                onTableClick = { tableId ->
                    navController.navigate(GuildRoutes.tableDetail(tableId))
                },
                onDuplicateTableClick = { tableId, onDuplicated ->
                    homeViewModel.duplicateTable(
                        tableId = tableId,
                        onDuplicated = onDuplicated
                    )
                },
                onMoveTableToTrashClick = { tableId, onMoved ->
                    homeViewModel.moveTableToTrash(
                        tableId = tableId,
                        onMoved = onMoved
                    )
                },
                onRestoreTableFromTrashClick = { tableId, onRestored ->
                    homeViewModel.restoreTableFromTrash(
                        tableId = tableId,
                        onRestored = onRestored
                    )
                },
                onFavoriteTableClick = homeViewModel::setTableFavorite
            )
        }

        composable(route = GuildRoutes.TRASH) {
            val context = LocalContext.current

            val viewModelFactory = remember(context) {
                TrashViewModelFactory(context.applicationContext)
            }

            val trashViewModel: TrashViewModel = viewModel(
                factory = viewModelFactory
            )

            val uiState by trashViewModel.uiState.collectAsState()

            TrashScreen(
                tables = uiState.tables,
                onBackClick = {
                    navController.popBackStack()
                },
                onEmptyTrashClick = { onEmptied ->
                    trashViewModel.emptyTrash(
                        onEmptied = onEmptied
                    )
                },
                onPermanentlyDeleteTableClick = { tableId, onDeleted ->
                    trashViewModel.permanentlyDeleteTable(
                        tableId = tableId,
                        onDeleted = onDeleted
                    )
                },
                onRestoreTableClick = { tableId, onRestored ->
                    trashViewModel.restoreTable(
                        tableId = tableId,
                        onRestored = onRestored
                    )
                }
            )
        }

        composable(route = GuildRoutes.CREATE_TABLE) {
            val context = LocalContext.current

            val viewModelFactory = remember(context) {
                CreateTableViewModelFactory(context.applicationContext)
            }

            val createTableViewModel: CreateTableViewModel = viewModel(
                factory = viewModelFactory
            )

            val uiState by createTableViewModel.uiState.collectAsState()

            val createdTableId = uiState.createdTableId

            LaunchedEffect(createdTableId) {
                if (createdTableId != null) {
                    createTableViewModel.consumeCreatedTableId()

                    navController.navigate(GuildRoutes.tableDetail(createdTableId)) {
                        popUpTo(GuildRoutes.CREATE_TABLE) {
                            inclusive = true
                        }
                    }
                }
            }

            CreateTableScreen(
                uiState = uiState,
                onTableNameChange = createTableViewModel::onTableNameChange,
                onBackClick = {
                    navController.popBackStack()
                },
                onCreateBlankClick = {
                    createTableViewModel.createBlankTable()
                },
                onTemplateClick = { templateId, _ ->
                    createTableViewModel.createTableFromTemplate(templateId)
                }
            )
        }

        composable(
            route = GuildRoutes.TABLE_DETAIL,
            arguments = listOf(
                navArgument(GuildRoutes.TABLE_ID_ARG) {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val tableId = backStackEntry.arguments
                ?.getString(GuildRoutes.TABLE_ID_ARG)
                .orEmpty()

            val context = LocalContext.current

            val viewModelFactory = remember(context, tableId) {
                TableDetailViewModelFactory(
                    context = context.applicationContext,
                    tableId = tableId
                )
            }

            val tableDetailViewModel: TableDetailViewModel = viewModel(
                factory = viewModelFactory
            )

            val uiState by tableDetailViewModel.uiState.collectAsState()

            TableScreen(
                tableId = tableId,
                loadedTableName = uiState.tableName,
                loadedTemplateKey = uiState.templateKey,
                loadedColumns = uiState.columns,
                loadedRows = uiState.rows,
                isLoading = uiState.isLoading,
                errorMessage = uiState.errorMessage,
                onCellValueChange = tableDetailViewModel::updateCellValue,
                onColumnNameChange = tableDetailViewModel::renameColumn,
                onAddRowRequest = tableDetailViewModel::addRow,
                onAddColumnRequest = tableDetailViewModel::addColumn,
                onAddBooleanColumnRequest = tableDetailViewModel::addBooleanColumn,
                onDeleteRowRequest = tableDetailViewModel::deleteRow,
                onDeleteColumnRequest = tableDetailViewModel::deleteColumn,
                onTableNameChange = tableDetailViewModel::renameTable,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}

@Composable
private fun PlaceholderScreen(
    title: String,
    description: String,
    primaryActionText: String,
    onPrimaryAction: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(onClick = onPrimaryAction) {
                Text(text = primaryActionText)
            }
        }
    }
}

private fun String.toRouteSuffix(): String {
    return lowercase()
        .replace(Regex("[^a-z0-9]+"), "-")
        .trim('-')
        .ifBlank { "untitled" }
}
