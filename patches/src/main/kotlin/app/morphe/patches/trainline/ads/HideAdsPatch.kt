/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.trainline.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch

private const val ADVERT_STATE_HIDDEN =
    "Lcom/thetrainline/ads/google_ad/advert_component/AdvertState\$Hidden;"

@Suppress("unused")
val hideAdsPatch = patch(
    name = "Hide ads",
    description = "Removes the adverts shown between search results.",
) {
    dependsOn(spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.TRAINLINE)

    execute {
        AdvertContentFingerprint.method.addInstructions(
            0,
            "sget-object p3, $ADVERT_STATE_HIDDEN->a:$ADVERT_STATE_HIDDEN",
        )
    }
}
