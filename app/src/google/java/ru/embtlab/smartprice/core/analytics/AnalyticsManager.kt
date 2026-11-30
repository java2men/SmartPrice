package ru.embtlab.smartprice.core.analytics

import android.app.Application
import android.util.Log
import com.yandex.mobile.ads.common.ImpressionData
import io.appmetrica.analytics.AdRevenue
import io.appmetrica.analytics.AdType
import io.appmetrica.analytics.AppMetrica
import io.appmetrica.analytics.AppMetricaConfig
import org.json.JSONObject
import ru.embtlab.smartprice.BuildConfig
import java.math.BigDecimal
import java.util.Currency

object AnalyticsManager {
    private const val TAG = "AnalyticsManager"

    fun init(application: Application) {
        if (!AnalyticsConfig.isTrackerEnabled) {
            Log.d(TAG, "AppMetrica отключена: APPMETRICA_API_KEY пустой")
            return
        }

        val configBuilder = AppMetricaConfig.newConfigBuilder(AnalyticsConfig.APPMETRICA_API_KEY)
            .withCrashReporting(true)
            .withNativeCrashReporting(true)
            .withAnrMonitoring(true)
            .withSessionsAutoTrackingEnabled(true)
            .withAppEnvironmentValue("store", BuildConfig.FLAVOR)

        if (BuildConfig.DEBUG) {
            configBuilder.withLogs()
        }

        AppMetrica.activate(application, configBuilder.build())
        AppMetrica.enableActivityAutoTracking(application)
        Log.d(TAG, "AppMetrica успешно инициализирована (store=${BuildConfig.FLAVOR})")
    }

    fun trackEvent(name: String, params: Map<String, String>? = null) {
        if (!AnalyticsConfig.isTrackerEnabled) return
        if (!params.isNullOrEmpty()) {
            AppMetrica.reportEvent(name, params)
        } else {
            AppMetrica.reportEvent(name)
        }
    }

    fun trackYandexAdRevenue(impressionData: ImpressionData?, adUnitId: String) {
        if (!AnalyticsConfig.isTrackerEnabled || impressionData == null) return
        runCatching {
            val json = JSONObject(impressionData.rawData)
            val revenueStr = json.optString("revenueUSD").ifBlank { json.optString("revenue") }
            val currencyCode = json.optString("currency", "USD").ifBlank { "USD" }
            val revenueValue = revenueStr.toBigDecimalOrNull() ?: BigDecimal.ZERO

            val adRevenue = AdRevenue.newBuilder(revenueValue, Currency.getInstance(currencyCode))
                .withAdNetwork("yandex")
                .withAdType(AdType.BANNER)
                .withAdUnitId(adUnitId)
                .withPayload(mapOf("store" to BuildConfig.FLAVOR, "raw" to impressionData.rawData))
                .build()

            AppMetrica.reportAdRevenue(adRevenue)
            Log.d(TAG, "Отправлен AdRevenue в AppMetrica: $revenueValue $currencyCode")
        }.onFailure { e ->
            Log.w(TAG, "Не удалось распарсить ImpressionData для AdRevenue", e)
        }
    }
}
