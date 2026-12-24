package com.pixamob.pixacompose.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

public enum class PixaToastVariant { Default, Success, Destructive }

/** Screen edge the toasts come from. The newest toast is the one nearest that edge. */
public enum class PixaToastPosition { Top, Bottom }

@Stable
public class PixaToastData internal constructor(
    internal val id: Long,
    public val title: String,
    public val description: String?,
    public val variant: PixaToastVariant,
    public val durationMillis: Long,
) {
    /**
     * Kept with the toast, so it neither restarts its countdown nor animates in again when it
     * moves to another layer.
     */
    internal var remainingMillis: Float by mutableFloatStateOf(durationMillis.toFloat())

    /** 0 off screen, 1 in place. The toasts behind move back by as much as this one is in. */
    internal val presence = Animatable(0f)
    internal var leaving: Boolean by mutableStateOf(false)

    internal val timed: Boolean get() = durationMillis != Long.MAX_VALUE
}

/**
 * Stack of short messages. Create one with [rememberPixaToastState], place a single [PixaToastHost]
 * at the root of the screen, and call [show] from anywhere that holds the state.
 */
@Stable
public class PixaToastState {
    internal val toasts = mutableStateListOf<PixaToastData>()
    private var nextId = 0L

    /**
     * Adds a toast in front of the others. Three show at once; older ones wait behind them with
     * their countdown stopped, and come back when there is room.
     *
     * @param durationMillis how long it stays, shown by a bar that runs out. `Long.MAX_VALUE`
     * keeps it, without a bar.
     */
    public fun show(
        title: String,
        description: String? = null,
        variant: PixaToastVariant = PixaToastVariant.Default,
        durationMillis: Long = 4000,
    ) {
        toasts += PixaToastData(nextId++, title, description, variant, durationMillis)
    }

    internal fun remove(toast: PixaToastData) {
        toasts.remove(toast)
    }
}

@Composable
public fun rememberPixaToastState(): PixaToastState = remember { PixaToastState() }

/**
 * Draws the toasts of [state] as a stack: the newest in front, the older ones peeking out behind
 * it. Touching the stack, or pointing at it with a mouse, fans it out and stops every countdown;
 * they go on from where they were afterwards.
 *
 * Align it yourself in the root layout to match [position], for example
 * `Modifier.align(Alignment.TopCenter)` inside a `Box` for [PixaToastPosition.Top].
 * While a [PixaSheet] or [PixaDialog] is open the toasts move into it, so they show above its
 * dimmed backdrop.
 *
 * @param offset extra distance from that edge, for example the height of a top bar the toasts
 * should not cover.
 */
@Composable
public fun PixaToastHost(
    state: PixaToastState,
    modifier: Modifier = Modifier,
    position: PixaToastPosition = PixaToastPosition.Bottom,
    offset: Dp = 0.dp,
) {
    val host = remember(state, position, offset) { ToastLayer.Host(state, position, offset) }
    DisposableEffect(host) {
        ToastLayer.host = host
        onDispose { if (ToastLayer.host === host) ToastLayer.host = null }
    }
    if (ToastLayer.modals.isEmpty()) ToastStack(host, modifier)
}

/**
 * Where toasts are drawn: by the app's [PixaToastHost], or by the topmost open modal, whose
 * window would otherwise cover them.
 */
internal object ToastLayer {
    class Host(val state: PixaToastState, val position: PixaToastPosition, val offset: Dp)

    var host: Host? by mutableStateOf(null)

    /** Open modals, the topmost last. */
    val modals = mutableStateListOf<Any>()
}

/** Draws the app's toasts inside a modal while it is the topmost one. Call it in the modal's full-screen box. */
@Composable
internal fun BoxScope.ModalToasts() {
    val token = remember { Any() }
    DisposableEffect(token) {
        ToastLayer.modals += token
        onDispose { ToastLayer.modals -= token }
    }
    val host = ToastLayer.host ?: return
    if (ToastLayer.modals.lastOrNull() !== token) return
    val alignment = if (host.position == PixaToastPosition.Top) Alignment.TopCenter else Alignment.BottomCenter
    ToastStack(host, Modifier.align(alignment).safeDrawingPadding())
}
