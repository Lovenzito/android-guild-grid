package com.guild.grid.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun GuildTemplateCard(
    title: String,
    description: String,
    columnsPreview: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    disabledMessage: String? = null,
) {
    val contentAlpha = if (enabled) {
        1f
    } else {
        0.58f
    }
    val detailText = "$description · $columnsPreview"
    val accent = remember(title) {
        title.toTemplateCardAccent()
    }
    val containerAlpha = if (enabled) {
        0.14f
    } else {
        0.07f
    }
    val borderAlpha = if (enabled) {
        0.46f
    } else {
        0.22f
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                enabled = enabled,
                onClick = onClick
            ),
        colors = CardDefaults.cardColors(
            containerColor = accent.color.copy(alpha = containerAlpha)
        ),
        border = BorderStroke(
            width = 1.dp,
            color = accent.color.copy(alpha = borderAlpha)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .alpha(contentAlpha),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GuildTemplateCardMarker(
                accent = accent
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    modifier = Modifier.padding(top = 2.dp),
                    text = if ((!enabled) && (disabledMessage != null)) {
                        disabledMessage
                    } else {
                        detailText
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun GuildTemplateCardMarker(
    accent: TemplateCardAccent
) {
    Surface(
        modifier = Modifier.size(40.dp),
        color = accent.color.copy(alpha = 0.24f),
        shape = MaterialTheme.shapes.medium
    ) {
        Box(
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = accent.symbol,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = accent.color,
                maxLines = 1
            )
        }
    }
}

private data class TemplateCardAccent(
    val symbol: String,
    val color: Color
)

private fun String.toTemplateCardAccent(): TemplateCardAccent {
    val normalizedTitle = lowercase()

    return when {
        "nota" in normalizedTitle -> {
            TemplateCardAccent(
                symbol = "N",
                color = Color(0xFFEAB308)
            )
        }
        "checklist" in normalizedTitle -> {
            TemplateCardAccent(
                symbol = "C",
                color = Color(0xFF22C55E)
            )
        }
        "compra" in normalizedTitle -> {
            TemplateCardAccent(
                symbol = "M",
                color = Color(0xFFA855F7)
            )
        }
        "invent" in normalizedTitle -> {
            TemplateCardAccent(
                symbol = "I",
                color = Color(0xFF38BDF8)
            )
        }
        "finan" in normalizedTitle -> {
            TemplateCardAccent(
                symbol = "\$",
                color = Color(0xFF14B8A6)
            )
        }
        "estoque" in normalizedTitle -> {
            TemplateCardAccent(
                symbol = "E",
                color = Color(0xFFF97316)
            )
        }
        else -> {
            TemplateCardAccent(
                symbol = "T",
                color = Color(0xFF3B82F6)
            )
        }
    }
}
