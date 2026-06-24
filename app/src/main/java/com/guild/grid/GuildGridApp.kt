package com.guild.grid

import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import com.guild.grid.core.navigation.GuildNavGraph

@Composable
fun GuildGridApp() {
    val navController = rememberNavController()

    GuildNavGraph(
        navController = navController
    )
}