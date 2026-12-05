package com.pixamob.pixacompose.showcase

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.pixamob.pixacompose.components.PixaBentoGrid
import com.pixamob.pixacompose.components.PixaCard
import com.pixamob.pixacompose.components.PixaStatTile
import com.pixamob.pixacompose.components.PixaStatTileSize
import com.pixamob.pixacompose.primitives.PixaIcon
import com.pixamob.pixacompose.primitives.PixaIcons
import com.pixamob.pixacompose.primitives.PixaText
import com.pixamob.pixacompose.theme.PixaTheme

/** A bento dashboard: a grid of cards and stat tiles of mixed sizes. */
@Composable
fun BentoSection() {
    val colors = PixaTheme.colors
    PixaText("Bento grid", style = PixaTheme.typography.h3)
    var taps by remember { mutableIntStateOf(0) }
    PixaBentoGrid(Modifier.fillMaxWidth()) {
        tile(span = 2) {
            PixaCard(onClick = { taps++ }) {
                PixaText("Tappable card", style = PixaTheme.typography.h3)
                PixaText("Tapped $taps times.", style = PixaTheme.typography.bodySmall, color = colors.mutedForeground)
            }
        }
        // A tall tile beside two stacked ones.
        tile(rowSpan = 2) {
            PixaStatTile(
                label = { PixaText("Streak") },
                value = { PixaText("12") },
                unit = { PixaText("days") },
                icon = { PixaIcon(PixaIcons.Check, contentDescription = null) },
                caption = { PixaText("Best: 21 days") },
                color = colors.primary,
                contentColor = colors.primaryForeground,
                size = PixaStatTileSize.Lg,
            )
        }
        tile {
            PixaStatTile(label = { PixaText("Volume") }, value = { PixaText("12 450") }, unit = { PixaText("kg") })
        }
        tile {
            PixaStatTile(
                label = { PixaText("Workouts") },
                value = { PixaText("4") },
                caption = { PixaText("This week") },
                onClick = {},
            )
        }
        tile {
            PixaStatTile(label = { PixaText("Minutes") }, value = { PixaText("186") }, unit = { PixaText("min") })
        }
        tile {
            PixaStatTile(
                label = { PixaText("Sleep") },
                value = { PixaText("7h 20m") },
                color = colors.secondary,
                contentColor = colors.secondaryForeground,
            )
        }
    }

    PixaText("Three columns", style = PixaTheme.typography.h3)
    PixaBentoGrid(Modifier.fillMaxWidth(), columns = 3) {
        tile(span = 2, rowSpan = 2) { PixaCard(color = colors.muted) { PixaText("2 × 2") } }
        repeat(4) { index -> tile { PixaCard { PixaText("${index + 1}") } } }
    }
}
