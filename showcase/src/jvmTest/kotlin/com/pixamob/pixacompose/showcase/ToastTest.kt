package com.pixamob.pixacompose.showcase

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.unit.Density
import androidx.compose.ui.use
import com.pixamob.pixacompose.components.PixaSheet
import com.pixamob.pixacompose.components.PixaToastHost
import com.pixamob.pixacompose.components.PixaToastPosition
import com.pixamob.pixacompose.components.PixaToastState
import com.pixamob.pixacompose.components.PixaToastVariant
import com.pixamob.pixacompose.primitives.PixaText
import com.pixamob.pixacompose.styles.PixaStyles
import com.pixamob.pixacompose.theme.PixaStyle
import com.pixamob.pixacompose.theme.PixaTheme
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private const val Width = 840
private const val Height = 700

/** The countdown, the touch that stops it, and the stack, on the scene's own clock. */
class ToastTest {
    private class Stage(val scene: ImageComposeScene, val toasts: PixaToastState) {
        private var millis = 0L
        lateinit var image: Image

        fun run(duration: Long) {
            val end = millis + duration
            while (millis < end) {
                millis += 16
                image = scene.render(nanoTime = millis * 1_000_000)
            }
        }

        fun touch(type: PointerEventType, y: Float = Height - 80f) =
            scene.sendPointerEvent(type, Offset(Width / 2f, y), timeMillis = millis, type = PointerType.Touch)

        /** Whether anything is drawn in the middle of the row of pixels at [y]. */
        fun drawnAt(y: Int): Boolean {
            val pixels = Bitmap.makeFromImage(image)
            return pixels.getColor(Width / 2, y) != pixels.getColor(2, 2)
        }

        val showing get() = drawnAt(Height - 45)
    }

    private fun stage(style: PixaStyle = PixaStyles.Minimal, dark: Boolean = false, block: Stage.() -> Unit) {
        val toasts = PixaToastState()
        ImageComposeScene(Width, Height, Density(2f)) {
            PixaTheme(style, darkTheme = dark) {
                Box(Modifier.fillMaxSize().background(PixaTheme.colors.background)) {
                    PixaToastHost(toasts, Modifier.align(Alignment.BottomCenter))
                }
            }
        }.use { Stage(it, toasts).block() }
    }

    @Test
    fun leavesWhenItsTimeIsUp() = stage {
        toasts.show("Saved", variant = PixaToastVariant.Destructive, durationMillis = 1000)
        run(800)
        assertTrue(showing)
        run(1200)
        assertFalse(showing)
    }

    @Test
    fun touchStopsTheCountdownAndTheRestRunsAfterwards() = stage {
        toasts.show("Saved", variant = PixaToastVariant.Destructive, durationMillis = 2000)
        run(1000)
        touch(PointerEventType.Press)
        run(5000)
        assertTrue(showing, "gone while touched")
        touch(PointerEventType.Release)
        run(700)
        assertTrue(showing, "the time left before the touch was lost")
        run(1300)
        assertFalse(showing, "the countdown did not go on, or started over")
    }

    @Test
    fun keepsAToastWithoutADuration() = stage {
        toasts.show("Offline", variant = PixaToastVariant.Destructive, durationMillis = Long.MAX_VALUE)
        run(10_000)
        assertTrue(showing)
    }

    @Test
    fun aFourthToastWaitsForRoom() = stage {
        toasts.show("First", variant = PixaToastVariant.Destructive, durationMillis = 1000)
        repeat(3) { toasts.show("Later", variant = PixaToastVariant.Destructive, durationMillis = 2000) }
        run(2500)
        assertTrue(showing, "the first toast was dropped instead of waiting")
        run(2000)
        assertFalse(showing)
    }

    /** The backdrop of a sheet closes it on a tap; a toast above it must keep that tap. */
    @Test
    fun touchingAToastLeavesTheSheetOpen() {
        val toasts = PixaToastState()
        var dismissed = 0
        ImageComposeScene(Width, 1000, Density(2f)) {
            PixaTheme(PixaStyles.Minimal, darkTheme = false) {
                Box(Modifier.fillMaxSize()) {
                    PixaToastHost(toasts, Modifier.align(Alignment.TopCenter), position = PixaToastPosition.Top)
                    PixaSheet(visible = true, onDismissRequest = { dismissed++ }) { PixaText("Share") }
                }
            }
        }.use {
            val stage = Stage(it, toasts)
            stage.run(500)
            toasts.show("Saved")
            stage.run(500)
            fun tap(y: Float) {
                stage.touch(PointerEventType.Press, y)
                stage.run(50)
                stage.touch(PointerEventType.Release, y)
                stage.run(50)
            }
            tap(60f)
            assertEquals(0, dismissed)
            tap(500f)
            assertEquals(1, dismissed, "the backdrop itself should still close it")
        }
    }

    /** The stack at rest and fanned out under a finger, partway through its countdown. */
    @Test
    fun rendersTheStack() {
        val outDir = File("build/snapshots/overlays").apply { mkdirs() }
        for (style in PixaStyles.all) for (dark in listOf(false, true)) stage(style, dark) {
            fun save(name: String) = File(outDir, "${style.name.lowercase()}-toast-$name-${if (dark) "dark" else "light"}.png")
                .writeBytes(checkNotNull(image.encodeToData(EncodedImageFormat.PNG)).bytes)
            toasts.show("Changes saved", "Your profile was updated.", PixaToastVariant.Success)
            run(700)
            toasts.show("Upload failed", "Check your connection.", PixaToastVariant.Destructive)
            run(700)
            toasts.show("Reminder moved", "It is now due on Friday.")
            run(1000)
            save("stack")
            val collapsed = drawnAt(Height - 280)
            touch(PointerEventType.Press)
            run(1000)
            save("touched")
            assertFalse(collapsed, "${style.name}: fanned out before the touch")
            assertTrue(drawnAt(Height - 280), "${style.name}: not fanned out")
        }
    }
}
