/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.zfont.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.ads.skipAdConsentForm
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch

@Suppress("unused")
val unlockProPatch = patch(
    name = "Unlock Pro",
    description = "Unlocks Pro features, removes ads and skips the ad consent form at start.",
) {
    dependsOn(spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.ZFONT)

    execute {
        NativeStartupFingerprint.match().apply {
            method.removeInstruction(instructionMatches.single().index)
        }
        ProEntitlementFingerprint.method.returnEarly(true)

        skipAdConsentForm()
    }
}
