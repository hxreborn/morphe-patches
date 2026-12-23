/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.inkcraft.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch

@Suppress("unused")
val removeAdsAndReelWatermarkPatch = patch(
    name = "Remove ads and reel watermark",
    description = "Removes banner and interstitial ads and the Ink Craft mark on exported typing reels.",
) {
    compatibleWith(AppCompatibilities.INK_CRAFT)
    dependsOn(removePairipProtectionPatch)

    execute {
        EntitlementConstructorFingerprint.method.addInstructions(0, "const/4 p1, 0x1")
        InterstitialLoadFingerprint.method.returnEarly()
    }
}
