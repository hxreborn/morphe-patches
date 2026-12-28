/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.oneweather.misc.news

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.oneweather.misc.settings.markPatchApplied
import app.morphe.patches.oneweather.misc.settings.patchesSettingsPatch
import app.morphe.patches.oneweather.misc.settings.skipWhenOff
import app.morphe.patches.shared.compat.AppCompatibilities

private const val NEWS_TAB_ID = "0x4"
private const val HIDE_NEWS_TAB = "hide_news_tab"

@Suppress("unused")
val hideNewsTabPatch: Patch = patch(
    name = "Hide News tab",
    description = "Hides the News tab from the bottom bar. News links open the Today screen.",
) {
    dependsOn(patchesSettingsPatch)
    compatibleWith(AppCompatibilities.ONE_WEATHER)

    execute {
        markPatchApplied("hideNewsTab", hideNewsTabPatch)
        AddNewsTabFingerprint.method.addInstructions(
            0,
            """
                ${skipWhenOff(HIDE_NEWS_TAB, "add_tab")}
                return-void
                :add_tab
            """,
        )

        OpenHomeTabFingerprint.method.addInstructions(
            0,
            """
                const/4 t0, $NEWS_TAB_ID
                if-ne p1, t0, :open_tab
                ${skipWhenOff(HIDE_NEWS_TAB, "open_tab")}
                return-void
                :open_tab
            """,
        )
    }
}
