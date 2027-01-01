package com.pixamob.pixacompose.components

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import kotlin.test.Test
import kotlin.test.assertEquals

class CapitalLetterTest {
    @Test
    fun textStartsWithACapitalUnlessTheCallerChose() {
        assertEquals(KeyboardCapitalization.Sentences, KeyboardOptions.Default.startingWithCapital().capitalization)
        val code = KeyboardOptions(capitalization = KeyboardCapitalization.Characters)
        assertEquals(code, code.startingWithCapital())
        val none = KeyboardOptions(capitalization = KeyboardCapitalization.None)
        assertEquals(none, none.startingWithCapital())
        val email = KeyboardOptions(keyboardType = KeyboardType.Email)
        assertEquals(email, email.startingWithCapital())
    }
}
