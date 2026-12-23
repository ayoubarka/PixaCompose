package com.pixamob.pixacompose.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.primitives.Modal
import com.pixamob.pixacompose.primitives.PixaSurface
import com.pixamob.pixacompose.theme.PixaTheme
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * The panel extends this far below the screen edge. It hides the bottom corners, border and
 * shadow whatever the style's shape is, and covers the gap when a bouncy style overshoots.
 */
private val Overhang = 48.dp

/** Downward speed, in pixels per second, that dismisses the sheet however far it has moved. */
private const val FlingDismissVelocity = 1800f

/**
 * A modal panel that slides up from the bottom edge. Drive it with [visible], like [PixaDialog].
 *
 * The panel keeps its content above the gesture bar and rides up with the keyboard, so a form
 * inside keeps its fields and buttons in view. Closing it also closes the keyboard.
 */
@Composable
public fun PixaSheet(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val spec = PixaTheme.motion.overlay
    val spacing = PixaTheme.spacing
    // Dragging down moves the panel with the finger; past a third of its height, or with a
    // fling, it dismisses. Otherwise it settles back.
    val drag = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    var height by remember { mutableIntStateOf(0) }
    LaunchedEffect(visible) { if (visible) drag.snapTo(0f) }
    val overhangPx = with(LocalDensity.current) { Overhang.roundToPx() }
    val topInset = WindowInsets.safeDrawing.only(WindowInsetsSides.Top)
    Modal(
        visible = visible,
        onDismissRequest = onDismissRequest,
        contentAlignment = Alignment.BottomCenter,
        // The panel's layout height leaves out the overhang, so the slide adds it to travel the whole panel.
        enter = slideInVertically(spec.spec(IntOffset.VisibilityThreshold)) { it + overhangPx },
        // The window and its backdrop stay until the slide ends, so it ends as soon as the panel
        // is out of sight: within the overhang of the end it is below the screen edge. Settling
        // to Compose's default hundredth of a pixel kept them up for most of a second more.
        exit = slideOutVertically(spec.exitSpec(IntOffset(0, overhangPx))) { it + overhangPx },
        edgeToEdge = true,
    ) {
        val focus = LocalFocusManager.current
        LaunchedEffect(visible) { if (!visible) focus.clearFocus() }
        PixaSurface(
            modifier = modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                // The overhang hangs below the screen edge without counting in the layout. An
                // offset would leave the layout box, and with it the modal's tap-swallowing area,
                // an overhang above the visible panel, so taps just above the sheet did not dismiss.
                // Never taller than the space under the status bar. A height cap, not top padding:
                // padding would also widen the tap-swallowing area above the panel.
                .layout { measurable, constraints ->
                    val maxHeight = if (constraints.hasBoundedHeight) {
                        (constraints.maxHeight - topInset.getTop(this) + overhangPx).coerceIn(0, constraints.maxHeight + overhangPx)
                    } else constraints.maxHeight
                    val placeable = measurable.measure(constraints.copy(minHeight = 0, maxHeight = maxHeight))
                    layout(placeable.width, (placeable.height - overhangPx).coerceAtLeast(0)) { placeable.place(0, 0) }
                }
                .offset { IntOffset(0, drag.value.roundToInt()) }
                .onSizeChanged { height = it.height }
                .draggable(
                    orientation = Orientation.Vertical,
                    state = rememberDraggableState { delta ->
                        scope.launch { drag.snapTo((drag.value + delta).coerceAtLeast(0f)) }
                    },
                    onDragStopped = { velocity ->
                        if (drag.value > height / 3f || velocity > FlingDismissVelocity) {
                            onDismissRequest()
                        } else {
                            drag.animateTo(0f, spec.spec())
                        }
                    },
                ),
            shape = PixaTheme.shapes.panel,
            border = outlinedBorder(),
            shadow = PixaTheme.decoration.containerShadow,
        ) {
            Column(
                modifier = Modifier
                    // The keyboard's inset includes the gesture bar while it is open.
                    .windowInsetsPadding(
                        WindowInsets.ime
                            .union(WindowInsets.navigationBars)
                            .union(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
                    )
                    .padding(start = spacing.xl, end = spacing.xl, top = spacing.md, bottom = spacing.xl + Overhang),
                verticalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                Box(
                    Modifier
                        .align(Alignment.CenterHorizontally)
                        .size(width = 40.dp, height = 4.dp)
                        .background(PixaTheme.colors.border, PixaTheme.shapes.full),
                )
                content()
            }
        }
    }
}
