package com.pixamob.pixacompose.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.primitives.PixaIcon
import com.pixamob.pixacompose.primitives.PixaIcons
import com.pixamob.pixacompose.primitives.PixaSurface
import com.pixamob.pixacompose.primitives.PixaText
import com.pixamob.pixacompose.primitives.ProvideContentStyle
import com.pixamob.pixacompose.theme.PixaTheme

/** The words a [PixaNumberPad] shows or speaks. Pass your own for another language. */
@Immutable
public class PixaNumberPadLabels(
    public val delete: String,
    public val decrease: String,
    public val increase: String,
    public val next: String,
    /** Shown on the decimal key and used in the value. */
    public val decimalSeparator: Char = '.',
) {
    public companion object {
        public val English: PixaNumberPadLabels = PixaNumberPadLabels("Delete", "Decrease", "Increase", "Next")
    }
}

/**
 * A keypad for numbers that stays on screen instead of the system keyboard: digits, a decimal
 * key, delete, and keys that step the value down and up by [step]. Put it at the bottom of the
 * screen; its background reaches under the system navigation area. Show the value in a
 * read-only [PixaInput] so the system keyboard never opens.
 *
 * ```
 * 1 2 3 −
 * 4 5 6 +
 * 7 8 9 ⌫
 * . 0 ★ Next
 * ```
 *
 * @param step what − and + add or take away; null hides them.
 * @param start what − and + count from while the value is empty, such as last time's weight
 * shown as a placeholder; 0 when null.
 * @param min the lowest value the − key goes to.
 * @param customKey content of the key left of Next, e.g. "Same as last set"; [onCustomKey] runs on tap.
 */
@Composable
public fun PixaNumberPad(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    step: Double? = 1.0,
    start: Double? = null,
    min: Double = 0.0,
    decimal: Boolean = true,
    maxLength: Int = 8,
    onNext: (() -> Unit)? = null,
    customKey: (@Composable () -> Unit)? = null,
    onCustomKey: () -> Unit = {},
    labels: PixaNumberPadLabels = PixaNumberPadLabels.English,
) {
    val colors = PixaTheme.colors
    val spacing = PixaTheme.spacing
    val separator = labels.decimalSeparator
    fun type(c: Char) {
        val next = when {
            c == separator -> if (separator in value) value else value.ifEmpty { "0" } + separator
            value == "0" -> c.toString()
            else -> value + c
        }
        if (next.length <= maxLength) onValueChange(next)
    }
    fun stepBy(delta: Double) {
        onValueChange(steppedValue(value, delta, start, min, separator))
    }

    PixaSurface(modifier.fillMaxWidth(), color = colors.muted, contentColor = colors.foreground, shape = RectangleShape) {
        Column(
            Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
                .padding(spacing.sm),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            val digitRows = listOf("123", "456", "789")
            digitRows.forEachIndexed { row, digits ->
                KeyRow {
                    digits.forEach { d -> Key(onClick = { type(d) }) { PixaText(d.toString()) } }
                    when (row) {
                        0 -> if (step != null) Key(onClick = { stepBy(-step) }, action = true) {
                            PixaIcon(PixaIcons.Minus, contentDescription = labels.decrease)
                        } else Spacer(Modifier.weight(1f))
                        1 -> if (step != null) Key(onClick = { stepBy(step) }, action = true) {
                            PixaIcon(PixaIcons.Plus, contentDescription = labels.increase)
                        } else Spacer(Modifier.weight(1f))
                        else -> Key(onClick = { onValueChange(value.dropLast(1)) }, action = true, enabled = value.isNotEmpty()) {
                            PixaIcon(PixaIcons.Backspace, contentDescription = labels.delete)
                        }
                    }
                }
            }
            KeyRow {
                if (decimal) Key(onClick = { type(separator) }) { PixaText(separator.toString()) } else Spacer(Modifier.weight(1f))
                Key(onClick = { type('0') }) { PixaText("0") }
                if (customKey != null) Key(onClick = onCustomKey, action = true, content = customKey) else Spacer(Modifier.weight(1f))
                if (onNext != null) Key(onClick = onNext, primary = true) { PixaText(labels.next) } else Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun KeyRow(content: @Composable RowScope.() -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(PixaTheme.spacing.sm), content = content)
}

@Composable
private fun RowScope.Key(
    onClick: () -> Unit,
    action: Boolean = false,
    primary: Boolean = false,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colors = PixaTheme.colors
    // Action keys differ by their smaller label: a secondary fill can match the pad's own.
    val (fill, ink) = if (primary) colors.primary to colors.primaryForeground else colors.card to colors.cardForeground
    PixaSurface(
        onClick = onClick,
        modifier = Modifier.weight(1f).height(52.dp),
        enabled = enabled,
        role = Role.Button,
        color = fill,
        contentColor = ink,
        shape = PixaTheme.shapes.md,
        border = filledBorder(),
        shadow = PixaTheme.decoration.controlShadow,
        contentAlignment = Alignment.Center,
    ) {
        ProvideContentStyle(ink, if (action || primary) PixaTheme.typography.label else PixaTheme.typography.h3) { content() }
    }
}

/** [value] plus [delta], counted from [start] while [value] is not a number yet, and not under [min]. */
internal fun steppedValue(value: String, delta: Double, start: Double?, min: Double, separator: Char): String {
    val typed = value.replace(separator, '.').toDoubleOrNull()
    val from = typed ?: start ?: 0.0
    val fromDecimals = if (typed != null) decimalsOf(value, separator) else decimalsOf(from.toString(), '.')
    return formatDecimal((from + delta).coerceAtLeast(min), maxOf(fromDecimals, decimalsOf(delta.toString(), '.')), separator)
}

/** Digits after the separator in [text]; 0 when there are none. */
private fun decimalsOf(text: String, separator: Char): Int =
    text.substringAfter(separator, "").trimEnd('0').length.coerceAtMost(6)

/** [value] rounded to [decimals] places, without trailing zeros: 2.5, 10, 0.25. */
internal fun formatDecimal(value: Double, decimals: Int, separator: Char = '.'): String {
    var factor = 1L
    repeat(decimals) { factor *= 10 }
    val negative = value < 0
    val scaled = kotlin.math.round(kotlin.math.abs(value) * factor).toLong()
    val whole = (scaled / factor).toString()
    val fraction = (scaled % factor).toString().padStart(decimals, '0').trimEnd('0')
    val sign = if (negative && scaled != 0L) "-" else ""
    return if (fraction.isEmpty()) sign + whole else "$sign$whole$separator$fraction"
}
