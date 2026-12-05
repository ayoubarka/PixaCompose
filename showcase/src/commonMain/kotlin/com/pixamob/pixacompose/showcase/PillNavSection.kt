package com.pixamob.pixacompose.showcase

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.Items(selected: Int, onSelect: (Int) -> Unit) {
    destinations.forEachIndexed { index, (label, icon) ->
        PixaPillNavItem(selected = selected == index, onClick = { onSelect(index) }, label = { PixaText(label) }) {
            PixaIcon(icon, contentDescription = null)
        }
    }
}
