package com.pixamob.pixacompose.primitives

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow

/** Color for text and icons, set by the nearest surface. */
public val LocalPixaContentColor: androidx.compose.runtime.ProvidableCompositionLocal<Color> =
    compositionLocalOf { Color.Black }

/** Default text style, set by the theme and by components for their content slot. */
public val LocalPixaTextStyle: androidx.compose.runtime.ProvidableCompositionLocal<TextStyle> =
    compositionLocalOf { TextStyle.Default }

@Composable
public fun PixaText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalPixaTextStyle.current,
    color: Color = Color.Unspecified,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    /** Keeps at least this many lines of height, so texts in a row line up when some wrap. */
    minLines: Int = 1,
    /** Called with the text's layout, for instance to learn whether it overflowed [maxLines]. */
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
) {
    val resolvedColor = color.takeOrElse { style.color.takeOrElse { LocalPixaContentColor.current } }
    BasicText(
        text = text,
        modifier = modifier,
        style = style.merge(color = resolvedColor, textAlign = textAlign ?: TextAlign.Unspecified),
        maxLines = maxLines,
        minLines = minLines,
        overflow = overflow,
        onTextLayout = onTextLayout,
    )
}

/**
 * Text with bold, italic, code or links inside a line. Links are drawn and tapped as their
 * [LinkAnnotation][androidx.compose.ui.text.LinkAnnotation] says. Underline them, and add a
 * colour only if it reads as text on the background, which a bright primary may not:
 *
 * ```
 * val link = TextLinkStyles(SpanStyle(textDecoration = TextDecoration.Underline))
 * PixaText(buildAnnotatedString {
 *     append("Read the ")
 *     withLink(LinkAnnotation.Clickable("guide", link) { openGuide() }) { append("feeding guide") }
 * })
 * ```
 */
@Composable
public fun PixaText(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalPixaTextStyle.current,
    color: Color = Color.Unspecified,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    minLines: Int = 1,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
) {
    val resolvedColor = color.takeOrElse { style.color.takeOrElse { LocalPixaContentColor.current } }
    BasicText(
        text = text,
        modifier = modifier,
        style = style.merge(color = resolvedColor, textAlign = textAlign ?: TextAlign.Unspecified),
        maxLines = maxLines,
        minLines = minLines,
        overflow = overflow,
        onTextLayout = onTextLayout,
    )
}

/** Sets the content color and text style for a component's content slot. */
@Composable
internal fun ProvideContentStyle(
    color: Color,
    textStyle: TextStyle = LocalPixaTextStyle.current,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalPixaContentColor provides color,
        LocalPixaTextStyle provides textStyle,
        content = content,
    )
}
