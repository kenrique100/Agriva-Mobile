package com.example.data.config

import com.example.BuildConfig

data class IntegrationSecretStatus(
    val title: String,
    val envKey: String,
    val purpose: String,
    val isConfigured: Boolean
)

object AppSecrets {
    private val weatherApiKey: String
        get() = BuildConfig.AGRIVA_WEATHER_API_KEY

    private fun isRealSecret(value: String, placeholder: String): Boolean {
        val trimmed = value.trim()
        return trimmed.isNotEmpty() && trimmed != placeholder && !trimmed.startsWith("MY_")
    }

    val isWeatherKeyConfigured: Boolean
        get() = isRealSecret(weatherApiKey, "MY_AGRIVA_WEATHER_API_KEY")

    /**
     * Exposes only presence/status metadata for non-payment integrations without leaking key values.
     */
    fun integrationStatuses(): List<IntegrationSecretStatus> = listOf(
        IntegrationSecretStatus(
            title = "Field Weather & Irrigation Alerts",
            envKey = "AGRIVA_WEATHER_API_KEY",
            purpose = "Rainfall forecasts for crop planting and pond oxygen advisories",
            isConfigured = isWeatherKeyConfigured
        )
    )

    internal fun requireWeatherQueryKey(): String? {
        return if (isWeatherKeyConfigured) weatherApiKey else null
    }
}
