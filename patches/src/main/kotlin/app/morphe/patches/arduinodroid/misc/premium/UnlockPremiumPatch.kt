/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.arduinodroid.misc.premium

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks premium features, removes ads and removes flashing limits.",
) {
    compatibleWith(AppCompatibilities.ARDUINODROID)
    dependsOn(removePairipProtectionPatch, spoofCertificateHeaderPatch)

    execute {
        val premiumStatus = PremiumStatusFingerprint.method
        subscriptionStatusFingerprint(premiumStatus).method.returnEarly(false)
        premiumStatus.returnEarly(true)
        AdsInitializationFingerprint.method.returnEarly()
    }
}
