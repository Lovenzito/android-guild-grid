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
            HomeScreen(
                onCreateTableClick = {
                    navController.navigate(GuildRoutes.CREATE_TABLE)
                },
                onTableClick = { tableId ->
                    navController.navigate(GuildRoutes.tableDetail(tableId))
                }
            )
        }

        composable(route = GuildRoutes.CREATE_TABLE) {
            CreateTableScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onCreateBlankClick = { tableName ->
                    navController.navigate(GuildRoutes.tableDetail("mock-blank-${tableName.toRouteSuffix()}"))
                },
                onTemplateClick = { templateId, tableName ->
                    navController.navigate(GuildRoutes.tableDetail("mock-$templateId-${tableName.toRouteSuffix()}"))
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

            PlaceholderScreen(
                title = "Tabela",
                description = "TableScreen mockada. tableId recebido: $tableId",
                primaryActionText = "Voltar",
                onPrimaryAction = {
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