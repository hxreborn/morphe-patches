/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.metronomebeats.ads

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes the banner ad and the ad consent prompt.",
) {
    compatibleWith(AppCompatibilities.METRONOME_BEATS)

    execute {
        val adFreeTimeResult = UpdateBannerFingerprint.instructionMatches[1]
        val register = adFreeTimeResult.getInstruction<OneRegisterInstruction>().registerA
        UpdateBannerFingerprint.method.replaceInstruction(adFreeTimeResult.index, "const/4 v$register, 0x1")
    }
}
