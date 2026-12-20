/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.atstudio.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch

@Suppress("unused")
val unlockProPlusPatch = patch(
    name = "Unlock Pro Plus",
    description = "Unlocks Pro and Pro Plus themes, widgets, wallpapers, volume panels and unlock animations, " +
        "plus Depth Lock Screen, Dynamic Wallpaper, Now Bar and Fluid notifications.",
) {
    compatibleWith(AppCompatibilities.AT_THEME_STUDIO)
    dependsOn(removePairipProtectionPatch, spoofCertificateHeaderPatch)

    execute {
        ReadTierFingerprint.method.apply {
            addInstructions(
                0,
                """
                    const-string v0, "PLUS"
                    invoke-static { v0 }, $returnType->valueOf(Ljava/lang/String;)$returnType
                    move-result-object v0
                    return-object v0
                """,
            )
        }
        WriteTierFingerprint.method.returnEarly()
    }
}
