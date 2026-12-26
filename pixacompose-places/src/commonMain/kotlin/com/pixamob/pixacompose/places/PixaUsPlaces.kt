package com.pixamob.pixacompose.places

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import com.pixamob.pixacompose.components.PixaPlaces
import com.pixamob.pixacompose.components.PixaRegion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * The 50 states of the United States and Washington DC, with their cities and ZIP codes, from
 * GeoNames. Its licence, CC BY 4.0, asks the app to name it: show [PixaPlacesCredit] where the
 * app lists its licences.
 *
 * Reading the list takes a moment, once: get it with [rememberPixaUsPlaces], or first touch it
 * off the main thread.
 */
public val PixaUsPlaces: PixaPlaces by lazy { PlaceList(PixaRegion("US", "United States"), postalCodeLength = 5, UsPlaceData) }

/** [PixaUsPlaces], or null for the moment it is being read. */
@Composable
public fun rememberPixaUsPlaces(): PixaPlaces? {
    val places by produceState<PixaPlaces?>(null) { value = withContext(Dispatchers.Default) { PixaUsPlaces.also { it.countries } } }
    return places
}

public const val PixaPlacesCredit: String = "Cities and postal codes: GeoNames (www.geonames.org), CC BY 4.0"
