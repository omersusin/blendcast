package com.caelora.app.data.model

import kotlinx.serialization.Serializable

@Serializable
data class City(
    val name: String = "",
    val country: String = "",
    val state: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val timezone: String = ""
) {
    val displayName: String
        get() = buildString {
            append(name)
            if (state.isNotEmpty()) append(", $state")
            if (country.isNotEmpty()) append(", $country")
        }
}
