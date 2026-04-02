package com.caelora.app.di

import com.caelora.app.data.remote.adapter.AiScrapingAdapter
import com.caelora.app.data.remote.adapter.GenericAdapter
import com.caelora.app.data.remote.adapter.OpenMeteoAdapter
import com.caelora.app.data.remote.adapter.OpenWeatherAdapter
import com.caelora.app.data.remote.adapter.VisualCrossingAdapter
import com.caelora.app.data.remote.adapter.WeatherApiAdapter
import com.caelora.app.data.remote.adapter.WeatherProviderAdapter
import com.caelora.app.data.remote.adapter.WttrAdapter
import com.caelora.app.data.remote.adapter.YrNoAdapter
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
abstract class AdapterModule {
    @Binds @IntoSet abstract fun openMeteo(a: OpenMeteoAdapter): WeatherProviderAdapter
    @Binds @IntoSet abstract fun wttr(a: WttrAdapter): WeatherProviderAdapter
    @Binds @IntoSet abstract fun yrNo(a: YrNoAdapter): WeatherProviderAdapter
    @Binds @IntoSet abstract fun weatherApi(a: WeatherApiAdapter): WeatherProviderAdapter
    @Binds @IntoSet abstract fun openWeather(a: OpenWeatherAdapter): WeatherProviderAdapter
    @Binds @IntoSet abstract fun visualCrossing(a: VisualCrossingAdapter): WeatherProviderAdapter
    @Binds @IntoSet abstract fun aiScraping(a: AiScrapingAdapter): WeatherProviderAdapter
    @Binds @IntoSet abstract fun generic(a: GenericAdapter): WeatherProviderAdapter
}
