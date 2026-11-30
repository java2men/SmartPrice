package ru.embtlab.smartprice.core.analytics

import ru.embtlab.smartprice.BuildConfig

object AnalyticsConfig {
    val APPMETRICA_API_KEY: String = BuildConfig.APPMETRICA_API_KEY

    val isTrackerEnabled: Boolean
        get() = APPMETRICA_API_KEY.isNotBlank()
}
