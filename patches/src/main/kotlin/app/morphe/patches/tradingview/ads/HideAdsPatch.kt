/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tradingview.ads

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tradingview.misc.settings.markPatchApplied
import app.morphe.patches.tradingview.misc.settings.patchesSettingsPatch

@Suppress("unused")
val hideAdsPatch: Patch = patch(
    name = "Hide ads",
    description = "Hides the ads and upgrade cards in the Ideas and Community feeds.",
) {
    compatibleWith(AppCompatibilities.TRADINGVIEW)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("hideAds", hideAdsPatch)
        AreAdsAvailableFingerprint.method.returnEarly(false)
    }
}
