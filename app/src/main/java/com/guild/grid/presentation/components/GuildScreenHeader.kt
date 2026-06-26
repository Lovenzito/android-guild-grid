package com.guild.grid.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun GuildScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    onBackClick: (() -> Unit)? = null,
    backText: String = "Voltar",
    action: (@Composable () -> Unit)? = null
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        if (onBackClick != null) {
            GuildSecondaryButton(
                text = backText,
                onClick = onBackClick
            )

            Spacer(modifier = Modifier.height(20.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                GuildScreenTitle(text = title)

                if (description != null) {
                    Spacer(modifier = Modifier.height(8.dp))

                    GuildScreenDescription(text = description)
                }
            }

            if (action != null) {
                Spacer(modifier = Modifier.width(12.dp))

                action()
            }
        }
    }
}