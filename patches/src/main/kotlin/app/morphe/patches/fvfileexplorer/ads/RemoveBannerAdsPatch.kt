/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.fvfileexplorer.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch

private const val VIEW_GONE = 8

@Suppress("unused")
val removeBannerAdsPatch = patch(
    name = "Remove banner ads",
    description = "Removes banner ads from the home screen and archive viewer.",
) {
    dependsOn(spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.FV_FILE_EXPLORER)

    execute {
        BannerAdLoadFingerprint.method.addInstructions(
            0,
            """
                const/16 p1, $VIEW_GONE
                invoke-virtual/range { p0 .. p1 }, Landroid/view/View;->setVisibility(I)V
                return-void
            """,
        )
    }
}
