package ru.embtlab.smartprice.core.ad

import android.app.Application
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object AdManager {
    val isSdkInitialized: StateFlow<Boolean> = MutableStateFlow(false).asStateFlow()
    val isBannerReady: StateFlow<Boolean> = MutableStateFlow(false).asStateFlow()

    fun onSdkInitialized(application: Application) {}
    fun preloadBanner() {}
}
