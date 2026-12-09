package com.example.ads

import android.content.Context
import android.util.Log
import com.example.BuildConfig
import com.google.android.gms.ads.MobileAds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Centralized Google AdMob identifiers and environment selection.
 *
 * - Debug builds (`BuildConfig.USE_TEST_ADS == true`) automatically use Google's official
 *   test Banner Ad Unit ID so development and QA never generate invalid ad traffic.
 * - Release builds (`BuildConfig.USE_TEST_ADS == false`) automatically use the live
 *   production Banner Ad Unit ID configured for Pa'O Calendar.
 */
object AdMobConfig {
    const val APP_ID: String = "ca-app-pub-1696889196958891~5598436172"

    /** Official Google AdMob test Banner Ad Unit ID (Anchored Adaptive Banner). */
    const val TEST_BANNER_AD_UNIT_ID: String = "ca-app-pub-3940256099942544/9214589741"

    /** Live production Banner Ad Unit ID for Pa'O Calendar. */
    const val PRODUCTION_BANNER_AD_UNIT_ID: String = "ca-app-pub-1696889196958891/5841978752"

    /**
     * Controlled by `buildTypes.debug` (`true`) and `buildTypes.release` (`false`) in
     * `app/build.gradle.kts`.
     */
    val useTestAds: Boolean
        get() = BuildConfig.USE_TEST_ADS

    /**
     * Returns the appropriate Banner Ad Unit ID for the current build type.
     */
    fun resolveBannerAdUnitId(useTest: Boolean = useTestAds): String {
        return if (useTest) TEST_BANNER_AD_UNIT_ID else PRODUCTION_BANNER_AD_UNIT_ID
    }
}

/**
 * Thread-safe, crash-resilient initializer for the Google Mobile Ads SDK.
 * Runs off the main thread once per process lifecycle.
 */
object AdMobManager {
    private const val TAG = "AdMobManager"
    private val initStarted = AtomicBoolean(false)
    private val initScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _isInitialized = MutableStateFlow(false)
    val isInitialized: StateFlow<Boolean> = _isInitialized.asStateFlow()

    fun initialize(context: Context) {
        if (!initStarted.compareAndSet(false, true)) return

        val appContext = context.applicationContext
        initScope.launch {
            runCatching {
                MobileAds.initialize(appContext) {
                    _isInitialized.value = true
                }
            }.onFailure { throwable ->
                Log.w(TAG, "AdMob SDK initialization skipped/failed safely: ${throwable.message}")
                _isInitialized.value = false
            }
        }
    }
}
