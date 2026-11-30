package ru.embtlab.smartprice.core.ui.components.ad

import android.view.ViewGroup
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.viewinterop.AndroidView
import ru.embtlab.smartprice.core.ad.AdConfig
import ru.embtlab.smartprice.core.ad.AdManager

@Composable
fun AppBannerAd(
    modifier: Modifier = Modifier,
    adUnitId: String = AdConfig.YANDEX_BANNER_COMPARE_BLOCK_ID,
    maxHeightDp: Int = 50,
    onAdLoaded: () -> Unit = {},
    onAdFailed: (String) -> Unit = {}
) {
    if (!AdConfig.isBannerEnabled || adUnitId.isBlank()) return

    val density = LocalDensity.current
    val containerWidthPx = LocalWindowInfo.current.containerSize.width
    val screenWidthDp = with(density) { containerWidthPx.toDp().value.toInt() }.coerceAtLeast(320)

    val isSdkInitialized by AdManager.isSdkInitialized.collectAsState()
    val isBannerReady by AdManager.isBannerReady.collectAsState()

    val bannerView = remember(isSdkInitialized, screenWidthDp, maxHeightDp) {
        if (isSdkInitialized) {
            AdManager.getOrCreateBannerView(widthDp = screenWidthDp, maxHeightDp = maxHeightDp)
        } else {
            null
        }
    }

    LaunchedEffect(isBannerReady) {
        if (isBannerReady) {
            onAdLoaded()
        }
    }

    if (isBannerReady && bannerView != null) {
        AndroidView(
            modifier = modifier.fillMaxWidth(),
            factory = {
                (bannerView.parent as? ViewGroup)?.removeView(bannerView)
                bannerView
            }
        )
    }
}
