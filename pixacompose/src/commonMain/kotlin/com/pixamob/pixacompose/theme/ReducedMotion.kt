package com.pixamob.pixacompose.theme

import androidx.compose.runtime.Composable

/**
 * True while the system asks for less movement: Reduce Motion on iOS, animations turned off on
 * Android. Follows the setting as it changes. Always false on desktop.
 */
@Composable
internal expect fun rememberReducedMotion(): Boolean

/** So stiff that it arrives within a frame, without bounce. */
private val InstantSpring = PixaSpring(dampingRatio = 1f, stiffness = 1_000_000f)

/** These roles with every change taking effect at once. */
internal fun PixaMotion.reduced(): PixaMotion = copy(press = InstantSpring, state = InstantSpring, overlay = InstantSpring)
