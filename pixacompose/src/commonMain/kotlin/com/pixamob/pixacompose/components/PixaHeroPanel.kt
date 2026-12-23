package com.pixamob.pixacompose.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.primitives.PixaBorder
import com.pixamob.pixacompose.primitives.PixaSurface
import com.pixamob.pixacompose.theme.PixaTheme
import com.pixamob.pixacompose.theme.pixaContentOn

/**
 * The large coloured panel a page opens with: a big word, a picture in front of it, a header on
 * top, and a card that hangs over the lower edge. Every part is a slot and only [content] is
 * needed. Set its place on the page (side gaps, a gap under the status bar) with [modifier].
 *
 * ```
 * PixaHeroPanel(height = 320.dp, color = item.color, card = { SummaryCard(item) }) {
 *     PixaDisplayText(item.name, Modifier.align(Alignment.TopCenter), maxSize = 140.dp)
 *     Image(item.picture, null, Modifier.align(Alignment.BottomCenter))
 * }
 * ```
 *
 * @param height the coloured panel's height. The whole is taller by what hangs of the [card],
 * which takes the height its text needs.
 * @param header drawn over [content], for a title and buttons.
 * @param card hangs over the lower edge, [cardOverlap] of it on the panel.
 * @param cardInset the card's gap to the panel's sides.
 * @param content drawn back to front and cut at the panel's rounded edge.
 */
@Composable
public fun PixaHeroPanel(
    height: Dp,
    modifier: Modifier = Modifier,
    color: Color = PixaTheme.colors.accent,
    contentColor: Color = color.pixaContentOn(),
    shape: Shape = PixaTheme.shapes.panel,
    border: PixaBorder? = filledBorder(),
    header: @Composable BoxScope.() -> Unit = {},
    card: (@Composable () -> Unit)? = null,
    cardOverlap: Dp = 38.dp,
    cardInset: Dp = PixaTheme.spacing.lg,
    cardAlignment: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable BoxScope.() -> Unit,
) {
    Layout(
        contents = listOf(
            {
                PixaSurface(color = color, contentColor = contentColor, shape = shape, border = border) {
                    Box(Modifier.fillMaxSize(), content = content)
                    Box(Modifier.fillMaxSize(), content = header)
                }
            },
            { card?.invoke() },
        ),
        modifier = modifier,
    ) { (panels, cards), constraints ->
        val width = constraints.maxWidth
        val panelHeight = height.roundToPx()
        val inset = cardInset.roundToPx()
        val room = (width - inset * 2).coerceAtLeast(0)
        val panel = panels.map { it.measure(Constraints.fixed(width, panelHeight)) }
        val hanging = cards.map { it.measure(Constraints(maxWidth = room)) }
        val top = panelHeight - cardOverlap.roundToPx()
        layout(width, maxOf(panelHeight, top + (hanging.maxOfOrNull { it.height } ?: 0))) {
            panel.forEach { it.place(0, 0) }
            hanging.forEach { it.place(inset + cardAlignment.align(it.width, room, layoutDirection), top) }
        }
    }
}
