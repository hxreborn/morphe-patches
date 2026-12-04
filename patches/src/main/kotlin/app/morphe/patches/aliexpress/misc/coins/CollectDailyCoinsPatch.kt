/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.aliexpress.misc.coins

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.aliexpress.misc.rewards.rewardRequestsPatch
import app.morphe.patches.aliexpress.misc.rewards.runOnLaunch
import app.morphe.patches.aliexpress.misc.settings.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.aliexpressCollectDailyCoinsExtensionPatch

@Suppress("unused")
val collectDailyCoinsPatch: Patch = patch(
    name = "Collect daily coins",
    description = "Checks in for Daily coins when the app opens.",
    default = false,
) {
    dependsOn(aliexpressCollectDailyCoinsExtensionPatch)
    compatibleWith(AppCompatibilities.ALIEXPRESS)
    dependsOn(rewardRequestsPatch)

    execute {
        markPatchApplied("collectDailyCoins", collectDailyCoinsPatch)
        runOnLaunch("collectDailyCoins", "Lapp/hxreborn/extension/aliexpress/coins/DailyCoins;->checkIn()V")
    }
}
