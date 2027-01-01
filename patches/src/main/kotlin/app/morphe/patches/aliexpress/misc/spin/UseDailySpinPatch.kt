/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.aliexpress.misc.spin

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.aliexpress.misc.rewards.rewardRequestsPatch
import app.morphe.patches.aliexpress.misc.rewards.runOnLaunch
import app.morphe.patches.aliexpress.misc.settings.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.aliexpressUseDailySpinExtensionPatch

@Suppress("unused")
val useDailySpinPatch: Patch = patch(
    name = "Use daily spin",
    description = "Uses the free daily spin in Play & Earn when you open or return to the app. " +
        "Can also check on a timer. " +
        "Starts after you turn it on in the Patches menu.",
) {
    dependsOn(aliexpressUseDailySpinExtensionPatch)
    compatibleWith(AppCompatibilities.ALIEXPRESS)
    dependsOn(rewardRequestsPatch)

    execute {
        markPatchApplied("useDailySpin", useDailySpinPatch)
        runOnLaunch("useDailySpin", "Lapp/hxreborn/extension/aliexpress/spin/DailySpin;->spin()V")
    }
}
