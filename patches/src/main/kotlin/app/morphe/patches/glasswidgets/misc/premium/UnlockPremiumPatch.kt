/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.glasswidgets.misc.premium

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipKeyImportPatch
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.pairip.removePairipVirtualizationPatch
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks Pro widgets, glass styles and settings and removes ads.",
) {
    compatibleWith(AppCompatibilities.GLASS_WIDGETS)

    dependsOn(
        removePairipKeyImportPatch,
        removePairipVirtualizationPatch,
        removePairipProtectionPatch,
        spoofCertificateHeaderPatch,
    )

    execute {
        PremiumCheckFingerprint.method.returnEarly(true)
    }
}
