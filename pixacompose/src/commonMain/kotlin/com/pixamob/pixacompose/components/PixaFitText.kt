package com.pixamob.pixacompose.components

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.pixamob.pixacompose.primitives.LocalPixaTextStyle
import com.pixamob.pixacompose.primitives.PixaText

/** Shrinks a bit past the exact fit, so rounding never pushes the word onto another line. */
private const val FitMargin = 0.95f

/**
 * A short label that never splits a word: it wraps between words up to [maxLines], and when its
 * longest word is wider than the space ("Temperature", "Toilettage"), the text shrinks just
 * enough for that word to fit on one line. For tile labels and other narrow, translated text.
 * [minLines] keeps that many lines of height, so labels in a row line up.
 *
 * It measures the space it gets, so do not place it where the parent asks for intrinsic sizes,
 * such as a row with `height(IntrinsicSize.Min)`.
 */
@Composable
public fun PixaFitText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalPixaTextStyle.current,
    color: Color = Color.Unspecified,
    textAlign: TextAlign = TextAlign.Center,
    maxLines: Int = 2,
    minLines: Int = 1,
) {
    val measurer = rememberTextMeasurer()
    BoxWithConstraints(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val room = constraints.maxWidth
        val widest = text.split(' ').maxOf { measurer.measure(it, style).size.width }
        val fitted = if (room in 1 until widest) style.copy(fontSize = style.fontSize * (room.toFloat() / widest * FitMargin)) else style
        PixaText(
            text, Modifier.fillMaxWidth(), style = fitted, color = color, textAlign = textAlign,
            maxLines = maxLines, overflow = TextOverflow.Ellipsis, minLines = minLines,
        )
    }
}
