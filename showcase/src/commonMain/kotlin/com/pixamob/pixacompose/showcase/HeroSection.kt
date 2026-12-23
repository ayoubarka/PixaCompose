package com.pixamob.pixacompose.showcase

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.components.PixaAnimatedIcon
import com.pixamob.pixacompose.components.PixaAvatar
import com.pixamob.pixacompose.components.PixaAvatarTabs
import com.pixamob.pixacompose.components.PixaBadge
import com.pixamob.pixacompose.components.PixaButton
import com.pixamob.pixacompose.components.PixaButtonSize
import com.pixamob.pixacompose.components.PixaButtonVariant
import com.pixamob.pixacompose.components.PixaCard
import com.pixamob.pixacompose.components.PixaDisplayText
import com.pixamob.pixacompose.components.PixaHeroPanel
import com.pixamob.pixacompose.components.PixaPictureOption
import com.pixamob.pixacompose.components.PixaPictureTile
import com.pixamob.pixacompose.components.PixaSwatchPicker
import com.pixamob.pixacompose.components.PixaSegmentedControl
import com.pixamob.pixacompose.components.PixaStepProgress
import com.pixamob.pixacompose.primitives.PixaSurface
import com.pixamob.pixacompose.primitives.PixaText
import com.pixamob.pixacompose.theme.PixaTheme

private val Teams = listOf("Design", "Research", "Marketing and press", "Sales", "Support", "Legal", "Finance", "People", "Labs")

/** A page's opening panel with its parts, and the choices that sit on or near it. */
@Composable
fun HeroSection() {
    PixaText("Hero panel, display text, avatar tabs", style = PixaTheme.typography.h3)
    HeroDemo("Research")
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { HeroDemo("Marketing and press") }

    PixaText("Picture tiles", style = PixaTheme.typography.h3)
    var picked by remember { mutableIntStateOf(0) }
    Row(horizontalArrangement = Arrangement.spacedBy(PixaTheme.spacing.md)) {
        listOf("Mountain", "Harbour with a long name").forEachIndexed { index, name ->
            PixaPictureTile(
                selected = picked == index,
                onClick = { picked = index },
                modifier = Modifier.weight(1f),
                color = PixaTheme.colors.categories[index],
                rise = 32.dp,
                picture = { Blob(Modifier.align(Alignment.BottomCenter).size(120.dp, 190.dp)) },
            ) { PixaText(name, maxLines = 1, overflow = TextOverflow.Ellipsis) }
        }
    }

    PixaText("Picture options and colour swatches", style = PixaTheme.typography.h3)
    var shape by remember { mutableIntStateOf(1) }
    Row(horizontalArrangement = Arrangement.spacedBy(PixaTheme.spacing.sm)) {
        listOf("Round", "Tall", "Long name").forEachIndexed { index, name ->
            PixaPictureOption(shape == index, { shape = index }, Modifier.weight(1f), picture = { Blob(Modifier.size(56.dp, 64.dp)) }) {
                PixaText(name, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
    var swatch by remember { mutableIntStateOf(0) }
    val swatches = PixaTheme.colors.categories
    PixaSwatchPicker(swatches.indices.toList(), swatch, { swatch = it }, color = { swatches[it] }, label = { "Colour ${it + 1}" })

    PixaText("Step progress, segmented control, animated icon", style = PixaTheme.typography.h3)
    PixaStepProgress(steps = 4, current = 1, contentDescription = "Step 2 of 4")
    var unit by remember { mutableStateOf("kg") }
    var filter by remember { mutableStateOf("Open") }
    Row(horizontalArrangement = Arrangement.spacedBy(PixaTheme.spacing.md), verticalAlignment = Alignment.CenterVertically) {
        PixaSegmentedControl(listOf("kg", "lb"), unit, { unit = it }) { PixaText(it) }
        val ink = PixaTheme.colors.success
        PixaAnimatedIcon(playKey = unit, size = 32.dp, color = ink) { progress, color ->
            val end = Offset(size.width * (0.2f + 0.6f * progress), size.height / 2)
            drawLine(color, Offset(size.width * 0.2f, size.height / 2), end, strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
        }
    }
    PixaSegmentedControl(listOf("Open", "Done", "All"), filter, { filter = it }, Modifier.fillMaxWidth()) { PixaText(it) }
    PixaButton(onClick = {}, Modifier.fillMaxWidth(), size = PixaButtonSize.Xl, shape = PixaTheme.shapes.full) { PixaText("Continue") }
}

@Composable
private fun HeroDemo(first: String) {
    var team by remember { mutableStateOf(first) }
    val color = PixaTheme.colors.categories[Teams.indexOf(team) % PixaTheme.colors.categories.size]
    PixaHeroPanel(
        height = 300.dp,
        modifier = Modifier.fillMaxWidth(),
        color = color,
        header = {
            PixaAvatarTabs(
                items = Teams,
                selected = team,
                onSelect = { team = it },
                modifier = Modifier.padding(PixaTheme.spacing.md),
                onAdd = {},
                addLabel = { PixaText("Add", maxLines = 1) },
                badges = { if (it == "Sales") PixaBadge(Modifier.align(Alignment.TopEnd)) { PixaText("2") } },
                label = { PixaText(it, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            ) { item, _ -> PixaAvatar { PixaText(item.take(1)) } }
        },
        card = {
            PixaCard(Modifier.fillMaxWidth()) {
                PixaText(team, style = PixaTheme.typography.h3)
                PixaText("Six people, two open tasks", style = PixaTheme.typography.bodySmall)
            }
        },
    ) {
        PixaDisplayText(team, Modifier.align(Alignment.TopCenter).padding(top = 104.dp, start = 12.dp, end = 12.dp), maxSize = 130.dp, color = PixaTheme.colors.card, alignment = Alignment.Center)
        Blob(Modifier.align(Alignment.BottomStart).offset(x = 40.dp).size(120.dp, 130.dp))
    }
}

/** Stands in for a cut-out picture. */
@Composable
private fun Blob(modifier: Modifier) = PixaSurface(modifier, color = PixaTheme.colors.foreground, shape = PixaTheme.shapes.full) {}
