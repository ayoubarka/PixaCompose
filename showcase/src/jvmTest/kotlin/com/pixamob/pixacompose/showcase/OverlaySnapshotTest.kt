package com.pixamob.pixacompose.showcase

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.use
import com.pixamob.pixacompose.components.PixaButton
import com.pixamob.pixacompose.components.PixaToastHost
import com.pixamob.pixacompose.components.PixaToastPosition
import com.pixamob.pixacompose.components.PixaToastVariant
import androidx.compose.runtime.LaunchedEffect
import com.pixamob.pixacompose.components.PixaTooltip
import com.pixamob.pixacompose.components.rememberPixaToastState
import com.pixamob.pixacompose.primitives.PixaText
import com.pixamob.pixacompose.styles.PixaStyles
import com.pixamob.pixacompose.theme.PixaTheme
import org.jetbrains.skia.EncodedImageFormat
import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

private const val Width = 840
private const val Height = 1000

/** Renders each overlay open, once per built-in style, into `showcase/build/snapshots/overlays/`. */
class OverlaySnapshotTest {
    private val outDir = File("build/snapshots/overlays").apply { mkdirs() }

    @Test
    fun rendersEveryOverlay() {
        for (style in PixaStyles.all) {
            for (demo in OverlayDemo.entries) {
                ImageComposeScene(Width, Height, Density(2f)) {
                    PixaTheme(style, darkTheme = false) {
                        val toasts = rememberPixaToastState()
                        Box(Modifier.fillMaxSize().background(PixaTheme.colors.background)) {
                            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                                OverlaysSection(toasts, initiallyOpen = demo)
                            }
                            PixaToastHost(toasts, Modifier.align(Alignment.BottomCenter))
                        }
                    }
                }.use { save(it, "${style.name.lowercase()}-${demo.name.lowercase()}") }
            }
        }
    }

    /** A toast shown while a sheet is open draws above the sheet's backdrop, not under it. */
    @Test
    fun rendersToastOverSheet() {
        for (style in PixaStyles.all) {
            ImageComposeScene(Width, Height, Density(2f)) {
                PixaTheme(style, darkTheme = false) {
                    val toasts = rememberPixaToastState()
                    LaunchedEffect(Unit) { toasts.show("Profile photo saved", variant = PixaToastVariant.Success) }
                    Box(Modifier.fillMaxSize().background(PixaTheme.colors.background)) {
                        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                            OverlaysSection(toasts, initiallyOpen = OverlayDemo.FormSheet)
                        }
                        PixaToastHost(toasts, Modifier.align(Alignment.BottomCenter), position = PixaToastPosition.Top)
                    }
                }
            }.use { save(it, "${style.name.lowercase()}-toast-over-sheet") }
        }
    }

    @Test
    fun rendersSelectOpen() {
        for (style in PixaStyles.all) {
            ImageComposeScene(Width, 2400, Density(2f)) {
                PixaTheme(style, darkTheme = false) {
                    Column(
                        Modifier.fillMaxSize().background(PixaTheme.colors.background).padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                    ) { NavigationSection(selectInitiallyOpen = true) }
                }
            }.use { save(it, "${style.name.lowercase()}-navigation") }
        }
    }

    @Test
    fun rendersAvatarSwitcherOpen() {
        for (style in PixaStyles.all) {
            ImageComposeScene(Width, 1900, Density(2f)) {
                PixaTheme(style, darkTheme = false) {
                    Column(
                        Modifier.fillMaxSize().background(PixaTheme.colors.background).padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                    ) { TilesSection(switcherInitiallyOpen = true) }
                }
            }.use { save(it, "${style.name.lowercase()}-tiles") }
        }
    }

    @Test
    fun rendersDatePickerOpen() {
        for (style in PixaStyles.all) {
            ImageComposeScene(Width, 1500, Density(2f)) {
                PixaTheme(style, darkTheme = false) {
                    Column(
                        Modifier.fillMaxSize().background(PixaTheme.colors.background).padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                    ) { DateSection(pickerInitiallyOpen = true) }
                }
            }.use { save(it, "${style.name.lowercase()}-datepicker") }
        }
    }

    @Test
    fun rendersSearchSelectsOpen() {
        for (style in PixaStyles.all) for (dark in listOf(false, true)) {
            for (demo in PickerDemo.entries) {
                ImageComposeScene(Width, 1500, Density(2f)) {
                    PixaTheme(style, darkTheme = dark) {
                        Column(
                            Modifier.fillMaxSize().background(PixaTheme.colors.background).padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(20.dp),
                        ) { PickersSection(initiallyOpen = demo) }
                    }
                }.use { save(it, "${style.name.lowercase()}-searchselect-${demo.name.lowercase()}-${if (dark) "dark" else "light"}") }
            }
        }
    }

    @Test
    fun rendersTooltipOnHover() {
        for (style in PixaStyles.all) {
            ImageComposeScene(Width, 400, Density(2f)) {
                PixaTheme(style, darkTheme = false) {
                    Box(Modifier.fillMaxSize().background(PixaTheme.colors.background), Alignment.Center) {
                        PixaTooltip(tooltip = { PixaText("Add a new item") }) {
                            PixaButton(onClick = {}) { PixaText("Hover me") }
                        }
                    }
                }
            }.use { scene ->
                scene.render()
                scene.sendPointerEvent(PointerEventType.Move, Offset(Width / 2f, 200f))
                scene.render()
                // The hover delay runs on real time, not the scene's frame clock.
                Thread.sleep(600)
                save(scene, "${style.name.lowercase()}-tooltip")
            }
        }
    }

    /** Advances the clock far enough for enter animations and the tooltip delay to finish. */
    private fun save(scene: ImageComposeScene, name: String) {
        var image = scene.render()
        for (millis in 100..3000 step 100) image = scene.render(nanoTime = millis * 1_000_000L)
        val file = File(outDir, "$name.png")
        file.writeBytes(checkNotNull(image.encodeToData(EncodedImageFormat.PNG)).bytes)
        assertTrue(file.length() > 0, "empty snapshot for ${file.name}")
    }
}
