package com.pixamob.pixacompose.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.primitives.LocalPixaMinimumTouchTarget
import com.pixamob.pixacompose.primitives.PixaIcon
import com.pixamob.pixacompose.primitives.PixaIcons
import com.pixamob.pixacompose.primitives.PixaSurface
import com.pixamob.pixacompose.theme.PixaTheme

/**
 * A [PixaInput] for searching: a magnifier before the text, a clear button after it while there
 * is text, and the keyboard's search key. [onSearch] runs on that key and the keyboard closes;
 * filter as the user types with [onValueChange] instead if the list is local.
 */
@Composable
public fun PixaSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    placeholder: String? = null,
    onSearch: ((String) -> Unit)? = null,
    /** Spoken name of the clear button. */
    clearLabel: String = "Clear search",
) {
    val focus = LocalFocusManager.current
    PixaInput(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        placeholder = placeholder,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = {
            onSearch?.invoke(value)
            focus.clearFocus()
        }),
        leading = { PixaIcon(PixaIcons.Search, contentDescription = null, size = 16.dp) },
        trailing = if (value.isNotEmpty() && enabled) {
            {
                // Inside the field the button must not make it taller; Compose still widens its hit area.
                CompositionLocalProvider(LocalPixaMinimumTouchTarget provides 0.dp) {
                    PixaSurface(
                        onClick = { onValueChange("") },
                        role = Role.Button,
                        color = Color.Transparent,
                        contentColor = PixaTheme.colors.mutedForeground,
                        shape = PixaTheme.shapes.full,
                        contentAlignment = Alignment.Center,
                    ) {
                        PixaIcon(PixaIcons.Close, contentDescription = clearLabel, modifier = Modifier.padding(2.dp), size = 16.dp)
                    }
                }
            }
        } else {
            null
        },
    )
}
