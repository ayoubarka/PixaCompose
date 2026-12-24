package com.pixamob.pixacompose.primitives

import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentDataType
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.semantics.contentDataType
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics

/**
 * What a text field tells the phone's autofill. Compose offers every field to it, and calls one
 * with a password keyboard a password, so a password manager would open over any form with a time
 * in it. Null keeps the field out; [type] says what the person's own data goes here.
 */
internal fun Modifier.autofill(type: ContentType?): Modifier = semantics {
    if (type == null) contentDataType = ContentDataType.None else contentType = type
}
