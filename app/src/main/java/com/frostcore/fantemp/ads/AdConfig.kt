package com.frostcore.fantemp.ads

/**
 * Single configuration file for all AdMob IDs.
 * Currently uses Google's OFFICIAL TEST IDs so the app is safe to test and review.
 * When real AdMob IDs are provided by the owner, replace the constants below
 * and update manifestPlaceholders["admobAppId"] in app/build.gradle.kts.
 */
object AdConfig {
    // Official Google Test App ID (also set in app/build.gradle.kts manifestPlaceholders):
    // ca-app-pub-3940256099942544~3347511713

    const val BANNER = "ca-app-pub-3940256099942544/9214589741"
    const val INTERSTITIAL = "ca-app-pub-3940256099942544/1033173712"
    const val REWARDED = "ca-app-pub-3940256099942544/5224354917"
    const val NATIVE = "ca-app-pub-3940256099942544/2247696110"
    const val APP_OPEN = "ca-app-pub-3940256099942544/9257395921"

    /** Minimum gap between interstitial ads (50 seconds). */
    const val INTERSTITIAL_COOLDOWN_MS = 50_000L

    /** Minimum gap between App Open ads (4 hours). */
    const val APP_OPEN_COOLDOWN_MS = 4L * 60L * 60L * 1000L
}
