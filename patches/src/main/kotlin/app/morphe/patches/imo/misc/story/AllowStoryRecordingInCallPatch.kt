/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.imo.misc.story

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val allowStoryRecordingInCallPatch = patch(
    name = "Allow story recording during calls",
    description = "Allows recording and posting stories while a call is active.",
) {
    compatibleWith(AppCompatibilities.IMO, AppCompatibilities.IMO_HD)

    execute {
        DisableRecordStoryInCallFingerprint.method.returnEarly(false)

        CameraCallConflictFingerprint.matchAll(2..2).forEach { match ->
            match.instructionMatches.filter { it.instruction.opcode == Opcode.MOVE_RESULT }.forEach { inCallResult ->
                val register = inCallResult.getInstruction<OneRegisterInstruction>().registerA
                match.method.replaceInstruction(inCallResult.index, "const/4 v$register, 0x0")
            }
        }
    }
}
