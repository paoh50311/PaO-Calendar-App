package com.example.ui.components

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.ads.AdMobConfig
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError

private const val TAG = "AdMobBannerBar"
private const val FALLBACK_BANNER_HEIGHT_DP = 50

private sealed interface BannerAdLoadState {
    data object Loading : BannerAdLoadState
    data object Loaded : BannerAdLoadState
    data object Failed : BannerAdLoadState
}

/**
 * Anchored bottom Google AdMob banner slot designed for Compose.
 *
 * - Dynamically computes an anchored adaptive banner width from the container width.
 * - Shows a clean, unobtrusive placeholder area while loading (preventing layout jumps).
 * - Smoothly collapses to zero height if offline or if ad loading fails.
 * - Catches any SDK/Play Services exceptions so the calendar app never crashes.
 * - Properly forwards pause/resume/destroy lifecycle events to avoid memory leaks.
 */
@Composable
fun AdMobBannerBar(
    isSdkInitialized: Boolean,
    modifier: Modifier = Modifier,
    adUnitId: String = AdMobConfig.resolveBannerAdUnitId()
) {
    val isPreview = LocalInspectionMode.current
    val bannerAccessibilityLabel = stringResource(R.string.cd_ad_banner)

    if (isPreview) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(FALLBACK_BANNER_HEIGHT_DP.dp)
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .testTag("admob_banner_container"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "AdMob Banner Preview",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var retryToken by remember { mutableIntStateOf(0) }
    var loadState by remember(adUnitId, retryToken) {
        mutableStateOf<BannerAdLoadState>(
            if (isNetworkAvailable(context)) BannerAdLoadState.Loading else BannerAdLoadState.Failed
        )
    }

    // Re-attempt loading gracefully when the user returns to the app after coming back online.
    DisposableEffect(lifecycleOwner, isSdkInitialized) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME &&
                isSdkInitialized &&
                loadState == BannerAdLoadState.Failed &&
                isNetworkAvailable(context)
            ) {
                retryToken++
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    if (!isSdkInitialized) {
        return
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = bannerAccessibilityLabel }
            .testTag("admob_banner_container")
    ) {
        val availableWidthDp = maxWidth.value.toInt().coerceAtLeast(320)

        val adSize = remember(availableWidthDp) {
            resolveCompactAdaptiveAdSize(context, availableWidthDp)
        }
        val expectedHeightDp = remember(adSize) {
            adSize.height.takeIf { it > 0 } ?: FALLBACK_BANNER_HEIGHT_DP
        }

        val adView = remember(adUnitId, adSize, retryToken) {
            if (!isNetworkAvailable(context)) {
                null
            } else {
                runCatching {
                    AdView(context).apply {
                        this.adUnitId = adUnitId
                        setAdSize(adSize)
                        adListener = object : AdListener() {
                            override fun onAdLoaded() {
                                loadState = BannerAdLoadState.Loaded
                            }

                            override fun onAdFailedToLoad(error: LoadAdError) {
                                Log.d(TAG, "Banner failed to load (${error.code}): ${error.message}")
                                loadState = BannerAdLoadState.Failed
                            }
                        }
                    }
                }.onFailure { throwable ->
                    Log.w(TAG, "Unable to create AdView safely: ${throwable.message}")
                    loadState = BannerAdLoadState.Failed
                }.getOrNull()
            }
        }

        LaunchedEffect(adView) {
            if (adView != null) {
                runCatching {
                    adView.loadAd(AdRequest.Builder().build())
                }.onFailure { throwable ->
                    Log.w(TAG, "Banner loadAd failed safely: ${throwable.message}")
                    loadState = BannerAdLoadState.Failed
                }
            }
        }

        DisposableEffect(adView, lifecycleOwner) {
            if (adView == null) {
                return@DisposableEffect onDispose { }
            }
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> runCatching { adView.resume() }
                    Lifecycle.Event.ON_PAUSE -> runCatching { adView.pause() }
                    else -> Unit
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
                runCatching { adView.destroy() }
            }
        }

        val showSlot = adView != null && loadState != BannerAdLoadState.Failed

        AnimatedVisibility(
            visible = showSlot,
            enter = expandVertically(expandFrom = Alignment.Bottom) + fadeIn(),
            exit = shrinkVertically(shrinkTowards = Alignment.Bottom) + fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.92f)),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(expectedHeightDp.dp)
                        .padding(vertical = 0.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (adView != null) {
                        AndroidView(
                            factory = {
                                (adView.parent as? android.view.ViewGroup)?.removeView(adView)
                                adView
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .alpha(if (loadState == BannerAdLoadState.Loaded) 1f else 0f)
                        )
                    }
                }
            }
        }
    }
}

@Suppress("DEPRECATION")
private fun resolveCompactAdaptiveAdSize(context: Context, widthDp: Int): AdSize {
    return runCatching {
        val adaptive = AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, widthDp)
        if (adaptive.height > 0 && adaptive.height <= 90) adaptive else AdSize.BANNER
    }.getOrElse {
        AdSize.BANNER
    }
}

private fun isNetworkAvailable(context: Context): Boolean {
    return runCatching {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(network) ?: return false
        capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }.getOrDefault(false)
}
