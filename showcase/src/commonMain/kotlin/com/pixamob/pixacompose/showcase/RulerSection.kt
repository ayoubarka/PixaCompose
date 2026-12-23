package com.pixamob.pixacompose.showcase

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import com.pixamob.pixacompose.components.PixaRulerPicker
import com.pixamob.pixacompose.components.PixaTab
import com.pixamob.pixacompose.components.PixaTabs
import com.pixamob.pixacompose.primitives.PixaText
import com.pixamob.pixacompose.theme.PixaTheme
import kotlin.math.roundToInt

private const val PoundsPerKilo = 2.20462

/** One decimal, always shown, so the number keeps its width while the ruler moves. */
private fun oneDecimal(value: Double): String = (value * 10).roundToInt().let { "${it / 10}.${it % 10}" }

/** The ruler picker: with a unit switch over it, at the end of its range, disabled, and right to left. */
@Composable
fun RulerSection() {
    PixaText("Ruler picker", style = PixaTheme.typography.h3)
    var kilos by remember { mutableDoubleStateOf(12.3) }
    var pounds by remember { mutableStateOf(false) }
    val factor = if (pounds) PoundsPerKilo else 1.0
    val unit = if (pounds) "lb" else "kg"
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(PixaTheme.spacing.sm)) {
        PixaText("${oneDecimal(kilos * factor)} $unit", style = PixaTheme.typography.h1)
        PixaRulerPicker(
            value = kilos * factor,
            onValueChange = { kilos = it / factor },
            valueRange = 0.1..90.0 * factor,
            contentDescription = "Weight",
            valueText = { "${oneDecimal(it)} $unit" },
        )
        PixaTabs {
            PixaTab(selected = !pounds, onClick = { pounds = false }) { PixaText("kg") }
            PixaTab(selected = pounds, onClick = { pounds = true }) { PixaText("lb") }
        }
    }
    PixaText("At the start of its range, and disabled", style = PixaTheme.typography.bodySmall)
    var small by remember { mutableDoubleStateOf(0.0) }
    PixaRulerPicker(small, { small = it }, valueRange = 0.0..5.0, step = 0.25, ticksPerLabel = 4, contentDescription = "Dose")
    PixaRulerPicker(150.0, {}, valueRange = 40.0..220.0, step = 1.0, enabled = false, contentDescription = "Height")
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Row(Modifier.fillMaxWidth()) { PixaText("Right to left", Modifier.weight(1f), textAlign = TextAlign.Start) }
        var length by remember { mutableDoubleStateOf(12.3) }
        PixaRulerPicker(length, { length = it }, valueRange = 0.1..90.0, contentDescription = "Length")
    }
}
