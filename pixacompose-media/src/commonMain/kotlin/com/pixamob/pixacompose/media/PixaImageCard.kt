package com.pixamob.pixacompose.media

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import com.pixamob.pixacompose.components.PixaCard
import com.pixamob.pixacompose.theme.PixaTheme

/** Where the scrim starts to darken, as a share of the card's height from the top. */
private const val ScrimStart = 0.35f

/** Strength of the default scrim at the bottom of the card. */
private const val ScrimAlpha = 0.92f

/**
 * A [PixaCard] filled with a photo, a gradient [scrim] over it and [overlay] on top, for a hero
 * card with a badge, a title and an action at the bottom. [placeholder] shows behind the photo
 * while it loads, if it fails and when [model] is null, e.g. a gradient with an icon.
 *
 * By default the scrim fades into the background colour and the overlay is drawn in the
 * foreground colour, so text stays readable in both themes; for white text on a dark scrim,
 * pass both. Give the card a height or an aspect ratio.
 */
@Composable
public fun PixaImageCard(
    model: Any?,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    onClick: (() -> Unit)? = null,
    scrim: Brush = defaultScrim(),
    contentColor: Color = PixaTheme.colors.foreground,
    contentPadding: PaddingValues = PaddingValues(PixaTheme.spacing.lg),
    placeholder: @Composable BoxScope.() -> Unit = {},
    overlay: @Composable BoxScope.() -> Unit,
) {
    PixaCard(
        modifier = modifier,
        color = PixaTheme.colors.muted,
        contentColor = contentColor,
        contentPadding = PaddingValues(),
        onClick = onClick,
    ) {
        Box(Modifier.fillMaxSize()) {
            placeholder()
            if (model != null) {
                PixaImage(
                    model,
                    contentDescription = contentDescription,
                    modifier = Modifier.matchParentSize(),
                    shape = RectangleShape,
                    // The card's own placeholder shows through while loading and on failure.
                    placeholder = {},
                    error = {},
                )
            }
            Box(Modifier.matchParentSize().background(scrim))
            Box(Modifier.matchParentSize().padding(contentPadding), content = overlay)
        }
    }
}

@Composable
private fun defaultScrim(): Brush = Brush.verticalGradient(
    ScrimStart to Color.Transparent,
    1f to PixaTheme.colors.background.copy(alpha = ScrimAlpha),
)
