package com.pixamob.pixacompose.showcase

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.autofill.ContentDataType
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsConfiguration
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.unit.Density
import androidx.compose.ui.use
import com.pixamob.pixacompose.components.PixaCodeInput
import com.pixamob.pixacompose.components.PixaInput
import com.pixamob.pixacompose.components.PixaTextarea
import com.pixamob.pixacompose.components.PixaTimeInput
import com.pixamob.pixacompose.styles.PixaStyles
import com.pixamob.pixacompose.theme.PixaTheme
import kotlin.test.Test
import kotlin.test.assertEquals

/** What text fields tell the phone's autofill. */
@OptIn(ExperimentalComposeUiApi::class)
class AutofillTest {
    private fun fields(content: @Composable () -> Unit): List<SemanticsConfiguration> =
        ImageComposeScene(width = 800, height = 800, density = Density(2f)) {
            PixaTheme(style = PixaStyles.Minimal) { Column { content() } }
        }.use { scene ->
            scene.render()
            fun all(node: SemanticsNode): List<SemanticsNode> = listOf(node) + node.children.flatMap(::all)
            scene.semanticsOwners.flatMap { all(it.unmergedRootSemanticsNode) }.map { it.config }.filter { SemanticsActions.SetText in it }
        }

    @Test
    fun fieldsStayOutOfAutofill() {
        val found = fields {
            PixaInput("", {})
            PixaTextarea("", {})
            PixaCodeInput("", {})
            PixaTimeInput(null, {})
        }
        assertEquals(5, found.size)
        found.forEach {
            assertEquals(ContentDataType.None, it.getOrNull(SemanticsProperties.ContentDataType))
            assertEquals(null, it.getOrNull(SemanticsProperties.ContentType))
        }
    }

    @Test
    fun aFieldCanAskForAutofill() {
        val email = fields { PixaInput("", {}, autofill = ContentType.EmailAddress) }.single()
        assertEquals(ContentType.EmailAddress, email.getOrNull(SemanticsProperties.ContentType))
    }
}
