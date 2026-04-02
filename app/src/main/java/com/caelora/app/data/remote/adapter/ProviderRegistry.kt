package com.caelora.app.data.remote.adapter

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProviderRegistry @Inject constructor(
    adapters: Set<@JvmSuppressWildcards WeatherProviderAdapter>
) {
    private val map = adapters.associateBy { it.providerId }

    fun get(id: String): WeatherProviderAdapter? = map[id]

    fun getAll(): List<WeatherProviderAdapter> = map.values.toList()

    fun has(id: String): Boolean = map.containsKey(id)
}
