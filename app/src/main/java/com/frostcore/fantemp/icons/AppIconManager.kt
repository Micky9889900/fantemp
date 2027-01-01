package com.frostcore.fantemp.icons

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.annotation.DrawableRes
import com.frostcore.fantemp.R

data class AppIconVariant(
    val id: String,
    val label: String,
    val aliasClassName: String,
    @DrawableRes val previewRes: Int,
    val isFree: Boolean
)

object AppIconManager {
    val variants: List<AppIconVariant> = listOf(
        AppIconVariant("default", "Cyber Pink (Original)", "com.frostcore.fantemp.MainActivityDefault", R.drawable.icon_preview_default, true),
        AppIconVariant("matrix", "Matrix Green", "com.frostcore.fantemp.MainActivityMatrix", R.drawable.icon_preview_matrix, true),
        AppIconVariant("ice", "Ice Blue", "com.frostcore.fantemp.MainActivityIce", R.drawable.icon_preview_ice, false),
        AppIconVariant("synthwave", "Synthwave Sunset", "com.frostcore.fantemp.MainActivitySynthwave", R.drawable.icon_preview_synthwave, false),
        AppIconVariant("gold", "Gold Elite", "com.frostcore.fantemp.MainActivityGold", R.drawable.icon_preview_gold, false),
        AppIconVariant("bloodred", "Blood Red Gamer", "com.frostcore.fantemp.MainActivityBloodRed", R.drawable.icon_preview_bloodred, false)
    )

    fun applyIcon(context: Context, variantId: String): Boolean {
        val target = variants.firstOrNull { it.id == variantId } ?: variants.first()
        return runCatching {
            val pm = context.packageManager
            val pkg = context.packageName
            // Enable the chosen alias first so launcher always has an active entry
            pm.setComponentEnabledSetting(
                ComponentName(pkg, target.aliasClassName),
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP
            )
            // Disable all other aliases
            for (v in variants) {
                if (v.id != target.id) {
                    pm.setComponentEnabledSetting(
                        ComponentName(pkg, v.aliasClassName),
                        PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                        PackageManager.DONT_KILL_APP
                    )
                }
            }
            true
        }.getOrDefault(false)
    }
}
