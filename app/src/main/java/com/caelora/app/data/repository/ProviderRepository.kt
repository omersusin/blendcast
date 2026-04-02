package com.caelora.app.data.repository

import com.caelora.app.data.local.AppDatabase
import com.caelora.app.data.local.dao.ProviderDao
import com.caelora.app.data.local.entity.ProviderEntity
import com.caelora.app.data.model.Provider
import com.caelora.app.data.remote.pool.ProviderPoolService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProviderRepository @Inject constructor(
    private val providerDao: ProviderDao,
    private val poolService: ProviderPoolService
) {
    val allProviders: Flow<List<Provider>> = providerDao.getAllProviders()
        .map { list -> list.map { it.toProvider() } }

    val enabledProviders: Flow<List<Provider>> = providerDao.getEnabledProviders()
        .map { list -> list.map { it.toProvider() } }

    suspend fun initializeDefaults() {
        if (providerDao.getCount() == 0) {
            providerDao.insertAll(AppDatabase.getDefaultProviders())
        }
    }

    suspend fun addProvider(provider: Provider) {
        providerDao.insert(ProviderEntity.fromProvider(provider))
    }

    suspend fun updateProvider(provider: Provider) {
        providerDao.update(ProviderEntity.fromProvider(provider))
    }

    suspend fun deleteProvider(provider: Provider) {
        providerDao.delete(ProviderEntity.fromProvider(provider))
    }

    suspend fun toggleProvider(provider: Provider) {
        providerDao.setEnabled(provider.id, !provider.isEnabled)
    }

    suspend fun updateApiKey(providerId: String, apiKey: String) {
        providerDao.updateApiKey(providerId, apiKey)
    }

    suspend fun getCommunityProviders(): List<Provider> {
        return poolService.fetchCommunityProviders()
    }
}
