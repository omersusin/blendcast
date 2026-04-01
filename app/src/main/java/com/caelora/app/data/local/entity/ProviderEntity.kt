package com.caelora.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.caelora.app.data.model.Provider
import com.caelora.app.data.model.ProviderType

@Entity(tableName = "providers")
data class ProviderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val url: String,
    val type: String,
    val isEnabled: Boolean = true,
    val isDefault: Boolean = false,
    val isUserAdded: Boolean = false,
    val addedAt: Long = System.currentTimeMillis()
) {
    fun toProvider(): Provider = Provider(
        id = id,
        name = name,
        url = url,
        type = try { ProviderType.valueOf(type) } catch (e: Exception) { ProviderType.JSON_API },
        isEnabled = isEnabled,
        isDefault = isDefault,
        isUserAdded = isUserAdded,
        addedAt = addedAt
    )

    companion object {
        fun fromProvider(provider: Provider): ProviderEntity = ProviderEntity(
            id = provider.id,
            name = provider.name,
            url = provider.url,
            type = provider.type.name,
            isEnabled = provider.isEnabled,
            isDefault = provider.isDefault,
            isUserAdded = provider.isUserAdded,
            addedAt = provider.addedAt
        )
    }
}
