/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.rdioscanner.ads

import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes the banner ad and the ad consent form at start.",
) {
    compatibleWith(AppCompatibilities.RDIO_SCANNER)

    dependsOn(removePairipProtectionPatch)

    execute {
        LoadBannerAdFingerprint.method.removeInstruction(
            LoadBannerAdFingerprint.instructionMatches.last().index,
        )
        ConsentFormAvailableFingerprint.method.removeInstruction(
            ConsentFormAvailableFingerprint.instructionMatches.last().index,
        )
    }
}
