package com.pixamob.pixacompose.showcase

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.components.PixaCard
import com.pixamob.pixacompose.components.PixaTable
import com.pixamob.pixacompose.primitives.PixaText
import com.pixamob.pixacompose.theme.PixaTheme

private val Sizes = listOf("Breed", "Weight", "Height", "Life span", "Coat")
private val Dogs = listOf(
    listOf("Small"),
    listOf("Beagle", "9–11 kg", "33–41 cm", "12–15 years", "Short"),
    listOf("Cavalier King Charles Spaniel", "6–8 kg", "30–33 cm", "9–14 years", "Long, silky, brushed twice a week"),
    listOf("Large"),
    listOf("Labrador", "25–36 kg", "55–62 cm", "11–13 years", "Short, double"),
)

/** What an article needs: text with marks and links inside a line, and a comparison table. */
@Composable
fun ArticleSection() {
    PixaText("Rich text", style = PixaTheme.typography.h3)
    var opened by remember { mutableIntStateOf(0) }
    val link = TextLinkStyles(SpanStyle(fontWeight = FontWeight.Medium, textDecoration = TextDecoration.Underline))
    PixaText(
        buildAnnotatedString {
            append("Feed a puppy ")
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("three times") }
            append(" a day, ")
            withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append("always") }
            append(" at the same hours. See the ")
            withLink(LinkAnnotation.Clickable("guide", link) { opened++ }) { append("feeding guide") }
            append(" (opened $opened times).")
        },
    )

    PixaText("Table", style = PixaTheme.typography.h3)
    PixaCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(0.dp)) {
        PixaTable(
            columns = Sizes.size,
            rows = Dogs.size,
            header = { PixaText(Sizes[it]) },
            isSection = { Dogs[it].size == 1 },
        ) { row, column -> PixaText(Dogs[row][column]) }
    }
    PixaCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(0.dp)) {
        PixaTable(columns = 2, rows = 2, header = { PixaText(listOf("Sign", "What to do")[it]) }) { row, column ->
            PixaText(listOf(listOf("Scratching", "Check for fleas"), listOf("Limping", "Rest, then see the vet"))[row][column])
        }
    }
}
