/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.iptvsmartplayer.ads

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes full-screen ads and the ad consent form.",
) {
    compatibleWith(AppCompatibilities.IPTV_SMART_PLAYER)

    execute {
        val adsStarted = StartAdsFingerprint.instructionMatches[1]
        val register = adsStarted.getInstruction<TwoRegisterInstruction>().registerA
        StartAdsFingerprint.method.replaceInstruction(adsStarted.index, "const/4 v$register, 0x1")
    }
}
