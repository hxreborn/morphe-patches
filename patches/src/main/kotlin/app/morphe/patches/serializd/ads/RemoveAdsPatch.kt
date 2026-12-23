/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.serializd.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.playwire.stopPlaywireSdkPatch
import app.morphe.patches.shared.misc.extension.serializdRemoveAdsExtensionPatch
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/serializd/ads/AdFlags;"

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes ad placements and the advertising consent prompt.",
) {
    dependsOn(serializdRemoveAdsExtensionPatch, spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.SERIALIZD)

    dependsOn(stopPlaywireSdkPatch)

    execute {
        TextResponseReceivedFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p2 }, $EXTENSION_CLASS->disable(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p2
            """,
        )
    }
}
