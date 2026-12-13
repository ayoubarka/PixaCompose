package com.pixamob.pixacompose.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.primitives.LocalPixaTextStyle
import com.pixamob.pixacompose.primitives.PixaSurface
import com.pixamob.pixacompose.primitives.PixaText
import com.pixamob.pixacompose.theme.PixaTheme

/**
 * A text cut to [collapsedLines] lines, with a [moreLabel] button under it only when it does not
 * fit. The button opens the text in full, then reads [lessLabel] and folds it back. Whether it is
 * open survives scrolling out of a lazy list that keys its items. Screen readers get the whole
 * text either way. Unlike [PixaAccordionItem] it needs no heading and always shows a preview.
 */
@Composable
public fun PixaExpandableText(
    text: String,
    moreLabel: String,
    lessLabel: String,
    modifier: Modifier = Modifier,
    collapsedLines: Int = 2,
    style: TextStyle = LocalPixaTextStyle.current,
    color: Color = Color.Unspecified,
) {
    var open by rememberSaveable(text) { mutableStateOf(false) }
    var overflows by rememberSaveable(text, collapsedLines) { mutableStateOf(false) }
    // Added together with the button, so the button does not slide in when the text first shows.
    val resize = if (overflows) Modifier.animateContentSize(PixaTheme.motion.state.spec()) else Modifier
    Column(modifier.then(resize)) {
        PixaText(
            text,
            style = style,
            color = color,
            maxLines = if (open) Int.MAX_VALUE else collapsedLines,
            overflow = TextOverflow.Ellipsis,
            // Only the folded layout can tell; while open the button stays.
            onTextLayout = { if (!open) overflows = it.hasVisualOverflow },
        )
        if (overflows) {
            // Not a PixaButton: its side padding would push the label off the text's edge.
            PixaSurface(
                onClick = { open = !open },
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                role = Role.Button,
                color = Color.Transparent,
                contentColor = PixaTheme.colors.foreground,
                shape = PixaTheme.shapes.sm,
                contentAlignment = Alignment.CenterStart,
            ) {
                PixaText(
                    if (open) lessLabel else moreLabel,
                    style = PixaTheme.typography.label,
                )
            }
        }
    }
}
