package ru.embtlab.smartprice.core.ui.components.ad

import android.util.Log
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.viewinterop.AndroidView
import com.yandex.mobile.ads.banner.BannerAdEventListener
import com.yandex.mobile.ads.banner.BannerAdSize
import com.yandex.mobile.ads.banner.BannerAdView
import com.yandex.mobile.ads.common.AdRequest
import com.yandex.mobile.ads.common.AdRequestError
import com.yandex.mobile.ads.common.ImpressionData
import ru.embtlab.smartprice.core.ad.AdConfig

private const val TAG = "AppBannerAd"

@Composable
fun AppBannerAd(
    modifier: Modifier = Modifier,
    adUnitId: String = AdConfig.YANDEX_BANNER_COMPARE_BLOCK_ID,
    maxHeightDp: Int = 50,
    onAdLoaded: () -> Unit = {},
    onAdFailed: (String) -> Unit = {}
) {
    if (!AdConfig.isBannerEnabled || adUnitId.isBlank()) return

    val context = LocalContext.current
    val density = LocalDensity.current
    val containerWidthPx = LocalWindowInfo.current.containerSize.width
    val screenWidthDp = with(density) { containerWidthPx.toDp().value.toInt() }.coerceAtLeast(320)

    var isAdLoaded by remember { mutableStateOf(false) }

    val bannerView = remember(adUnitId, screenWidthDp, maxHeightDp) {
        BannerAdView(context).apply {
            setAdUnitId(adUnitId)
            setAdSize(BannerAdSize.inlineSize(context, screenWidthDp, maxHeightDp))
            setBannerAdEventListener(object : BannerAdEventListener {
                override fun onAdLoaded() {
                    Log.d(TAG, "Баннер РСЯ успешно загружен")
                    isAdLoaded = true
                    onAdLoaded()
                }

                override fun onAdFailedToLoad(error: AdRequestError) {
                    Log.e(TAG, "Ошибка загрузки РСЯ: ${error.description} (${error.code})")
                    isAdLoaded = false
                    onAdFailed(error.description)
                }

                override fun onAdClicked() {}
                override fun onLeftApplication() {}
                override fun onReturnedToApplication() {}
                override fun onImpression(impressionData: ImpressionData?) {
                    Log.d(TAG, "Засчитан показ баннера РСЯ")
                }
            })
            loadAd(AdRequest.Builder().build())
        }
    }

    DisposableEffect(bannerView) {
        onDispose {
            bannerView.destroy()
        }
    }

    if (isAdLoaded) {
        AndroidView(
            modifier = modifier.fillMaxWidth(),
            factory = { bannerView }
        )
    }
}
