package ru.embtlab.smartprice.core.analytics

import android.app.Application

object AnalyticsManager {
    fun init(application: Application) {}
    fun trackEvent(name: String, params: Map<String, String>? = null) {}
    fun trackYandexAdRevenue(impressionData: Any?, adUnitId: String) {}
}