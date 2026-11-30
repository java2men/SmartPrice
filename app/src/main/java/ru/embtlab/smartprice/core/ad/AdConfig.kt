package ru.embtlab.smartprice.core.ad

import ru.embtlab.smartprice.BuildConfig

object AdConfig {
    val YANDEX_BANNER_COMPARE_BLOCK_ID: String = if (BuildConfig.ADS_ENABLED) BuildConfig.YANDEX_BANNER_COMPARE_BLOCK_ID else ""

    val isBannerEnabled: Boolean
        get() = BuildConfig.ADS_ENABLED && YANDEX_BANNER_COMPARE_BLOCK_ID.isNotBlank()
}
