package com.pixamob.pixacompose.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.primitives.PixaIcon
import com.pixamob.pixacompose.primitives.PixaSurface
import com.pixamob.pixacompose.primitives.PixaText
import com.pixamob.pixacompose.theme.PixaTheme
import com.pixamob.pixacompose.theme.pixaContentOn
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * One action a [PixaSwipeActions] row reveals: its [icon] over its [label], in [color] (the
 * destructive colour on the start side and the primary colour on the end side by default).
 */
@Stable
public class PixaSwipeAction(
    public val icon: ImageVector,
    public val label: String,
    public val color: Color = Color.Unspecified,
    public val onClick: () -> Unit,
)

/**
 * The rows of one list that reveal swipe actions: at most one is open at a time. Put
 * [Modifier.pixaSwipeGroup] on the list's scrolling container, so a scroll or a tap outside the
 * open row closes it.
 */
@Stable
public class PixaSwipeGroup {
    internal var open: Any? by mutableStateOf(null)
    internal var openBounds: Rect? = null

    /** Closes the open row, if any. */
    public fun close() {
        open = null
        openBounds = null
    }
}

@Composable
public fun rememberPixaSwipeGroup(): PixaSwipeGroup = remember { PixaSwipeGroup() }

/** Closes [group]'s open row when this container scrolls or is touched outside that row. */
public fun Modifier.pixaSwipeGroup(group: PixaSwipeGroup): Modifier {
    val closeOnScroll = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            if (group.open != null && abs(available.y) > 0.5f) group.close()
            return Offset.Zero
        }
    }
    var coordinates: LayoutCoordinates? = null
    return this
        .nestedScroll(closeOnScroll)
        .onGloballyPositioned { coordinates = it }
        .pointerInput(group) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                val bounds = group.openBounds ?: return@awaitEachGesture
                val at = coordinates?.takeIf { it.isAttached }?.localToWindow(down.position) ?: return@awaitEachGesture
                if (!bounds.contains(at)) group.close()
            }
        }
}

/** How revealed actions look: [Ghost] is the icon and label in the action's colour on the row's own fill; [Filled] fills each action's slot with its colour. */
public enum class PixaSwipeActionStyle { Ghost, Filled }

/**
 * A list row that slides sideways to reveal actions on each side. Swiping toward the end
 * reveals [start], the place for a destructive action such as delete: on the left in
 * left-to-right layouts, away from a right thumb. Swiping toward the start reveals [end], for
 * positive ones such as edit or done. A swipe only reveals; an action runs when it is tapped,
 * and the row then closes. Screen readers get every action as a custom action, so they need no
 * swipe. With no action the row does not move. Every action takes [actionWidth] (a 48 dp
 * button and its spacing by default) and shows its icon only, its label going to screen readers,
 * unless [showLabels]. The row is at least [minHeight] tall, its content centred, so it is easy
 * to catch with a thumb.
 *
 * @param color the row's own fill, which covers the actions while it is closed.
 * @param group the list's [PixaSwipeGroup], so opening this row closes any other; [key] names
 * this row in it.
 */
@Composable
public fun PixaSwipeActions(
    modifier: Modifier = Modifier,
    start: List<PixaSwipeAction> = emptyList(),
    end: List<PixaSwipeAction> = emptyList(),
    group: PixaSwipeGroup? = null,
    key: Any? = null,
    color: Color = PixaTheme.colors.card,
    shape: Shape = PixaTheme.shapes.md,
    actionWidth: Dp = DefaultActionWidth,
    minHeight: Dp = DefaultMinHeight,
    style: PixaSwipeActionStyle = PixaSwipeActionStyle.Ghost,
    showLabels: Boolean = false,
    content: @Composable () -> Unit,
) {
    val spec = PixaTheme.motion.state.spec<Float>()
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val one = with(LocalDensity.current) { actionWidth.toPx() }
    val fling = with(LocalDensity.current) { FlingVelocity.toPx() }
    val offset = remember { Animatable(0f) }
    val id = key ?: remember { Any() }
    // Positive offsets move the row toward the end and show [start].
    val min = -one * end.size
    val max = one * start.size
    var passed by remember { mutableStateOf(false) }
    var bounds by remember { mutableStateOf<Rect?>(null) }
    val startAction by rememberUpdatedState(start)
    val endAction by rememberUpdatedState(end)

    // Another row opened, or the group closed this one.
    LaunchedEffect(group?.open) {
        if (group != null && group.open != id && offset.value != 0f) offset.animateTo(0f, spec)
    }

    fun settle(target: Float) {
        scope.launch {
            offset.animateTo(target, spec)
        }
        if (group != null) {
            if (target != 0f) {
                group.open = id
                group.openBounds = bounds
            } else if (group.open == id) group.close()
        }
    }

    fun run(action: PixaSwipeAction) {
        settle(0f)
        action.onClick()
    }

    val movable = start.isNotEmpty() || end.isNotEmpty()
    val drag = if (movable) {
        Modifier.draggable(
            state = rememberDraggableState { delta ->
                val next = (offset.value + delta).coerceIn(min, max)
                val over = abs(next) >= one / 2
                if (over != passed) {
                    passed = over
                    if (over) haptics.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                }
                scope.launch { offset.snapTo(next) }
            },
            orientation = Orientation.Horizontal,
            // Offsets mirror in right-to-left layouts, so the drag must too.
            reverseDirection = rtl,
            onDragStarted = { if (group != null && group.open != id) group.close() },
            onDragStopped = { velocity ->
                val v = if (rtl) -velocity else velocity
                val target = when {
                    v > fling && offset.value >= 0f -> max
                    v < -fling && offset.value <= 0f -> min
                    abs(offset.value) >= one / 2 -> if (offset.value > 0f) max else min
                    else -> 0f
                }
                passed = false
                settle(target)
            },
        ).semantics {
            customActions = (startAction + endAction).map { a -> CustomAccessibilityAction(a.label) { run(a); true } }
        }
    } else {
        Modifier
    }

    Box(
        modifier
            .fillMaxWidth()
            .onGloballyPositioned { c ->
                bounds = c.boundsInWindow()
                if (group != null && group.open == id) group.openBounds = bounds
            }
            .then(drag),
    ) {
        if (offset.value > 0f) {
            ActionRow(start, PixaTheme.colors.destructive, style, showLabels, color, shape, actionWidth, Alignment.CenterStart, ::run)
        }
        if (offset.value < 0f) {
            ActionRow(end, PixaTheme.colors.primary, style, showLabels, color, shape, actionWidth, Alignment.CenterEnd, ::run)
        }
        PixaSurface(Modifier.offset { IntOffset(offset.value.roundToInt(), 0) }, color = color, shape = shape) {
            Box(Modifier.fillMaxWidth().heightIn(min = minHeight), contentAlignment = Alignment.CenterStart) { content() }
            // A tap on an open row closes it rather than reaching what is in it.
            if (offset.value != 0f) {
                Box(Modifier.matchParentSize().pointerInput(Unit) { detectTapGestures { settle(0f) } })
            }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.BoxScope.ActionRow(
    actions: List<PixaSwipeAction>,
    fallback: Color,
    style: PixaSwipeActionStyle,
    showLabels: Boolean,
    rowColor: Color,
    shape: Shape,
    width: Dp,
    alignment: Alignment,
    onClick: (PixaSwipeAction) -> Unit,
) {
    Box(Modifier.matchParentSize(), contentAlignment = alignment) {
        Row(Modifier.fillMaxHeight()) {
            actions.forEach { action ->
                val tint = if (action.color.isSpecified) action.color else fallback
                val filled = style == PixaSwipeActionStyle.Filled
                PixaSurface(
                    onClick = { onClick(action) },
                    // Ghost: a touch target of [width] square at most, centred in the row's height.
                    modifier = if (filled) Modifier.width(width).fillMaxHeight() else Modifier.align(Alignment.CenterVertically).size(width).padding(PixaTheme.spacing.xs),
                    color = if (filled) tint else rowColor,
                    contentColor = if (filled) tint.pixaContentOn() else tint,
                    shape = shape,
                    role = Role.Button,
                ) {
                    // The icon alone unless [showLabels] and the row has room; the label stays for screen readers.
                    BoxWithConstraints(Modifier.fillMaxWidth().fillMaxHeight(), contentAlignment = Alignment.Center) {
                        if (!showLabels || maxHeight < LabelledHeight) {
                            PixaIcon(action.icon, contentDescription = action.label, size = IconSize)
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(PixaTheme.spacing.xs, Alignment.CenterVertically),
                            ) {
                                PixaIcon(action.icon, contentDescription = null, size = IconSize)
                                PixaText(action.label, style = PixaTheme.typography.caption, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}

private val DefaultActionWidth: Dp = 56.dp
private val DefaultMinHeight: Dp = 64.dp
private val LabelledHeight: Dp = 48.dp
private val IconSize: Dp = 22.dp
/** Per second: a flick this fast opens the row however short it was. */
private val FlingVelocity: Dp = 1200.dp
