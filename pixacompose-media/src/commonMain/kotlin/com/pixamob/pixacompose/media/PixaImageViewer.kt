package com.pixamob.pixacompose.media

import androidx.compose.animation.core.animate
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.components.PixaFullScreen
import com.pixamob.pixacompose.primitives.PixaIcon
import com.pixamob.pixacompose.primitives.PixaIcons
import com.pixamob.pixacompose.primitives.PixaSurface
import com.pixamob.pixacompose.primitives.PixaText
import com.pixamob.pixacompose.theme.PixaTheme
import kotlinx.coroutines.launch
import kotlin.math.abs

/** How far down, or up, a picture is dragged to close the viewer. */
private val DismissDistance = 120.dp

/**
 * Pictures over the whole screen: swipe between them, pinch or double tap to zoom, drag to move a
 * zoomed one, and drag down or up to close. A tap hides the bar on top and brings it back.
 *
 * ```
 * PixaImageViewer(visible = open != null, onDismissRequest = { open = null }, models = urls, initialPage = open ?: 0)
 * ```
 *
 * @param models what [PixaImage] loads, one for each picture.
 * @param onPageChange the picture now shown, so what opened the viewer can follow it.
 * @param description what a screen reader says for a picture.
 * @param actions buttons at the end of the top bar, such as share or save.
 */
@Composable
public fun PixaImageViewer(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    models: List<Any?>,
    initialPage: Int = 0,
    closeLabel: String = "Close",
    description: (page: Int) -> String? = { null },
    onPageChange: (page: Int) -> Unit = {},
    actions: @Composable RowScope.(page: Int) -> Unit = {},
) {
    PixaFullScreen(visible && models.isNotEmpty(), onDismissRequest) {
        Viewer(models, initialPage, closeLabel, description, onPageChange, onDismissRequest, actions)
    }
}

@Composable
private fun BoxScope.Viewer(
    models: List<Any?>,
    initialPage: Int,
    closeLabel: String,
    description: (Int) -> String?,
    onPageChange: (Int) -> Unit,
    onDismissRequest: () -> Unit,
    actions: @Composable RowScope.(Int) -> Unit,
) {
    val pager = rememberPagerState(initialPage.coerceIn(0, (models.size - 1).coerceAtLeast(0))) { models.size }
    val page by rememberUpdatedState(onPageChange)
    LaunchedEffect(pager.currentPage) { page(pager.currentPage) }
    var bar by remember { mutableStateOf(true) }
    var drag by remember { mutableStateOf(0f) }
    var zoomed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    // A second finger may come down while the first one drags the picture away.
    LaunchedEffect(zoomed) { if (zoomed) drag = 0f }
    val dismiss by rememberUpdatedState(onDismissRequest)
    val background = PixaTheme.colors.background
    // The further a picture is dragged away, the more of the screen behind shows.
    Box(Modifier.matchParentSize().graphicsLayer { alpha = 1f - (abs(drag) / size.height * 2f).coerceIn(0f, 0.8f) }.background(background))
    HorizontalPager(
        pager,
        Modifier.fillMaxSize().pointerInput(zoomed) {
            if (zoomed) return@pointerInput
            val far = DismissDistance.toPx()
            val back = { scope.launch { animate(drag, 0f) { value, _ -> drag = value } } }
            detectVerticalDragGestures(
                onDragEnd = { if (abs(drag) > far) dismiss() else back() },
                onDragCancel = { back() },
            ) { change, amount ->
                drag += amount
                change.consume()
            }
        },
        userScrollEnabled = !zoomed,
    ) { index ->
        val zoom = rememberPixaZoomState()
        val current = index == pager.currentPage
        LaunchedEffect(current) { if (!current) zoom.reset() }
        LaunchedEffect(current, zoom.isZoomed) { if (current) zoomed = zoom.isZoomed }
        PixaZoomable(Modifier.fillMaxSize().graphicsLayer { translationY = if (current) drag else 0f }, zoom, onTap = { bar = !bar }) {
            PixaImage(models[index], description(index), Modifier.fillMaxSize(), RectangleShape, ContentScale.Fit)
        }
    }
    if (bar) {
        Row(
            Modifier.align(Alignment.TopCenter).fillMaxWidth().windowInsetsPadding(WindowInsets.safeDrawing).padding(PixaTheme.spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(PixaTheme.spacing.sm),
        ) {
            PixaSurface(
                onClick = { dismiss() },
                color = PixaTheme.colors.card,
                contentColor = PixaTheme.colors.cardForeground,
                shape = PixaTheme.shapes.full,
                contentAlignment = Alignment.Center,
            ) { PixaIcon(PixaIcons.Close, contentDescription = closeLabel, modifier = Modifier.padding(PixaTheme.spacing.md), size = 20.dp) }
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                if (models.size > 1) PixaText("${pager.currentPage + 1} / ${models.size}", style = PixaTheme.typography.label)
            }
            actions(pager.currentPage)
        }
    }
}
