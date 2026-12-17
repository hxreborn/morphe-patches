/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.oldroll.misc.premium

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.oldroll.misc.fix.safeguard.disableNativeSafeguardPatch
import app.morphe.patches.oldroll.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64

@Suppress("unused")
val unlockVipPatch = patch(
    name = "Unlock VIP",
    description = "Unlocks VIP cameras, filters and editing features, and removes ads.",
) {
    compatibleWith(AppCompatibilities.OLDROLL)
    availability(requireArm64)

    dependsOn(spoofSignaturePatch, disableNativeSafeguardPatch)

    execute {
        VipStatusFingerprint.method.returnEarly(true)
    }
}
