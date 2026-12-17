/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.imo.misc.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnBoxedBooleanEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.indexOfFirstStringInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val showFullProfilePhotosPatch = patch(
    name = "Show full profile photos",
    description = "Opens profile photos in full size when their owner restricts it.",
) {
    compatibleWith(AppCompatibilities.IMO, AppCompatibilities.IMO_HD)

    execute {
        ProfileAvatarFlagsFingerprint.method.apply {
            avatarPrivacyKeys.forEach { key ->
                val readIndex = indexOfFirstInstructionOrThrow(indexOfFirstStringInstructionOrThrow(key), jsonFlagRead)
                val flagIndex = indexOfFirstInstructionOrThrow(readIndex, Opcode.MOVE_RESULT)
                val register = getInstruction<OneRegisterInstruction>(flagIndex).registerA
                addInstruction(flagIndex + 1, "const/4 v$register, 0x1")
            }
        }

        VoiceRoomFullAvatarFingerprint.method.returnBoxedBooleanEarly(true)
    }
}
