/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.photoeditorpro.misc.premium

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.photoeditorpro.misc.fix.platform.spoofIosPlatformPatch
import app.morphe.patches.photoeditorpro.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.photoeditorpro.shared.ProGateFingerprint
import app.morphe.patches.photoeditorpro.shared.RemoveAdsPurchasedFingerprint
import app.morphe.patches.photoeditorpro.shared.markPatchInstalled
import app.morphe.patches.photoeditorpro.shared.markPatchMetadata
import app.morphe.patches.photoeditorpro.shared.returnTrueWhileEnabled
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.photoeditorproPatchGatesExtensionPatch

@Suppress("unused")
val unlockPremiumPatch: Patch = patch(
    name = "Unlock premium",
    description = "Unlocks pro tools and removes export watermarks and upgrade prompts.",
) {
    dependsOn(photoeditorproPatchGatesExtensionPatch)
    compatibleWith(AppCompatibilities.PHOTO_EDITOR_PRO)
    dependsOn(spoofIosPlatformPatch, spoofSignaturePatch)

    execute {
        markPatchMetadata("unlockPremium", unlockPremiumPatch)
        val adsRemoved = RemoveAdsPurchasedFingerprint.method.name

        ProGateFingerprint.matchAll(2..2)
            .map { it.method }
            .filter { it.name != adsRemoved }
            .singleOrNull()
            ?.returnTrueWhileEnabled("unlockPremium")
            ?: throw PatchException("Expected exactly one pro-gate method distinct from $adsRemoved")
        markPatchInstalled("pep_unlock_premium")
    }
}
