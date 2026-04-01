package com.caelora.app.data.model

import kotlinx.serialization.Serializable

@Serializable
enum class ProviderType {
    JSON_API,
    SCRAPING
}

@Serializable
data class Provider(
    val id: Long = 0L,
    val name: String = "",
    val url: String = "",
    val type: ProviderType = ProviderType.JSON_API,
    val isEnabled: Boolean = true,
    val isDefault: Boolean = false,
    val isUserAdded: Boolean = false,
    val addedAt: Long = System.currentTimeMillis()
)
