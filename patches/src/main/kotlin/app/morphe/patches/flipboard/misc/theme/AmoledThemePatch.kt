/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.flipboard.misc.theme

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.findElementByAttributeValueOrThrow

private const val BLACK = "#ff000000"
private const val NIGHT_COLORS = "res/values-night/colors.xml"
private const val BOTTOM_NAV_LAYOUT = "res/layout/bottom_nav_ui.xml"
private const val DARK_SURFACE_COLOR = "dark_mode_surface"
private const val PRIMARY_SURFACE_COLOR = "surface_primary"
private const val BOTTOM_NAV_ID = "@id/bottom_nav_ui_bottom_nav"

@Suppress("unused")
val amoledThemePatch = patch(
    name = "AMOLED dark theme",
    description = "Replaces the dark theme background with pure black.",
) {
    compatibleWith(AppCompatibilities.FLIPBOARD)

    execute {
        document(NIGHT_COLORS).use { document ->
            document.getElementsByTagName("color")
                .findElementByAttributeValueOrThrow("name", PRIMARY_SURFACE_COLOR)
                .textContent = BLACK

            document.documentElement.appendChild(
                document.createElement("color").also {
                    it.setAttribute("name", DARK_SURFACE_COLOR)
                    it.textContent = BLACK
                },
            )
        }

        document(BOTTOM_NAV_LAYOUT).use { document ->
            document.getElementsByTagName("LinearLayout")
                .findElementByAttributeValueOrThrow("android:id", BOTTOM_NAV_ID)
                .setAttribute("android:background", "@color/$DARK_SURFACE_COLOR")
        }
    }
}
