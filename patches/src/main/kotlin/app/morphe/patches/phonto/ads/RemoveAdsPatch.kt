/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.phonto.ads

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes the banner, the full-screen ads and the ad consent form.",
) {
    compatibleWith(AppCompatibilities.PHONTO)

    execute {
        val adFreeResult = BannerAdFingerprint.instructionMatches.last()
        val register = adFreeResult.getInstruction<OneRegisterInstruction>().registerA
        BannerAdFingerprint.method.replaceInstruction(adFreeResult.index, "const/16 v$register, 0x1")
        LoadInterstitialAdFingerprint.method.returnEarly()
    }
}
