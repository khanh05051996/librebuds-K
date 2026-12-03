// LibreBuds - Copyright (C) 2026 LibreBuds contributors - SPDX-License-Identifier: GPL-3.0-or-later
package io.github.librebuds.hyperos

import android.app.AppOpsManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import android.os.Process
import android.provider.Settings
import androidx.core.net.toUri

/**
 * Helpers for Xiaomi / HyperOS devices (including HyperOS 3 on Android 16).
 *
 * HyperOS applies additional background restrictions beyond stock Android:
 * - Autostart (must be enabled so BLE case-open & Bluetooth receivers wake the app)
 * - Other permissions -> "Display pop-up windows while running in the background"
 * - Battery saver -> "No restrictions"
 */
object HyperOsSupport {
    private val XIAOMI_BRANDS = setOf("xiaomi", "redmi", "poco")

    fun isXiaomiHyperOs(): Boolean {
        val manufacturer = Build.MANUFACTURER?.lowercase().orEmpty()
        val brand = Build.BRAND?.lowercase().orEmpty()
        return manufacturer in XIAOMI_BRANDS || brand in XIAOMI_BRANDS
    }

    fun isBatteryUnrestricted(context: Context): Boolean {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return false
        return pm.isIgnoringBatteryOptimizations(context.packageName)
    }

    /**
     * Checks HyperOS "Display pop-up windows while running in the background" (MIUI AppOp 10021).
     * Returns null if the hidden AppOp cannot be queried on this ROM/API level.
     */
    fun isBackgroundPopupAllowed(context: Context): Boolean? = runCatching {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager ?: return@runCatching null
        val checkOpNoThrow = AppOpsManager::class.java.getMethod(
            "checkOpNoThrow",
            Int::class.javaPrimitiveType,
            Int::class.javaPrimitiveType,
            String::class.java
        )
        val mode = checkOpNoThrow.invoke(appOps, 10021, Process.myUid(), context.packageName) as Int
        mode == AppOpsManager.MODE_ALLOWED
    }.getOrNull()

    /** Opens HyperOS Autostart settings, falling back to App Info if unavailable. */
    fun openAutostartSettings(context: Context) {
        val candidates = listOf(
            Intent().setComponent(
                ComponentName(
                    "com.miui.securitycenter",
                    "com.miui.permcenter.autostart.AutoStartManagementActivity"
                )
            ),
            Intent("miui.intent.action.OP_AUTO_START").addCategory(Intent.CATEGORY_DEFAULT),
        )
        startFirstAvailable(context, candidates)
    }

    /** Opens HyperOS "Other permissions" (for "Display pop-up windows while running in the background"). */
    fun openBackgroundPopupSettings(context: Context) {
        val candidates = listOf(
            Intent("miui.intent.action.APP_PERM_EDITOR").apply {
                setClassName(
                    "com.miui.securitycenter",
                    "com.miui.permcenter.permissions.PermissionsEditorActivity"
                )
                putExtra("extra_pkgname", context.packageName)
            },
            Intent("miui.intent.action.APP_PERM_EDITOR").apply {
                putExtra("extra_pkgname", context.packageName)
            },
        )
        startFirstAvailable(context, candidates)
    }

    /** Opens battery optimization settings for this app, falling back to App Info. */
    fun openBatterySettings(context: Context) {
        val candidates = listOf(
            Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS),
        )
        startFirstAvailable(context, candidates)
    }

    private fun startFirstAvailable(context: Context, intents: List<Intent>) {
        for (intent in intents) {
            try {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                return
            } catch (_: Exception) {
                // Try next candidate
            }
        }
        val fallback = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            "package:${context.packageName}".toUri()
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(fallback) }
    }
}
