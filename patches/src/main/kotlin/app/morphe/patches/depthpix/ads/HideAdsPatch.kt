/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.depthpix.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.depthpix.misc.installer.playStoreInstallerHeaderPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.ads.skipAdConsentForm
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch

@Suppress("unused")
val hideAdsPatch = patch(
    name = "Hide ads",
    description = "Removes banner, native, interstitial and rewarded ads, and skips the ad consent form at start.",
) {
    compatibleWith(AppCompatibilities.DEPTHPIX)

    dependsOn(removePairipProtectionPatch, playStoreInstallerHeaderPatch)

    execute {
        AppAdConfigConstructorFingerprint.method.addInstruction(0, "const/4 p1, 0x0")

        skipAdConsentForm()
    }
}
