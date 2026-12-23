package com.pixamob.pixacompose.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.primitives.PixaBorder
import com.pixamob.pixacompose.primitives.PixaSurface
import com.pixamob.pixacompose.theme.PixaTheme

/** The outline that keeps a swatch visible on a surface of its own colour. */
private const val SwatchOutlineAlpha = 0.16f

/** The ring's width around the selected swatch. */
private val RingWidth = 2.dp

/**
 * One colour out of a few, as round swatches that wrap to the next row. The selected one has a
 * ring at the edge of its touch area, clear of the colour itself.
 *
 * ```
 * PixaSwatchPicker(labels, selected, { selected = it }, color = { it.color }, label = { it.name })
 * ```
 *
 * @param selected null while nothing is chosen.
 * @param label the colour's name for screen readers; a colour alone says nothing to them.
 * @param touchSize of each swatch; [swatchSize] is the coloured circle in it.
 */
@Composable
public fun <T> PixaSwatchPicker(
    options: List<T>,
    selected: T?,
    onSelect: (T) -> Unit,
    color: (T) -> Color,
    label: @Composable (T) -> String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selectedColor: Color = PixaTheme.colors.foreground,
    touchSize: Dp = 48.dp,
    swatchSize: Dp = 36.dp,
) {
    val gap = PixaTheme.spacing.sm
    FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(gap), verticalArrangement = Arrangement.spacedBy(gap / 2)) {
        options.forEach { option ->
            val on = option == selected
            val name = label(option)
            val ring by animateFloatAsState(if (on) 1f else 0f, PixaTheme.motion.state.spec())
            PixaSurface(
                selected = on,
                onClick = { onSelect(option) },
                modifier = Modifier.size(touchSize).semantics { contentDescription = name },
                enabled = enabled,
                role = Role.RadioButton,
                color = Color.Transparent,
                shape = PixaTheme.shapes.full,
                contentAlignment = Alignment.Center,
            ) {
                PixaSurface(
                    Modifier.size(touchSize - RingWidth).graphicsLayer { alpha = ring.coerceIn(0f, 1f) },
                    color = Color.Transparent,
                    shape = PixaTheme.shapes.full,
                    border = PixaBorder(RingWidth, selectedColor),
                ) {}
                PixaSurface(
                    Modifier.size(swatchSize),
                    color = color(option),
                    shape = PixaTheme.shapes.full,
                    border = PixaBorder(1.dp, PixaTheme.colors.foreground.copy(alpha = SwatchOutlineAlpha)),
                ) {}
            }
        }
    }
}
