/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.fddb.misc.premium

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks the weekly report, intermittent fasting, the calorie and nutrient planners, and custom nutrient targets.",
) {
    dependsOn(spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.FDDB)

    execute {
        val hasPremiumMatch = HasPremiumFingerprint.match()
        hasPremiumMatch.method.returnEarly(true)
        premiumMembershipCheckFingerprint(hasPremiumMatch.originalMethod).method.returnEarly(true)
    }
}
