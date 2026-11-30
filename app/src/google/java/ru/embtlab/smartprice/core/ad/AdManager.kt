package ru.embtlab.smartprice.core.ad

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.util.Log
import com.yandex.mobile.ads.banner.BannerAdEventListener
import com.yandex.mobile.ads.banner.BannerAdSize
import com.yandex.mobile.ads.banner.BannerAdView
import com.yandex.mobile.ads.common.AdRequest
import com.yandex.mobile.ads.common.AdRequestError
import com.yandex.mobile.ads.common.ImpressionData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

object AdManager {
    private const val TAG = "AdManager"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _isSdkInitialized = MutableStateFlow(false)
    val isSdkInitialized: StateFlow<Boolean> = _isSdkInitialized.asStateFlow()

    private val _isBannerReady = MutableStateFlow(false)
    val isBannerReady: StateFlow<Boolean> = _isBannerReady.asStateFlow()

    private var appContext: Application? = null
    private var preloadedBannerView: BannerAdView? = null
    private var isLoading = false
    private var retryAttempt = 0
    private var retryJob: Job? = null
    private var isNetworkCallbackRegistered = false

    fun onSdkInitialized(application: Application) {
        appContext = application
        _isSdkInitialized.value = true
        registerNetworkObserver(application)
        preloadBanner()
    }

    fun getOrCreateBannerView(widthDp: Int, maxHeightDp: Int = 50): BannerAdView? {
        val context = appContext ?: return null
        if (!AdConfig.isBannerEnabled) return null

        val existing = preloadedBannerView
        if (existing != null) return existing

        val safeWidth = widthDp.coerceAtLeast(320)
        val newBanner = BannerAdView(context).apply {
            setAdUnitId(AdConfig.YANDEX_BANNER_COMPARE_BLOCK_ID)
            setAdSize(BannerAdSize.inlineSize(context, safeWidth, maxHeightDp))
            setBannerAdEventListener(object : BannerAdEventListener {
                override fun onAdLoaded() {
                    Log.d(TAG, "Баннер РСЯ предзагружен и готов к показу")
                    isLoading = false
                    retryAttempt = 0
                    retryJob?.cancel()
                    _isBannerReady.value = true
                }

                override fun onAdFailedToLoad(error: AdRequestError) {
                    Log.w(TAG, "Не удалось загрузить баннер РСЯ: ${error.description} (код: ${error.code})")
                    isLoading = false
                    // Если баннер ещё ни разу не был загружен — прячем контейнер и планируем повтор
                    if (!_isBannerReady.value) {
                        scheduleRetry()
                    }
                }

                override fun onAdClicked() {}
                override fun onLeftApplication() {}
                override fun onReturnedToApplication() {}
                override fun onImpression(impressionData: ImpressionData?) {
                    Log.d(TAG, "Засчитан показ баннера РСЯ")
                }
            })
        }

        preloadedBannerView = newBanner
        requestAdLoad()
        return newBanner
    }

    fun preloadBanner() {
        val context = appContext ?: return
        if (!AdConfig.isBannerEnabled || !_isSdkInitialized.value) return

        val density = context.resources.displayMetrics.density.coerceAtLeast(1f)
        val screenWidthDp = (context.resources.displayMetrics.widthPixels / density).toInt().coerceAtLeast(320)

        getOrCreateBannerView(widthDp = screenWidthDp, maxHeightDp = 50)
        if (!_isBannerReady.value) {
            requestAdLoad()
        }
    }

    private fun requestAdLoad() {
        val banner = preloadedBannerView ?: return
        if (isLoading || !_isSdkInitialized.value) return

        isLoading = true
        Log.d(TAG, "Отправка запроса на загрузку баннера РСЯ...")
        banner.loadAd(AdRequest.Builder().build())
    }

    private fun scheduleRetry() {
        if (retryJob?.isActive == true) return
        val backoffSeconds = when (retryAttempt) {
            0 -> 5L
            1 -> 15L
            2 -> 30L
            else -> 60L
        }
        retryAttempt++
        retryJob = scope.launch {
            Log.d(TAG, "Повторная попытка загрузки баннера через $backoffSeconds сек...")
            delay(backoffSeconds * 1000L)
            requestAdLoad()
        }
    }

    private fun registerNetworkObserver(context: Context) {
        if (isNetworkCallbackRegistered) return
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return

        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        runCatching {
            cm.registerNetworkCallback(request, object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    // Сеть появилась или пользователь отключил/переключил VPN
                    scope.launch {
                        if (!_isBannerReady.value) {
                            Log.d(TAG, "Сеть восстановлена — перезапускаем загрузку баннера РСЯ")
                            retryAttempt = 0
                            retryJob?.cancel()
                            delay(1000L) // Даём 1 сек на стабилизацию DNS после смены сети/VPN
                            requestAdLoad()
                        }
                    }
                }

                override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                    // Срабатывает при отключении VPN-транспорта (TRANSPORT_VPN исчезает)
                    val hasVpn = capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
                    if (!hasVpn && !_isBannerReady.value) {
                        scope.launch {
                            retryAttempt = 0
                            retryJob?.cancel()
                            requestAdLoad()
                        }
                    }
                }
            })
            isNetworkCallbackRegistered = true
        }
    }
}
