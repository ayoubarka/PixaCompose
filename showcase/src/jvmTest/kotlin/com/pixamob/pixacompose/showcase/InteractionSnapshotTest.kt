package com.pixamob.pixacompose.showcase

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.use
import com.pixamob.pixacompose.charts.PixaBarChart
import com.pixamob.pixacompose.charts.PixaLineChart
import com.pixamob.pixacompose.components.PixaButton
import com.pixamob.pixacompose.components.PixaButtonVariant
import com.pixamob.pixacompose.components.PixaCalendar
import com.pixamob.pixacompose.components.PixaPillNavBar
import com.pixamob.pixacompose.components.PixaPillNavItem
import com.pixamob.pixacompose.components.PixaPlace
import com.pixamob.pixacompose.components.PixaPlaceFields
import com.pixamob.pixacompose.components.PixaSlider
import com.pixamob.pixacompose.places.PixaUsPlaces
import com.pixamob.pixacompose.primitives.PixaIcon
import com.pixamob.pixacompose.primitives.PixaIcons
import com.pixamob.pixacompose.primitives.PixaText
import com.pixamob.pixacompose.styles.PixaStyles
import com.pixamob.pixacompose.theme.PixaStyle
import com.pixamob.pixacompose.theme.PixaTheme
import kotlinx.datetime.LocalDate
import org.jetbrains.skia.EncodedImageFormat
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private const val Width = 840
private val Steps = listOf(6200, 7400, 8752, 5100, 9300, 4000, 7800)

/**
 * Renders what only shows while touching: the slider's value bubble and the charts' value
 * marker. Output goes to `showcase/build/snapshots/interaction/`.
 */
class InteractionSnapshotTest {
    private val outDir = File("build/snapshots/interaction").apply { mkdirs() }

    @Test
    fun sliderShowsValueBubbleWhilePressed() {
        for (style in PixaStyles.all) {
            scene(style, height = 300) {
                var value by remember { mutableFloatStateOf(0.4f) }
                PixaSlider(value, { value = it }, valueLabel = { PixaText("${(it * 100).toInt()}%") })
            }.use { scene ->
                scene.render()
                scene.sendPointerEvent(PointerEventType.Press, Offset(600f, 150f))
                save(scene, "${style.name.lowercase()}-slider")
            }
        }
    }

    @Test
    fun cityFieldOpensItsSheet() {
        for (style in PixaStyles.all) {
            scene(style, height = 1400) {
                var place by remember { mutableStateOf(PixaPlace("US", "TX")) }
                PixaPlaceFields(place, { place = it }, PixaUsPlaces)
            }.use { scene ->
                scene.render()
                scene.sendPointerEvent(PointerEventType.Press, Offset(200f, 800f))
                scene.render(nanoTime = 50_000_000)
                scene.sendPointerEvent(PointerEventType.Release, Offset(200f, 800f))
                save(scene, "${style.name.lowercase()}-city-sheet")
            }
        }
    }

    @Test
    fun chartsShowValueMarkerAfterTap() {
        for (style in PixaStyles.all) {
            val charts: List<Pair<String, @Composable () -> Unit>> = listOf(
                "line" to { PixaLineChart(Steps) },
                "bar" to { PixaBarChart(Steps) },
            )
            for ((name, chart) in charts) {
                scene(style, height = 480, content = chart).use { scene ->
                    scene.render()
                    scene.sendPointerEvent(PointerEventType.Press, Offset(500f, 240f))
                    scene.render(nanoTime = 50_000_000)
                    scene.sendPointerEvent(PointerEventType.Release, Offset(500f, 240f))
                    save(scene, "${style.name.lowercase()}-chart-$name")
                }
            }
        }
    }

    @Test
    fun lineChartMarkerFollowsDrag() {
        for (style in PixaStyles.all) {
            scene(style, height = 480) { PixaLineChart(Steps) }.use { scene ->
                scene.render()
                scene.sendPointerEvent(PointerEventType.Press, Offset(200f, 240f))
                scene.render(nanoTime = 50_000_000)
                for (x in 220..620 step 40) {
                    scene.sendPointerEvent(PointerEventType.Move, Offset(x.toFloat(), 240f))
                    scene.render(nanoTime = 50_000_000L + x * 100_000L)
                }
                // Still pressed: the marker shows the point under the finger, not the first one.
                save(scene, "${style.name.lowercase()}-chart-line-drag")
            }
        }
    }

    @Test
    fun buttonShowsLoadingLight() {
        for (style in PixaStyles.all) {
            scene(style, height = 200) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PixaButton(onClick = {}, loading = true) { PixaText("Saving") }
                    PixaButton(onClick = {}, variant = PixaButtonVariant.Outline, loading = true) { PixaText("Uploading") }
                    PixaButton(onClick = {}, variant = PixaButtonVariant.Destructive, loading = true) { PixaText("Deleting") }
                }
            }.use {
                // Halfway through a sweep, where the shimmer is in the middle.
                save(it, "${style.name.lowercase()}-button-loading", until = 900)
            }
        }
    }

    @Test
    fun loadingButtonTakesNoTaps() {
        var taps = 0
        var loading by mutableStateOf(false)
        scene(PixaStyles.Minimal, height = 200) {
            PixaButton(onClick = { taps++; loading = true }, modifier = Modifier.fillMaxSize(), loading = loading) { PixaText("Pay") }
        }.use { scene ->
            repeat(4) { i ->
                scene.render(nanoTime = i * 200_000_000L)
                scene.sendPointerEvent(PointerEventType.Press, Offset(200f, 100f))
                scene.render(nanoTime = i * 200_000_000L + 50_000_000L)
                scene.sendPointerEvent(PointerEventType.Release, Offset(200f, 100f))
            }
        }
        assertEquals(1, taps)
    }

    /** Pixels that differ between an untouched bar and one held down on an idle item. */
    private fun changedByPress(ripple: Boolean, name: String? = null): Int {
        val style = PixaStyles.Minimal
        return scene(style, height = 240) {
            PixaPillNavBar(ripple = ripple) {
                repeat(3) { index ->
                    PixaPillNavItem(selected = index == 0, onClick = {}, label = { PixaText("Home") }) { PixaIcon(PixaIcons.Plus, contentDescription = null) }
                }
            }
        }.use { scene ->
            scene.render()
            val before = scene.render(nanoTime = 16_000_000).toComposeImageBitmap().toPixelMap()
            // The middle item, away from its icon.
            scene.sendPointerEvent(PointerEventType.Press, Offset(450f, 150f))
            for (millis in 32L..480L step 16) scene.render(nanoTime = millis * 1_000_000)
            if (name != null) save(scene, name)
            val after = scene.render(nanoTime = 2_000_000_000).toComposeImageBitmap().toPixelMap()
            (0 until before.width).sumOf { x -> (0 until before.height).count { y -> before[x, y] != after[x, y] } }
        }
    }

    @Test
    fun pillNavBarRipplesUnlessTurnedOff() {
        val with = changedByPress(ripple = true, name = "minimal-pillnav-ripple")
        val without = changedByPress(ripple = false)
        assertTrue(with > without + 2_000, "with ripple $with, without $without")
    }

    /** The calendar with its title tapped: years beside months. */
    @Test
    fun rendersCalendarChoosingMonth() {
        for (style in PixaStyles.all) {
            ImageComposeScene(600, 800, Density(2f)) {
                PixaTheme(style, darkTheme = false) {
                    Box(Modifier.fillMaxSize().background(PixaTheme.colors.background)) {
                        PixaCalendar(LocalDate(2026, 11, 12), {}, years = 1926..2026, isEnabled = { it <= LocalDate(2026, 11, 12) })
                    }
                }
            }.use { scene ->
                scene.render()
                scene.sendPointerEvent(PointerEventType.Press, Offset(280f, 36f), timeMillis = 0)
                scene.render(16_000_000)
                scene.sendPointerEvent(PointerEventType.Release, Offset(280f, 36f), timeMillis = 16)
                for (millis in 32L..96L step 16) scene.render(millis * 1_000_000)
                save(scene, "${style.name.lowercase()}-calendar-months")
            }
        }
    }

    private fun scene(style: PixaStyle, height: Int, content: @Composable () -> Unit) =
        ImageComposeScene(Width, height, Density(2f)) {
            PixaTheme(style, darkTheme = false) {
                Box(
                    Modifier.fillMaxSize().background(PixaTheme.colors.background).padding(20.dp),
                    contentAlignment = Alignment.Center,
                ) { content() }
            }
        }

    private fun save(scene: ImageComposeScene, name: String, until: Int = 1500) {
        var image = scene.render(nanoTime = 100_000_000)
        for (millis in 200..until step 100) {
            Thread.sleep(20)
            image = scene.render(nanoTime = millis * 1_000_000L)
        }
        val file = File(outDir, "$name.png")
        file.writeBytes(checkNotNull(image.encodeToData(EncodedImageFormat.PNG)).bytes)
        assertTrue(file.length() > 0, "empty snapshot for ${file.name}")
    }
}
