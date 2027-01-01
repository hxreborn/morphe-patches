/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.toralabsapkextractor.misc.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import app.morphe.patches.shared.misc.zipoapps.HasActivePurchaseFingerprint

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes ads and the ad consent form.",
) {
    dependsOn(spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.TORALABS_APK_EXTRACTOR)

    execute {
        HasActivePurchaseFingerprint.method.returnEarly(true)

        ContinueAfterInterstitialFingerprint.method.apply {
            val callback = parameterTypes[1]

            addInstructions(
                0,
                """
                    invoke-interface { p2 }, $callback->invoke()Ljava/lang/Object;
                    return-void
                """,
            )
        }
    }
}
