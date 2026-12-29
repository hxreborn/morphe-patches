/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.aliexpress.misc.gogomatch

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.aliexpress.misc.rewards.rewardRequestsPatch
import app.morphe.patches.aliexpress.misc.rewards.runOnLaunch
import app.morphe.patches.aliexpress.misc.settings.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.aliexpressClaimGoGoMatchCheckInExtensionPatch

@Suppress("unused")
val claimGoGoMatchCheckInPatch: Patch = patch(
    name = "Claim GoGo Match check-in",
    description = "Claims the GoGo Match daily check-in reward on launch " +
        "and periodically while the app is in the foreground. " +
        "Starts after you turn it on in the Patches menu.",
) {
    dependsOn(aliexpressClaimGoGoMatchCheckInExtensionPatch)
    compatibleWith(AppCompatibilities.ALIEXPRESS)
    dependsOn(rewardRequestsPatch)

    execute {
        markPatchApplied("claimGoGoMatchCheckIn", claimGoGoMatchCheckInPatch)
        runOnLaunch(
            "claimGoGoMatchCheckIn",
            "Lapp/hxreborn/extension/aliexpress/gogomatch/GoGoMatchCheckIn;->checkIn()V",
        )
    }
}
