package com.pixamob.pixacompose.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import com.pixamob.pixacompose.primitives.PixaIcon
import com.pixamob.pixacompose.primitives.PixaIcons
import com.pixamob.pixacompose.primitives.PixaSurface
import kotlinx.coroutines.launch
import com.pixamob.pixacompose.theme.PixaTheme
import kotlin.math.roundToInt

/** Share of the row's width a swipe must pass to delete it. */
private const val DeleteThreshold = 0.4f

/**
 * A row, such as a set in a workout log, that can be swiped toward the start to delete it and
 * fills with the success colour from the start when [done]. The swipe reveals [deleteIcon] on
 * the destructive colour; past 40% of the width the row slides away and [onSwipeDelete] runs,
 * otherwise it springs back. Screen readers get delete as an action named [deleteLabel].
 * Without [onSwipeDelete] the row does not move.
 */
@Composable
public fun PixaSwipeRow(
    modifier: Modifier = Modifier,
    onSwipeDelete: (() -> Unit)? = null,
    done: Boolean = false,
    deleteLabel: String = "Delete",
    deleteIcon: @Composable () -> Unit = { PixaIcon(PixaIcons.Close, contentDescription = null) },
    content: @Composable RowScope.() -> Unit,
) {
    val colors = PixaTheme.colors
    val spacing = PixaTheme.spacing
    val spec = PixaTheme.motion.state.spec<Float>()
    val shape = PixaTheme.shapes.md
    val scope = rememberCoroutineScope()
    val offset = remember { Animatable(0f) }
    var width by remember { mutableIntStateOf(0) }
    val onDelete by rememberUpdatedState(onSwipeDelete)
    val fill by animateFloatAsState(if (done) 1f else 0f, PixaTheme.motion.state.spec())
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    val swipe = if (onSwipeDelete != null) {
        Modifier
            .draggable(
                state = rememberDraggableState { delta ->
                    scope.launch { offset.snapTo((offset.value + delta).coerceIn(-width.toFloat(), 0f)) }
                },
                orientation = Orientation.Horizontal,
                // Offsets mirror in right-to-left layouts, so the drag must too.
                reverseDirection = rtl,
                onDragStopped = {
                    if (offset.value < -width * DeleteThreshold) {
                        offset.animateTo(-width.toFloat(), spec)
                        onDelete?.invoke()
                        offset.snapTo(0f)
                    } else {
                        offset.animateTo(0f, spec)
                    }
                },
            )
            .semantics { customActions = listOf(CustomAccessibilityAction(deleteLabel) { onDelete?.invoke(); true }) }
    } else {
        Modifier
    }

    Box(modifier.fillMaxWidth().onSizeChanged { width = it.width }.then(swipe)) {
        if (offset.value < 0f) {
            PixaSurface(
                Modifier.matchParentSize(),
                color = colors.destructive,
                contentColor = colors.destructiveForeground,
                shape = shape,
                contentAlignment = Alignment.CenterEnd,
            ) { Box(Modifier.padding(horizontal = spacing.lg)) { deleteIcon() } }
        }
        PixaSurface(
            Modifier.offset { IntOffset(offset.value.roundToInt(), 0) },
            color = colors.card,
            contentColor = colors.cardForeground,
            shape = shape,
        ) {
            if (fill > 0f) {
                Box(Modifier.matchParentSize()) {
                    PixaSurface(
                        Modifier.fillMaxHeight().fillMaxWidth(fill.coerceIn(0f, 1f)),
                        color = tintFill(colors.success),
                        shape = shape,
                    ) {}
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = spacing.md, vertical = spacing.sm),
                horizontalArrangement = Arrangement.spacedBy(spacing.md),
                verticalAlignment = Alignment.CenterVertically,
                content = content,
            )
        }
    }
}
