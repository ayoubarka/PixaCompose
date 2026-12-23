package com.pixamob.pixacompose.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import com.pixamob.pixacompose.primitives.LocalPixaContentColor
import com.pixamob.pixacompose.primitives.LocalPixaTextStyle
import com.pixamob.pixacompose.styles.PixaStyles

private val LocalPixaStyle = staticCompositionLocalOf { PixaStyles.Minimal }
private val LocalIsDark = staticCompositionLocalOf { false }
private val LocalReducedMotion = staticCompositionLocalOf { false }
private val LocalMotion = staticCompositionLocalOf { PixaStyles.Minimal.motion }

/**
 * Gives every component inside its look.
 *
 * @param reducedMotion makes changes take effect at once instead of moving: springs arrive in a
 * frame and skeletons stop pulsing. Follows the system's setting unless passed.
 */
@Composable
public fun PixaTheme(
    style: PixaStyle = PixaStyles.Minimal,
    darkTheme: Boolean = isSystemInDarkTheme(),
    reducedMotion: Boolean = rememberReducedMotion(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) style.darkColors else style.lightColors
    val motion = remember(style, reducedMotion) { if (reducedMotion) style.motion.reduced() else style.motion }
    CompositionLocalProvider(
        LocalPixaStyle provides style,
        LocalIsDark provides darkTheme,
        LocalReducedMotion provides reducedMotion,
        LocalMotion provides motion,
        LocalPixaContentColor provides colors.foreground,
        LocalPixaTextStyle provides style.typography.body,
        content = content,
    )
}

/** Read access to the current style, e.g. `PixaTheme.colors.primary`. */
public object PixaTheme {
    public val style: PixaStyle
        @Composable @ReadOnlyComposable get() = LocalPixaStyle.current

    public val isDark: Boolean
        @Composable @ReadOnlyComposable get() = LocalIsDark.current

    public val colors: PixaColors
        @Composable @ReadOnlyComposable
        get() = if (LocalIsDark.current) LocalPixaStyle.current.darkColors else LocalPixaStyle.current.lightColors

    public val shapes: PixaShapes
        @Composable @ReadOnlyComposable get() = LocalPixaStyle.current.shapes

    public val typography: PixaTypography
        @Composable @ReadOnlyComposable get() = LocalPixaStyle.current.typography

    public val decoration: PixaDecoration
        @Composable @ReadOnlyComposable get() = LocalPixaStyle.current.decoration

    public val spacing: PixaSpacing
        @Composable @ReadOnlyComposable get() = LocalPixaStyle.current.spacing

    /** The style's motion, or its instant form under [reducedMotion]. */
    public val motion: PixaMotion
        @Composable @ReadOnlyComposable get() = LocalMotion.current

    /** True when the user asked for less movement; an app's own animations should then jump. */
    public val reducedMotion: Boolean
        @Composable @ReadOnlyComposable get() = LocalReducedMotion.current
}
