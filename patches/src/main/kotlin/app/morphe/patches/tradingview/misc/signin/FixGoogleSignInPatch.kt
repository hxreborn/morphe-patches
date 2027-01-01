/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.misc.signin

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tradingview.misc.settings.markPatchApplied
import app.morphe.patches.tradingview.misc.settings.patchesSettingsPatch

@Suppress("unused")
val fixGoogleSignInPatch: Patch = patch(
    name = "Fix Google sign-in",
    description = "Signs in with Google through a web page.",
) {
    compatibleWith(AppCompatibilities.TRADINGVIEW)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("fixGoogleSignIn", fixGoogleSignInPatch)
        GoogleSignInEnabledFingerprint.method.apply {
            if (returnType == "Z") {
                returnEarly(false)
            } else {
                addInstructions(
                    0,
                    """
                        sget-object t0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                        return-object t0
                    """,
                )
            }
        }
    }
}
