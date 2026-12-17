/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.photoeditorpro.misc.fix.platform

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.photoeditorpro.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.photoeditorpro.shared.markPatchInstalled
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val IOS_PLATFORM = "iOS"

val spoofIosPlatformPatch = patch {
    compatibleWith(AppCompatibilities.PHOTO_EDITOR_PRO)
    dependsOn(spoofSignaturePatch)

    execute {
        val match = AiRequestInterceptorFingerprint.match()
        match.method.apply {
            val valueIndex = match.instructionMatches[3].index
            val decodedIndex = indexOfFirstInstructionOrThrow(valueIndex) {
                opcode == Opcode.MOVE_RESULT_OBJECT
            }
            val register = getInstruction<OneRegisterInstruction>(decodedIndex).registerA

            replaceInstruction(decodedIndex, "const-string v$register, \"$IOS_PLATFORM\"")
        }

        markPatchInstalled("pep_spoof_ios_platform")
    }
}
