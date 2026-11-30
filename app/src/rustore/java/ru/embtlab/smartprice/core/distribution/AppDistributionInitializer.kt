package ru.embtlab.smartprice.core.distribution

import android.app.Application
import com.yandex.mobile.ads.common.MobileAds
import ru.embtlab.smartprice.BuildConfig
import ru.embtlab.smartprice.core.ad.AdManager
import ru.embtlab.smartprice.core.analytics.AnalyticsManager

class AppDistributionInitializer : DistributionInitializer {
    override fun initialize(application: Application) {
        AnalyticsManager.init(application)

        if (BuildConfig.DEBUG) {
            MobileAds.enableLogging(true)
        }
        MobileAds.initialize(application) {
            AdManager.onSdkInitialized(application)
        }
    }
}