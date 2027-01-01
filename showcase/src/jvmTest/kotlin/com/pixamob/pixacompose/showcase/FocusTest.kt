package com.pixamob.pixacompose.showcase

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.unit.Density
import androidx.compose.ui.use
import com.pixamob.pixacompose.components.PixaChip
import com.pixamob.pixacompose.components.PixaInput
import com.pixamob.pixacompose.components.PixaPopover
import com.pixamob.pixacompose.components.PixaSheet
import com.pixamob.pixacompose.primitives.PixaText
import com.pixamob.pixacompose.primitives.pixaFocusRest
import com.pixamob.pixacompose.styles.PixaStyles
import com.pixamob.pixacompose.theme.PixaTheme
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** A text field takes the focus from a tap, and never by itself. */
class FocusTest {
    private object Touch : InputModeManager {
        override val inputMode = InputMode.Touch
        override fun requestInputMode(inputMode: InputMode) = false
    }

    private var focused = false
    private var open by mutableStateOf(false)
    private lateinit var focus: FocusManager

    private class Phone(val scene: ImageComposeScene) {
        private var time = 0L
        fun settle() = repeat(60) { time += 16_000_000; scene.render(nanoTime = time) }
        fun tap(at: Offset) {
            scene.sendPointerEvent(PointerEventType.Press, at, timeMillis = time / 1_000_000)
            time += 16_000_000
            scene.render(nanoTime = time)
            scene.sendPointerEvent(PointerEventType.Release, at, timeMillis = time / 1_000_000)
            settle()
        }
    }

    private fun phone(modifier: Modifier = Modifier, after: @Composable () -> Unit = {}, test: Phone.() -> Unit) =
        ImageComposeScene(width = 840, height = 1200, density = Density(2f)) {
            CompositionLocalProvider(LocalInputModeManager provides Touch) {
                PixaTheme(style = PixaStyles.Minimal) {
                    focus = LocalFocusManager.current
                    Column(modifier) {
                        PixaInput("", {}, Modifier.onFocusChanged { focused = it.isFocused })
                        after()
                    }
                }
            }
        }.use { scene -> Phone(scene).apply { settle() }.test() }

    private val field = Offset(100f, 40f)

    @Test
    fun aWindowThatGetsTheFocusLeavesTheFieldAlone() {
        // What Android does to a window that comes to the front.
        phone { focus.moveFocus(FocusDirection.Next); settle(); assertTrue(focused, "without a rest the field takes it") }
        phone(Modifier.pixaFocusRest()) {
            focus.moveFocus(FocusDirection.Next)
            settle()
            assertFalse(focused)
            tap(field)
            assertTrue(focused, "a tap still does")
        }
    }

    @Test
    fun aPickEndsTheTyping() = phone(after = { PixaChip(false, {}) { PixaText("Daily") } }) {
        tap(field)
        assertTrue(focused)
        tap(Offset(40f, 120f))
        assertFalse(focused)
    }

    @Test
    fun anOverlayEndsTheTyping() {
        phone(after = { PixaPopover(open, { open = false }) { PixaText("Days") } }) {
            tap(field)
            assertTrue(focused)
            open = true; settle(); assertFalse(focused)
            open = false; settle(); assertFalse(focused)
        }
        phone(after = { PixaSheet(open, { open = false }) { PixaText("Sheet") } }) {
            tap(field)
            open = true; settle(); assertFalse(focused)
            open = false; settle(); assertFalse(focused)
        }
    }
}
