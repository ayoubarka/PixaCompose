package com.pixamob.pixacompose.showcase

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import com.pixamob.pixacompose.components.PixaFab
import com.pixamob.pixacompose.components.PixaPillNavBar
import com.pixamob.pixacompose.components.PixaPillNavItem
import com.pixamob.pixacompose.primitives.PixaIcon
import com.pixamob.pixacompose.primitives.PixaIcons
import com.pixamob.pixacompose.primitives.PixaText
import com.pixamob.pixacompose.theme.PixaTheme

private val destinations = listOf("Home" to PixaIcons.Check, "Add" to PixaIcons.Plus, "Search" to PixaIcons.Search, "More" to PixaIcons.ChevronDown)

/** The floating pill bar, in the card colour and in an app's own dark fill. */
@Composable
fun PillNavSection() {
    PixaText("Pill navigation bar", style = PixaTheme.typography.h3)
    var selected by remember { mutableIntStateOf(0) }
    PixaPillNavBar { Items(selected) { selected = it } }
    // An app's own fill, here the muted colour standing in for a brand's capsule.
    PixaPillNavBar(color = PixaTheme.colors.muted, contentColor = PixaTheme.colors.foreground) {
        Items(2) {}
    }

    // Without the ripple, only the style's press effect.
    PixaPillNavBar(ripple = false) { Items(selected) { selected = it } }

    PixaText("Full width, with an action", style = PixaTheme.typography.h3)
    var tab by remember { mutableIntStateOf(0) }
    PillNavActionBar(tab, onSelect = { tab = it }, onAction = {})

    PixaText("Right to left", style = PixaTheme.typography.h3)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        PillNavActionBar(selected = 1, onSelect = {}, onAction = {})
    }

    PixaText("Five tabs, with a long label", style = PixaTheme.typography.h3)
    // A long label gives way to the other icons.
    PixaPillNavBar(
        color = PixaTheme.colors.muted,
        contentColor = PixaTheme.colors.foreground,
        action = { PixaFab(onClick = {}) { PixaIcon(PixaIcons.Plus, contentDescription = "Add") } },
    ) {
        Items(4, PixaTheme.colors.card) {}
        PixaPillNavItem(true, {}, selectedColor = PixaTheme.colors.card, label = { PixaText("Notifications", maxLines = 1, overflow = TextOverflow.Ellipsis) }) {
            PixaIcon(PixaIcons.Check, contentDescription = null)
        }
    }
}

/** A quiet grey capsule filling the width beside a round action. */
@Composable
fun PillNavActionBar(selected: Int, onSelect: (Int) -> Unit, onAction: () -> Unit) {
    PixaPillNavBar(
        color = PixaTheme.colors.muted,
        contentColor = PixaTheme.colors.foreground,
        action = { PixaFab(onClick = onAction) { PixaIcon(PixaIcons.Plus, contentDescription = "Add") } },
    ) {
        Items(selected, PixaTheme.colors.card, onSelect)
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.Items(selected: Int, selectedColor: Color = PixaTheme.colors.primary, onSelect: (Int) -> Unit) {
    destinations.forEachIndexed { index, (label, icon) ->
        PixaPillNavItem(selected = selected == index, onClick = { onSelect(index) }, selectedColor = selectedColor, label = { PixaText(label) }) {
            PixaIcon(icon, contentDescription = null)
        }
    }
}
