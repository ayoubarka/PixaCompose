package com.pixamob.pixacompose.components

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.pixamob.pixacompose.primitives.PixaText
import com.pixamob.pixacompose.theme.PixaTheme

/** Shrinks a hair past the exact fit, so rounding never cuts the last letter. */
private const val DisplayFitMargin = 0.98f

/**
 * One very large word or number on one line: [maxSize] tall, or as much smaller as it needs to
 * fit the width, down to [minSize], where it is cut with an ellipsis. It is a picture made of
 * letters, so it does not grow with the reader's font size; say the same in normal text nearby,
 * or pass a [contentDescription] when it is the only place a value is shown.
 *
 * ```
 * PixaDisplayText("12.4", maxSize = 128.dp, contentDescription = "12.4 kilograms")
 * ```
 *
 * @param style family and weight; its size and letter spacing are replaced.
 * @param tracking letter spacing as a share of the size. Joined scripts (Arabic, Devanagari)
 * always keep theirs, since they fall apart when letters are moved together.
 * @param contentDescription null when it repeats something: screen readers then skip it.
 */
@Composable
public fun PixaDisplayText(
    text: String,
    modifier: Modifier = Modifier,
    maxSize: Dp = 96.dp,
    minSize: Dp = 24.dp,
    style: TextStyle = PixaTheme.typography.h1,
    color: Color = Color.Unspecified,
    alignment: Alignment = Alignment.CenterStart,
    tracking: Float = -0.05f,
    contentDescription: String? = null,
) {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val spoken = Modifier.clearAndSetSemantics { if (contentDescription != null) this.contentDescription = contentDescription }
    BoxWithConstraints(modifier.fillMaxWidth().then(spoken), contentAlignment = alignment) {
        val full = with(density) {
            style.copy(fontSize = maxSize.toSp(), lineHeight = 1.1.em, letterSpacing = if (text.any(::isJoined)) 0.em else tracking.em)
        }
        val wide = measurer.measure(text, full, maxLines = 1, softWrap = false).size.width
        val fit = if (wide > constraints.maxWidth) constraints.maxWidth.toFloat() / wide * DisplayFitMargin else 1f
        val size = (maxSize * fit).coerceAtLeast(minOf(minSize, maxSize))
        PixaText(text, style = full.copy(fontSize = with(density) { size.toSp() }), color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Hebrew to Sinhala: scripts whose letters join, or carry marks placed beside them. */
private fun isJoined(letter: Char): Boolean = letter in '\u0590'..'\u0DFF'
