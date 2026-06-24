package com.guild.grid

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import com.guild.grid.core.theme.GuildGridTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            GuildGridTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    Text(text = "Guild Grid")
                }
            }
        }
    }
}