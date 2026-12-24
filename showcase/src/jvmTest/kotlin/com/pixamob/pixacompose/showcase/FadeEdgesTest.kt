package com.pixamob.pixacompose.showcase

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.use
import com.pixamob.pixacompose.primitives.pixaFadeArc
import com.pixamob.pixacompose.primitives.pixaFadeEdges
import kotlin.test.Test
import kotlin.test.assertTrue

class FadeEdgesTest {
    /** How red the left and right ends are of a red box on a blue one, faded at its start. */
    private fun redEnds(direction: LayoutDirection): Pair<Float, Float> =
        ImageComposeScene(width = 100, height = 40, density = Density(1f)) {
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                Box(Modifier.fillMaxSize().background(Color.Blue)) {
                    Box(Modifier.fillMaxSize().pixaFadeEdges(PaddingValues(start = 60.dp)).background(Color.Red))
                }
            }
        }.use { scene ->
            val map = scene.render().toComposeImageBitmap().toPixelMap()
            map[1, 20].red to map[98, 20].red
        }

    @Test
    fun theStartMeltsIntoWhatIsBehind() {
        val (left, right) = redEnds(LayoutDirection.Ltr)
        assertTrue(left < 0.1f && right > 0.95f, "left $left, right $right")
    }

    @Test
    fun theStartIsTheRightSideInArabic() {
        val (left, right) = redEnds(LayoutDirection.Rtl)
        assertTrue(right < 0.1f && left > 0.95f, "left $left, right $right")
    }

    /** A red box on a blue one, cut to an arc around its bottom end corner. */
    private fun arc(direction: LayoutDirection) =
        ImageComposeScene(width = 100, height = 100, density = Density(1f)) {
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                Box(Modifier.fillMaxSize().background(Color.Blue)) {
                    Box(Modifier.fillMaxSize().pixaFadeArc(fade = 20.dp).background(Color.Red))
                }
            }
        }.use { it.render().toComposeImageBitmap().toPixelMap() }

    @Test
    fun anArcIsSolidFromItsCornerAndMeltsOnlyAtItsEdge() {
        val map = arc(LayoutDirection.Ltr)
        assertTrue(map[99, 99].red > 0.95f && map[25, 99].red > 0.95f && map[99, 25].red > 0.95f, "solid along both sides")
        assertTrue(map[10, 99].red in 0.3f..0.7f, "half way through the fade: ${map[10, 99].red}")
        assertTrue(map[1, 1].red < 0.01f && map[1, 99].red < 0.1f, "clear past the arc")
    }

    @Test
    fun theArcsCornerIsOnTheLeftInArabic() {
        val map = arc(LayoutDirection.Rtl)
        assertTrue(map[1, 98].red > 0.95f && map[98, 1].red < 0.01f)
    }
}
