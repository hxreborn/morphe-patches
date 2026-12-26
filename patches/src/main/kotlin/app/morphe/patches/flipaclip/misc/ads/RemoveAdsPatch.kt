/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.flipaclip.misc.ads

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.flipaclip.shared.disableNativeSignatureCheckPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.pairip.removePairipVirtualizationPatch
import app.morphe.patches.shared.misc.requireArm64

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes fullscreen ads when opening projects.",
) {
    compatibleWith(AppCompatibilities.FLIPACLIP)
    dependsOn(removePairipVirtualizationPatch, removePairipProtectionPatch, disableNativeSignatureCheckPatch)
    availability(requireArm64)

    execute {
        val match = ShowInterstitialFingerprint.match()
        val branchIndex = match.instructionMatches.single { it.filter === interstitialStateBranch }.index
        match.method.replaceInstruction(branchIndex, "nop")
    }
}
