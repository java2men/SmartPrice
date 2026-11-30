package ru.embtlab.smartprice.core.ui.components.ad

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun AppBannerAd(
    modifier: Modifier = Modifier,
    adUnitId: String = "",
    onAdLoaded: () -> Unit = {},
    onAdFailed: (String) -> Unit = {}
) {
    // Заглушка для свободной сборки без рекламы
}
