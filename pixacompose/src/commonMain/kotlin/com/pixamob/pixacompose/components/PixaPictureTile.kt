package com.pixamob.pixacompose.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.primitives.PixaIcon
import com.pixamob.pixacompose.primitives.PixaIcons
import com.pixamob.pixacompose.primitives.PixaSurface
import com.pixamob.pixacompose.primitives.ProvideContentStyle
import com.pixamob.pixacompose.theme.PixaTheme

/** Growth of a selected tile's picture: it steps a little closer. */
private const val SelectedPictureScale = 1.09f

/** The room the tick takes at the label's end. */
private val TickRoom = 52.dp

/**
 * One choice shown as a picture on its own coloured tile, for a short visual question. The
 * picture may rise above the tile by [rise], such as a cut-out photo of a person or a product;
 * at the tile's sides and lower corners it is cut. The label sits in a pill at the bottom, and a
 * selected tile gets an outline and a tick. [PixaOptionTile] is the smaller, plainer form.
 *
 * ```
 * PixaPictureTile(selected, onClick, color = option.color, rise = 32.dp, picture = {
 *     Image(option.photo, null, Modifier.align(Alignment.BottomStart).height(180.dp))
 * }) { PixaText(option.name) }
 * ```
 *
 * @param height of the coloured tile. The component is taller by [rise], so a picture is never
 * cut by what stands above it.
 * @param labelColor fill of the label pill; the tick takes the same two colours turned round.
 * @param role [Role.RadioButton] for one choice of many, [Role.Checkbox] when several can be on.
 */
@Composable
public fun PixaPictureTile(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = PixaTheme.colors.accent,
    selectedColor: Color = PixaTheme.colors.foreground,
    labelColor: Color = PixaTheme.colors.card,
    labelContentColor: Color = PixaTheme.colors.cardForeground,
    height: Dp = 170.dp,
    rise: Dp = 0.dp,
    shape: Shape = PixaTheme.shapes.picture,
    role: Role = Role.RadioButton,
    picture: @Composable BoxScope.() -> Unit,
    label: @Composable () -> Unit,
) {
    val spacing = PixaTheme.spacing
    val spec = PixaTheme.motion.state
    val closer by animateFloatAsState(if (selected) SelectedPictureScale else 1f, spec.spec())
    val tick by animateFloatAsState(if (selected) 1f else 0f, spec.spec())
    val outline = if (selected) selectedBorder(selectedColor) else containerBorder()
    PixaSurface(
        selected = selected,
        onClick = onClick,
        modifier = modifier.height(height + rise),
        enabled = enabled,
        role = role,
        color = Color.Transparent,
        shape = RisingShape(shape, rise),
    ) {
        PixaSurface(Modifier.padding(top = rise).fillMaxSize(), color = color, shape = shape, border = outline) {}
        Box(
            // Inside the outline, so a picture standing on the edge does not cover it.
            Modifier.fillMaxSize()
                .padding(start = outline?.width ?: 0.dp, end = outline?.width ?: 0.dp, bottom = outline?.width ?: 0.dp)
                .clip(RisingShape(shape, rise))
                .graphicsLayer { scaleX = closer; scaleY = closer; transformOrigin = TransformOrigin(0.5f, 1f) },
            content = picture,
        )
        PixaSurface(
            Modifier.align(Alignment.BottomStart).padding(start = spacing.md, bottom = spacing.md, end = TickRoom),
            color = labelColor,
            contentColor = labelContentColor,
            shape = PixaTheme.shapes.full,
            border = filledBorder(),
        ) {
            ProvideContentStyle(labelContentColor, PixaTheme.typography.label) {
                Box(Modifier.padding(horizontal = spacing.md, vertical = spacing.sm)) { label() }
            }
        }
        PixaSurface(
            Modifier.align(Alignment.BottomEnd).padding(spacing.md).size(32.dp)
                .graphicsLayer { scaleX = tick; scaleY = tick; alpha = tick.coerceIn(0f, 1f) },
            color = labelContentColor,
            contentColor = labelColor,
            shape = PixaTheme.shapes.full,
            contentAlignment = Alignment.Center,
        ) { PixaIcon(PixaIcons.Check, contentDescription = null, size = 18.dp) }
    }
}

/** [tile] at the bottom, open above its middle, so what rises over the tile is not cut. */
private data class RisingShape(private val tile: Shape, private val rise: Dp) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val up = with(density) { rise.toPx() }.coerceIn(0f, size.height)
        if (up == 0f) return tile.createOutline(size, layoutDirection, density)
        val body = Size(size.width, size.height - up)
        val lower = Path().apply { addOutline(tile.createOutline(body, layoutDirection, density)); translate(Offset(0f, up)) }
        val upper = Path().apply { addRect(Rect(0f, 0f, size.width, up + body.height / 2)) }
        return Outline.Generic(Path().apply { op(upper, lower, PathOperation.Union) })
    }
}
