/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.udictionary.misc.premium

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.udictionary.misc.fix.signature.spoofSignaturePatch

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks Pro features and removes ads.",
) {
    compatibleWith(AppCompatibilities.U_DICTIONARY)

    dependsOn(spoofSignaturePatch)

    execute {
        DebugVipFlagFingerprint.method.returnEarly(true)
    }
}
