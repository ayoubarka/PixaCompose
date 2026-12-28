package com.pixamob.pixacompose.components

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.pixamob.pixacompose.primitives.Modal
import com.pixamob.pixacompose.theme.PixaTheme

/**
 * A modal layer over the whole screen, the system bars included, for content that needs all of it,
 * such as a picture viewer. It draws no background: [content] does, and pads itself for the bars.
 * Back and escape call [onDismissRequest]. Drive it with [visible], like [PixaDialog].
 */
@Composable
public fun PixaFullScreen(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    val motion = PixaTheme.motion.state
    Modal(
        visible = visible,
        onDismissRequest = onDismissRequest,
        contentAlignment = Alignment.Center,
        enter = fadeIn(motion.spec()),
        exit = fadeOut(motion.spec()),
        edgeToEdge = true,
    ) {
        Box(Modifier.fillMaxSize(), content = content)
    }
}
