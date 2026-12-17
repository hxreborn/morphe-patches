/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.imo.misc.limits

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.indexOfFirstLiteralInstructionOrThrow
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val CONTACT_LIMIT = 999

@Suppress("unused")
val removeContactSelectionLimitPatch = patch(
    name = "Remove contact selection limit",
    description = "Raises the limit on contacts selected for iBubble close friends, Family Guard invites and " +
        "group calls to 999. Experimental.",
) {
    compatibleWith(AppCompatibilities.IMO, AppCompatibilities.IMO_HD)

    execute {
        CloseFriendLimitFingerprint.method.apply {
            val limitIndex = indexOfFirstLiteralInstructionOrThrow(STOCK_CLOSE_FRIEND_LIMIT)
            val register = getInstruction<OneRegisterInstruction>(limitIndex).registerA
            replaceInstruction(limitIndex, "const/16 v$register, $CONTACT_LIMIT")
        }
        CloseFriendPreselectionFingerprint.method.apply {
            val countIndex = indexOfFirstInstructionOrThrow(preselectionCountCall)
            val limitRegister = getInstruction<FiveRegisterInstruction>(countIndex).registerC
            addInstruction(countIndex, "const/4 v$limitRegister, $STOCK_CLOSE_FRIEND_LIMIT")
        }
        FamilyGuardContactLimitFingerprint.method.returnEarly(CONTACT_LIMIT)
        GroupCallParticipantLimitFingerprint.method.returnEarly(CONTACT_LIMIT)
    }
}
