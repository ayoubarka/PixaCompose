package com.pixamob.pixacompose.showcase

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.pixamob.pixacompose.components.PixaPlace
import com.pixamob.pixacompose.components.PixaPlaceErrors
import com.pixamob.pixacompose.components.PixaPlaceFields
import com.pixamob.pixacompose.places.PixaUsPlaces
import com.pixamob.pixacompose.primitives.PixaText
import com.pixamob.pixacompose.theme.PixaTheme

@Composable
fun PlacesSection() {
    PixaText("Place fields", style = PixaTheme.typography.h3)
    var empty by remember { mutableStateOf(PixaPlace(country = "US")) }
    PixaPlaceFields(empty, { empty = it }, PixaUsPlaces)

    PixaText("A ZIP code of another city", style = PixaTheme.typography.h3)
    var mixed by remember { mutableStateOf(PixaPlace("US", "NY", "Brooklyn", "10001")) }
    PixaPlaceFields(mixed, { mixed = it }, PixaUsPlaces)

    PixaText("Not filled in", style = PixaTheme.typography.h3)
    var wrong by remember { mutableStateOf(PixaPlace("US", "TX", "", "00000")) }
    PixaPlaceFields(wrong, { wrong = it }, PixaUsPlaces, errors = PixaPlaceErrors(city = "Choose a city."))
}
