/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.photoeditorpro.ads

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.photoeditorpro.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.photoeditorpro.shared.RemoveAdsPurchasedFingerprint
import app.morphe.patches.photoeditorpro.shared.markPatchInstalled
import app.morphe.patches.photoeditorpro.shared.markPatchMetadata
import app.morphe.patches.photoeditorpro.shared.returnTrueWhileEnabled
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.photoeditorproPatchGatesExtensionPatch

@Suppress("unused")
val hideAdsPatch: Patch = patch(
    name = "Hide ads",
    description = "Removes banner, interstitial, app-open and rewarded ads.",
) {
    dependsOn(photoeditorproPatchGatesExtensionPatch)
    compatibleWith(AppCompatibilities.PHOTO_EDITOR_PRO)
    dependsOn(spoofSignaturePatch)

    execute {
        markPatchMetadata("hideAds", hideAdsPatch)
        RemoveAdsPurchasedFingerprint.method.returnTrueWhileEnabled("hideAds")
        markPatchInstalled("pep_hide_ads")
    }
}
