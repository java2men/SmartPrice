package ru.embtlab.smartprice.core.ad

import ru.embtlab.smartprice.BuildConfig

object AdConfig {
    const val YANDEX_BANNER_ID: String = BuildConfig.YANDEX_BANNER_ID

    val isBannerEnabled: Boolean
        get() = BuildConfig.ADS_ENABLED && YANDEX_BANNER_ID.isNotBlank()
}