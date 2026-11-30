package ru.embtlab.smartprice.core.distribution

import android.app.Application
import com.yandex.mobile.ads.common.YandexAds
import ru.embtlab.smartprice.BuildConfig
import ru.embtlab.smartprice.core.ad.AdManager
import ru.embtlab.smartprice.core.analytics.AnalyticsManager

class AppDistributionInitializer : DistributionInitializer {
    override fun initialize(application: Application) {
        AnalyticsManager.init(application)

        if (BuildConfig.DEBUG) {
            YandexAds.enableLogging(true)
        }
        YandexAds.initialize(application) {
            AdManager.onSdkInitialized(application)
        }
    }
}