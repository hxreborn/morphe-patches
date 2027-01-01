/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.movieboxtv.misc.theme

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.moviebox.applyAmoledColors
import app.morphe.util.childElementsSequence

private val BANNER_FADE = mapOf(
    "android:startColor" to "@color/color_00101114",
    "android:centerColor" to "@color/short_tv_banner_scrim_60",
    "android:endColor" to "@color/gray_dark_00",
)

@Suppress("unused")
val amoledThemePatch = patch(
    name = "AMOLED dark theme",
    description = "Replaces the dark theme background with pure black.",
) {
    compatibleWith(AppCompatibilities.MOVIEBOX_TV)

    execute {
        applyAmoledColors()

        document("res/drawable/tv_home_hero_overlay_gradient.xml").use { document ->
            val gradient = document.documentElement.childElementsSequence().single { it.tagName == "gradient" }
            BANNER_FADE.forEach(gradient::setAttribute)
        }
    }
}
