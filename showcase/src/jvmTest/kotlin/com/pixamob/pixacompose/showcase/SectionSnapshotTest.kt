package com.pixamob.pixacompose.showcase

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.use
import com.pixamob.pixacompose.styles.PixaStyles
import com.pixamob.pixacompose.theme.PixaTheme
import org.jetbrains.skia.EncodedImageFormat
import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Renders single showcase sections into `showcase/build/snapshots/sections/`, once per style and
 * theme, so a section can be reviewed without finding it in the full pages.
 */
class SectionSnapshotTest {
    private val sections: List<Triple<String, Int, @Composable () -> Unit>> = listOf(
        Triple("accents", 2900, { AccentsSection() }),
        Triple("charts", 7300, { ChartsSection() }),
        Triple("bento", 1500, { BentoSection() }),
        Triple("data", 1300, { DataSection() }),
        Triple("entry", 3000, { EntrySection() }),
        Triple("pillnav", 1230, { PillNavSection() }),
        Triple("history", 1400, { HistorySection() }),
        Triple("pickers", 1400, { PickersSection() }),
        Triple("article", 1700, { ArticleSection() }),
        Triple("ruler", 1500, { RulerSection() }),
        Triple("hero", 2900, { HeroSection() }),
        Triple("places", 1700, { PlacesSection() }),
    )

    @Test
    fun rendersSections() {
        val outDir = File("build/snapshots/sections").apply { deleteRecursively(); mkdirs() }
        for ((name, height, section) in sections) {
            for (style in PixaStyles.all) {
                for (dark in listOf(false, true)) {
                    ImageComposeScene(width = 840, height = height, density = Density(2f)) {
                        PixaTheme(style = style, darkTheme = dark) {
                            Column(
                                Modifier.fillMaxSize().background(PixaTheme.colors.background).padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                            ) { section() }
                        }
                    }.use { scene ->
                        scene.render()
                        val image = scene.render(nanoTime = 1_000_000_000)
                        val file = File(outDir, "$name-${style.name.lowercase()}-${if (dark) "dark" else "light"}.png")
                        file.writeBytes(checkNotNull(image.encodeToData(EncodedImageFormat.PNG)).bytes)
                        assertTrue(file.length() > 0, "empty snapshot for ${file.name}")
                    }
                }
            }
        }
    }
}
