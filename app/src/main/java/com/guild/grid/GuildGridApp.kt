package com.guild.grid

import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.guild.grid.core.navigation.GuildNavGraph

@Composable
fun GuildGridApp() {
    val navController = rememberNavController()

    GuildNavGraph(
        navController = navController,
        modifier = Modifier.safeDrawingPadding()
    )
}