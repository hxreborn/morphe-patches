/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.terabox.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.terabox.misc.settings.ADS_HIDDEN
import app.morphe.patches.terabox.misc.settings.markPatchApplied
import app.morphe.patches.terabox.misc.settings.overrideWhenEnabled
import app.morphe.patches.terabox.misc.settings.patchesSettingsPatch

private const val PRIVILEGE_AD_FREE = 4

@Suppress("unused")
val hideAdsPatch: Patch = patch(
    name = "Hide ads",
    description = "Removes feed, banner and video ads, plus interstitial and app-open ads. " +
        "Rewarded ads still play when requested from Benefits.",
) {
    compatibleWith(AppCompatibilities.TERABOX)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("hideAds", hideAdsPatch)
        HasPrivilegeFingerprint.method.apply {
            addInstructions(
                0,
                """
                    const/4 t0, $PRIVILEGE_AD_FREE
                    if-ne p0, t0, :check
                    invoke-static {}, $ADS_HIDDEN
                    move-result t0
                    if-eqz t0, :check
                    const/4 t0, 0x1
                    return t0
                """,
                ExternalLabel("check", getInstruction(0)),
            )
        }
        HiddenAdPageStartFingerprint.method.overrideWhenEnabled(ADS_HIDDEN) { returnEarly() }
    }
}
