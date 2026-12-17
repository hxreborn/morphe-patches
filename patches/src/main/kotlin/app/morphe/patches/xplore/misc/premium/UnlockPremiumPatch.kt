/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.xplore.misc.premium

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.xplore.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.xplore.misc.pairip.restoreVirtualizedMethodsPatch

val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks premium features and removes ads.",
) {
    compatibleWith(AppCompatibilities.XPLORE)
    dependsOn(restoreVirtualizedMethodsPatch, spoofSignaturePatch)

    execute {
        HasDonationFingerprint.method.returnEarly(true)
        FeatureRestrictionFingerprint.method.returnEarly(false)
    }
}
