/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.readera.misc.speechrate

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getFreeRegisterProvider
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

internal val hideSpeechRateUpsellPatch = patch {
    execute {
        SpeechRateViewFingerprint.let {
            val visibilityIndex = it.instructionMatches.last().index
            it.method.apply {
                val upsellRegister = getInstruction<FiveRegisterInstruction>(visibilityIndex).registerC
                val goneRegister = getFreeRegisterProvider(visibilityIndex, 1, upsellRegister).getFreeRegister4Bit()
                replaceInstruction(
                    visibilityIndex,
                    "invoke-virtual { v$upsellRegister, v$goneRegister }, Landroid/view/View;->setVisibility(I)V",
                )
                addInstruction(visibilityIndex, "const/16 v$goneRegister, 0x8")
            }
        }
    }
}
