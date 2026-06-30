package com.guild.grid.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun GuildTableCard(
    name: String,
    templateLabel: String,
    summary: String,
    updatedLabel: String,
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onFavoriteClick: (() -> Unit)? = null,
    onDuplicateClick: (() -> Unit)? = null,
    onMoveToTrashClick: (() -> Unit)? = null
) {
    var isMenuExpanded by remember {
        mutableStateOf(false)
    }
    val hasMoreActions = onDuplicateClick != null || onMoveToTrashClick != null
    val accent = remember(templateLabel) {
        templateLabel.toTableCardAccent()
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = accent.color.copy(alpha = 0.10f)
        ),
        border = BorderStroke(
            width = 1.dp,
            color = accent.color.copy(alpha = 0.38f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                GuildTableCardMarker(
                    accent = accent
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp, end = 8.dp),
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
                        text = summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(0.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onFavoriteClick != null) {
                        IconButton(
                            modifier = Modifier.size(40.dp),
                            onClick = onFavoriteClick
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = if (isFavorite) {
                                    "Remover dos favoritos"
                                } else {
                                    "Adicionar aos favoritos"
                                },
                                tint = if (isFavorite) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }

                    if (hasMoreActions) {
                        Box {
                            IconButton(
                                modifier = Modifier.size(40.dp),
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
                                if (onDuplicateClick != null) {
                                    DropdownMenuItem(
                                        text = {
                                            Text(text = "Duplicar")
                                        },
                                        onClick = {
                                            isMenuExpanded = false
                                            onDuplicateClick()
                                        }
                                    )
                                }

                                if (onMoveToTrashClick != null) {
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = "Mover para lixeira",
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        },
                                        onClick = {
                                            isMenuExpanded = false
                                            onMoveToTrashClick()
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 56.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = accent.color.copy(alpha = 0.18f),
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        modifier = Modifier.padding(
                            horizontal = 8.dp,
                            vertical = 3.dp
                        ),
                        text = templateLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent.color,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .weight(1f),
                    text = updatedLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun GuildTableCardMarker(
    accent: TableCardAccent
) {
    Surface(
        modifier = Modifier.size(44.dp),
        color = accent.color.copy(alpha = 0.28f),
        shape = MaterialTheme.shapes.medium
    ) {
        Box(
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = accent.symbol,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accent.color,
                maxLines = 1
            )
        }
    }
}

private data class TableCardAccent(
    val symbol: String,
    val color: Color
)

private fun String.toTableCardAccent(): TableCardAccent {
    return when (lowercase()) {
        "nota" -> {
            TableCardAccent(
                symbol = "N",
                color = Color(0xFFEAB308)
            )
        }
        "checklist" -> {
            TableCardAccent(
                symbol = "C",
                color = Color(0xFF22C55E)
            )
        }
        "compras" -> {
            TableCardAccent(
                symbol = "M",
                color = Color(0xFFA855F7)
            )
        }
        "inventário", "estoque" -> {
            TableCardAccent(
                symbol = "I",
                color = Color(0xFF38BDF8)
            )
        }
        "finanças" -> {
            TableCardAccent(
                symbol = "\$",
                color = Color(0xFF14B8A6)
            )
        }
        else -> {
            TableCardAccent(
                symbol = "T",
                color = Color(0xFF3B82F6)
            )
        }
    }
}
