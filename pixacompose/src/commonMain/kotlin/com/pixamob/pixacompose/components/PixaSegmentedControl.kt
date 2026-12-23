package com.pixamob.pixacompose.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.primitives.PixaSurface
import com.pixamob.pixacompose.primitives.ProvideContentStyle
import com.pixamob.pixacompose.theme.PixaTheme

/**
 * Two to four values in one track, one picked: a unit, a filter, an order. The segments are
 * equally wide and a thumb slides to the picked one. It is as wide as its longest label needs;
 * `Modifier.fillMaxWidth()` stretches it. It holds a value; [PixaTabs] switches pages.
 *
 * ```
 * PixaSegmentedControl(listOf("kg", "lb"), unit, { unit = it }) { PixaText(it) }
 * ```
 *
 * @param color fill of the track.
 * @param selectedColor fill of the thumb.
 * @param minHeight height of a segment; also its touch target.
 * @param segmentPadding room at each side of what a segment shows; less of it leaves more for long words.
 * @param segment what an option shows, a text or an icon.
 */
@Composable
public fun <T> PixaSegmentedControl(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = PixaTheme.colors.muted,
    contentColor: Color = PixaTheme.colors.mutedForeground,
    selectedColor: Color = PixaTheme.colors.card,
    selectedContentColor: Color = PixaTheme.colors.cardForeground,
    minHeight: Dp = 48.dp,
    segmentPadding: Dp = PixaTheme.spacing.lg,
    segment: @Composable RowScope.(option: T) -> Unit,
) {
    if (options.isEmpty()) return
    val shape = PixaTheme.shapes.segment
    val index = options.indexOf(selected)
    val place by animateFloatAsState(index.coerceAtLeast(0).toFloat(), PixaTheme.motion.state.spec())
    val towardEnd = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1 else 1
    // Intrinsic width: wraps the longest label by default, yet any width from the caller wins.
    Box(modifier.width(IntrinsicSize.Max)) {
        PixaSurface(Modifier.fillMaxWidth(), color = color, contentColor = contentColor, shape = PixaTheme.shapes.segmented, border = filledBorder()) {
            Box(Modifier.fillMaxWidth().padding(PixaTheme.spacing.xs)) {
                if (index >= 0) {
                    Box(Modifier.matchParentSize()) {
                        PixaSurface(
                            Modifier.fillMaxHeight().fillMaxWidth(1f / options.size).graphicsLayer { translationX = size.width * place * towardEnd },
                            color = selectedColor,
                            shape = shape,
                            border = filledBorder(),
                        ) {}
                    }
                }
                Row(Modifier.fillMaxWidth().selectableGroup()) {
                    options.forEach { option ->
                        val ink = if (option == selected) selectedContentColor else contentColor
                        PixaSurface(
                            selected = option == selected,
                            onClick = { onSelect(option) },
                            modifier = Modifier.weight(1f).defaultMinSize(minWidth = 64.dp, minHeight = minHeight),
                            enabled = enabled,
                            role = Role.RadioButton,
                            color = Color.Transparent,
                            contentColor = ink,
                            shape = shape,
                            contentAlignment = Alignment.Center,
                        ) {
                            ProvideContentStyle(ink, PixaTheme.typography.label) {
                                Row(Modifier.padding(horizontal = segmentPadding), verticalAlignment = Alignment.CenterVertically) { segment(option) }
                            }
                        }
                    }
                }
            }
        }
    }
}
