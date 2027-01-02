/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.smartvoicerecorder.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes the recorder banner, the ad on the recording preview and the ad consent form.",
) {
    compatibleWith(AppCompatibilities.SMART_VOICE_RECORDER)

    execute {
        ShowsAdsFingerprint.method.returnEarly(false)

        AdSlotsEnabledFingerprint.match().apply {
            val adSlotsEnabled = instructionMatches.last()
            val register = adSlotsEnabled.getInstruction<OneRegisterInstruction>().registerA
            method.addInstruction(adSlotsEnabled.index + 1, "const/16 v$register, 0x0")
        }
    }
}
