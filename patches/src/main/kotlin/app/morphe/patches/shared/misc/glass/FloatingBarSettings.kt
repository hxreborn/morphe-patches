/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.glass

import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patches.shared.misc.smali.replaceStub

internal const val FLOATING_BAR_SETTING_CLASS = "Lapp/hxreborn/extension/shared/glass/FloatingBarSetting;"
internal const val FLOATING_NAVIGATION_VIEW_CLASS = "Lapp/hxreborn/extension/shared/glass/FloatingNavigationView;"
internal val FLOATING_BAR_ICONS =
    listOf("width", "edge", "height", "spacing", "margin", "preset", "tint", "shine", "corner")

internal fun MutableClass.fillFloatingBarSettings(
    preferences: String,
    keyPrefix: String,
    iconPrefix: String,
    isEnabled: String? = null,
    offersStyle: Boolean = false,
) {
    replaceStub(
        "preferences",
        2,
        """
            invoke-static { p0 }, $preferences
            move-result-object v0
            return-object v0
        """,
    )
    mapOf("keyPrefix" to keyPrefix, "iconPrefix" to iconPrefix).forEach { (stub, value) ->
        replaceStub(
            stub,
            1,
            """
                const-string v0, "$value"
                return-object v0
            """,
        )
    }
    isEnabled?.let {
        replaceStub(
            "isEnabled",
            1,
            """
                invoke-static { }, $it
                move-result v0
                return v0
            """,
        )
    }
    if (offersStyle) {
        replaceStub(
            "offersStyle",
            1,
            """
                const/4 v0, 0x1
                return v0
            """,
        )
    }
}

internal fun MutableClass.fillFloatingNavigationViewSettings(barClass: String, isEnabled: String? = null) {
    isEnabled?.let {
        replaceStub(
            "isEnabled",
            2,
            """
                invoke-static { }, $it
                move-result v0
                return v0
            """,
        )
    }
    listOf("blurStrengthDp", "tintAlpha", "labelsMode").forEach { stub ->
        replaceStub(
            stub,
            2,
            """
                invoke-static { p0 }, $barClass->$stub(Landroid/content/Context;)I
                move-result v0
                return v0
            """,
        )
    }
}
