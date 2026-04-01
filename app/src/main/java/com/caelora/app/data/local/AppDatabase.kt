package com.caelora.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.caelora.app.data.local.dao.ProviderDao
import com.caelora.app.data.local.entity.ProviderEntity
import com.caelora.app.util.Constants

@Database(
    entities = [ProviderEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun providerDao(): ProviderDao

    companion object {
        fun getDefaultProviders(): List<ProviderEntity> = listOf(
            ProviderEntity(
                name = "Open-Meteo",
                url = Constants.OPEN_METEO_URL,
                type = "JSON_API",
                isDefault = true,
                isUserAdded = false
            ),
            ProviderEntity(
                name = "wttr.in",
                url = Constants.WTTR_URL,
                type = "JSON_API",
                isDefault = true,
                isUserAdded = false
            ),
            ProviderEntity(
                name = "Yr.no (MET Norway)",
                url = Constants.YR_NO_URL,
                type = "JSON_API",
                isDefault = true,
                isUserAdded = false
            )
        )
    }
}
