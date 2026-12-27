/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.oneweather.misc.news

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities

private const val NEWS_TAB_ID = "0x4"

@Suppress("unused")
val hideNewsTabPatch = patch(
    name = "Hide News tab",
    description = "Hides the News tab from the bottom bar. News links open the Today screen.",
) {
    compatibleWith(AppCompatibilities.ONE_WEATHER)

    execute {
        AddNewsTabFingerprint.method.returnEarly()

        OpenHomeTabFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, $NEWS_TAB_ID
                if-ne p1, v0, :open_tab
                return-void
                :open_tab
            """,
        )
    }
}
