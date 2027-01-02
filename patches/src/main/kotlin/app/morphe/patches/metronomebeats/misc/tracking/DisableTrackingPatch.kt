/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.metronomebeats.misc.tracking

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking",
    description = "Stops the app from recording and uploading usage sessions.",
) {
    compatibleWith(AppCompatibilities.METRONOME_BEATS)

    execute {
        val optedOutResult = UsageOptOutFingerprint.instructionMatches.last()
        val register = optedOutResult.getInstruction<OneRegisterInstruction>().registerA
        UsageOptOutFingerprint.method.replaceInstruction(optedOutResult.index, "const/16 v$register, 0x1")
    }
}
