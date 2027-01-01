package com.frostcore.fantemp.ads

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView

@Composable
fun AnchoredBannerAd(modifier: Modifier = Modifier) {
    val ready by AdManager.ready.collectAsState()
    if (!ready) return
    Box(modifier = modifier.fillMaxWidth()) {
        AndroidView(
            modifier = Modifier.fillMaxWidth(),
            factory = { ctx ->
                val dm = ctx.resources.displayMetrics
                val widthDp = (dm.widthPixels / dm.density).toInt().coerceAtLeast(320)
                AdView(ctx).apply {
                    adUnitId = AdConfig.BANNER
                    setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(ctx, widthDp))
                    loadAd(AdRequest.Builder().build())
                }
            }
        )
    }
}

@Composable
fun NeonNativeAdCard(modifier: Modifier = Modifier) {
    val ready by AdManager.ready.collectAsState()
    if (!ready) return
    Box(modifier = modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        AndroidView(
            modifier = Modifier.fillMaxWidth(),
            factory = { ctx ->
                val container = LinearLayout(ctx).apply {
                    orientation = LinearLayout.VERTICAL
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                }
                val loader = AdLoader.Builder(ctx, AdConfig.NATIVE)
                    .forNativeAd { nativeAd ->
                        container.removeAllViews()
                        container.addView(buildStyledNativeAdView(ctx, nativeAd))
                    }
                    .build()
                loader.loadAd(AdRequest.Builder().build())
                container
            }
        )
    }
}

private fun buildStyledNativeAdView(ctx: Context, nativeAd: NativeAd): NativeAdView {
    val dp = { v: Int -> TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v.toFloat(), ctx.resources.displayMetrics).toInt() }
    val adView = NativeAdView(ctx)
    val card = LinearLayout(ctx).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(14), dp(12), dp(14), dp(12))
        background = GradientDrawable().apply {
            setColor(Color.parseColor("#10183B"))
            cornerRadius = dp(18).toFloat()
            setStroke(dp(1), Color.parseColor("#38BDF8"))
        }
    }

    val badge = TextView(ctx).apply {
        text = "Ad"
        setTextColor(Color.parseColor("#38E8FF"))
        textSize = 10f
    }
    val headline = TextView(ctx).apply {
        text = nativeAd.headline.orEmpty()
        setTextColor(Color.WHITE)
        textSize = 15f
    }
    val body = TextView(ctx).apply {
        text = nativeAd.body.orEmpty()
        setTextColor(Color.parseColor("#94A3C8"))
        textSize = 12f
        setPadding(0, dp(4), 0, dp(8))
    }
    val cta = Button(ctx).apply {
        text = nativeAd.callToAction ?: "Learn More"
        setTextColor(Color.WHITE)
        textSize = 12f
        gravity = Gravity.CENTER
        background = GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(Color.parseColor("#0EA5E9"), Color.parseColor("#A855F7"))
        ).apply { cornerRadius = dp(999).toFloat() }
    }

    card.addView(badge)
    card.addView(headline)
    if (!nativeAd.body.isNullOrBlank()) card.addView(body)
    card.addView(cta)

    adView.addView(card)
    adView.headlineView = headline
    adView.bodyView = body
    adView.callToActionView = cta
    adView.setNativeAd(nativeAd)
    return adView
}
