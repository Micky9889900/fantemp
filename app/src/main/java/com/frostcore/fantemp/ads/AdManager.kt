package com.frostcore.fantemp.ads

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Manages UMP consent, App Open, Interstitial (on leaving tool screens, 50s cap),
 * and Rewarded ads (unlock 24h history / detailed report).
 */
object AdManager {
    private lateinit var appContext: Context
    private val initialized = AtomicBoolean(false)
    private var consentInfo: ConsentInformation? = null

    private val _ready = MutableStateFlow(false)
    val ready: StateFlow<Boolean> = _ready

    private val _privacyOptionsRequired = MutableStateFlow(false)
    val privacyOptionsRequired: StateFlow<Boolean> = _privacyOptionsRequired

    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null
    private var appOpenAd: AppOpenAd? = null
    private var appOpenLoadedAtMs: Long = 0L
    private var lastInterstitialShownMs: Long = 0L
    private var lastAppOpenShownMs: Long = 0L
    private var isShowingFullScreen: Boolean = false

    fun attach(context: Context) {
        appContext = context.applicationContext
    }

    fun requestConsentAndInit(activity: Activity) {
        if (!::appContext.isInitialized) appContext = activity.applicationContext
        val params = ConsentRequestParameters.Builder().build()
        val info = UserMessagingPlatform.getConsentInformation(activity)
        consentInfo = info
        info.requestConsentInfoUpdate(
            activity,
            params,
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) {
                    _privacyOptionsRequired.value =
                        info.privacyOptionsRequirementStatus == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
                    if (info.canRequestAds()) initSdk()
                }
            },
            {
                if (info.canRequestAds()) initSdk()
            }
        )
        if (info.canRequestAds()) initSdk()
    }

    fun showPrivacyOptions(activity: Activity) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity) {
            _privacyOptionsRequired.value =
                consentInfo?.privacyOptionsRequirementStatus == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
        }
    }

    private fun initSdk() {
        if (!initialized.compareAndSet(false, true)) return
        runCatching {
            MobileAds.initialize(appContext) {
                _ready.value = true
                preloadInterstitial()
                preloadRewarded()
                preloadAppOpen()
            }
        }
    }

    fun preloadInterstitial() {
        if (!_ready.value || interstitialAd != null) return
        InterstitialAd.load(
            appContext,
            AdConfig.INTERSTITIAL,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) { interstitialAd = ad }
                override fun onAdFailedToLoad(error: LoadAdError) { interstitialAd = null }
            }
        )
    }

    /**
     * Shown ONLY when the user leaves a tool screen on the way back, never on open.
     * Enforces a 50-second cooldown cap.
     */
    fun maybeShowInterstitialOnLeaveTool(activity: Activity, onDone: () -> Unit = {}) {
        val now = System.currentTimeMillis()
        val ad = interstitialAd
        if (ad == null || isShowingFullScreen || now - lastInterstitialShownMs < AdConfig.INTERSTITIAL_COOLDOWN_MS) {
            preloadInterstitial()
            onDone()
            return
        }
        isShowingFullScreen = true
        interstitialAd = null
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                isShowingFullScreen = false
                lastInterstitialShownMs = System.currentTimeMillis()
                preloadInterstitial()
                onDone()
            }
            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                isShowingFullScreen = false
                preloadInterstitial()
                onDone()
            }
        }
        ad.show(activity)
    }

    fun preloadRewarded() {
        if (!_ready.value || rewardedAd != null) return
        RewardedAd.load(
            appContext,
            AdConfig.REWARDED,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) { rewardedAd = ad }
                override fun onAdFailedToLoad(error: LoadAdError) { rewardedAd = null }
            }
        )
    }

    fun showRewarded(activity: Activity, onEarned: () -> Unit, onUnavailable: () -> Unit = {}) {
        val ad = rewardedAd
        if (ad == null || isShowingFullScreen) {
            preloadRewarded()
            onUnavailable()
            return
        }
        isShowingFullScreen = true
        rewardedAd = null
        var earned = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                isShowingFullScreen = false
                preloadRewarded()
                if (earned) onEarned()
            }
            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                isShowingFullScreen = false
                preloadRewarded()
                onUnavailable()
            }
        }
        ad.show(activity) { earned = true }
    }

    fun preloadAppOpen() {
        if (!_ready.value || appOpenAd != null) return
        AppOpenAd.load(
            appContext,
            AdConfig.APP_OPEN,
            AdRequest.Builder().build(),
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(ad: AppOpenAd) {
                    appOpenAd = ad
                    appOpenLoadedAtMs = System.currentTimeMillis()
                }
                override fun onAdFailedToLoad(error: LoadAdError) { appOpenAd = null }
            }
        )
    }

    fun maybeShowAppOpen(activity: Activity) {
        val now = System.currentTimeMillis()
        val ad = appOpenAd
        val fresh = now - appOpenLoadedAtMs < 4L * 60L * 60L * 1000L
        if (ad == null || !fresh || isShowingFullScreen || now - lastAppOpenShownMs < AdConfig.APP_OPEN_COOLDOWN_MS) {
            preloadAppOpen()
            return
        }
        isShowingFullScreen = true
        appOpenAd = null
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                isShowingFullScreen = false
                lastAppOpenShownMs = System.currentTimeMillis()
                preloadAppOpen()
            }
            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                isShowingFullScreen = false
                preloadAppOpen()
            }
        }
        ad.show(activity)
    }
}
