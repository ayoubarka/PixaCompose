package com.pixamob.pixacompose.primitives

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.platform.LocalFocusManager

/**
 * Where the focus rests while nobody types. A window that opens, or comes back to the front when
 * a popup or sheet over it closes, gives the focus to its first focusable part. On a touch screen
 * that is a text field, which would open the keyboard by itself. Put this on the outermost layout
 * of the app: the focus then goes to the layout and a field only gets it from a tap, the
 * keyboard's Next, or a FocusRequester. Pixa's own dialogs, sheets and popups have it already.
 */
public fun Modifier.pixaFocusRest(): Modifier = focusTarget()

/** Opening an overlay ends the typing below it, or the keyboard comes back when it closes. */
@Composable
internal fun EndTypingWhen(opens: Boolean) {
    val focus = LocalFocusManager.current
    LaunchedEffect(opens) { if (opens) focus.clearFocus() }
}
