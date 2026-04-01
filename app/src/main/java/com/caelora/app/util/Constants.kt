package com.caelora.app.util

object Constants {
    // AI base URLs
    const val OPENROUTER_BASE_URL = "https://openrouter.ai/api/v1/"
    const val GROQ_BASE_URL = "https://api.groq.com/openai/v1/"
    const val GEMINI_BASE_URL = "https://generativelanguage.googleapis.com/v1beta/"

    // Default AI models
    const val DEFAULT_OPENROUTER_MODEL = "google/gemini-2.0-flash-exp:free"
    const val DEFAULT_GROQ_MODEL = "llama-3.3-70b-versatile"
    const val DEFAULT_GEMINI_MODEL = "gemini-2.0-flash"

    // Weather provider URLs
    const val OPEN_METEO_URL = "https://api.open-meteo.com/v1/forecast?latitude={lat}&longitude={lon}&current=temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m,wind_direction_10m,surface_pressure,cloud_cover,uv_index,dew_point_2m&hourly=temperature_2m,weather_code,precipitation_probability,relative_humidity_2m,wind_speed_10m&daily=temperature_2m_max,temperature_2m_min,weather_code,precipitation_probability_max,sunrise,sunset&timezone=auto&forecast_days=7"

    const val WTTR_URL = "https://wttr.in/{city}?format=j1"

    const val YR_NO_URL = "https://api.met.no/weatherapi/locationforecast/2.0/compact?lat={lat}&lon={lon}"

    // Community provider pool
    const val PROVIDER_POOL_URL = "https://raw.githubusercontent.com/omersusin/caelora/main/provider-pool.json"

    // Geocoding (Open-Meteo free geocoding)
    const val GEOCODING_URL = "https://geocoding-api.open-meteo.com/v1/search?name={query}&count=10&language=en&format=json"

    // Misc
    const val DATABASE_NAME = "caelora_db"
    const val PREFERENCES_NAME = "caelora_preferences"
    const val WEATHER_CACHE_DURATION_MS = 15 * 60 * 1000L // 15 minutes
    const val YR_NO_USER_AGENT = "Caelora/1.0 github.com/omersusin/caelora"
}
