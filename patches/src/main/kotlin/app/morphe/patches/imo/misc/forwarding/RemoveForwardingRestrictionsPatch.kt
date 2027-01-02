/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.imo.misc.forwarding

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.findAllParameterUses
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.indexOfFirstInstructionReversed
import com.android.tools.smali.dexlib2.Opcode

private const val SHAREABLE_PARAMETER_INDEX = 2

@Suppress("unused")
val removeForwardingRestrictionsPatch = patch(
    name = "Remove forwarding restrictions",
    description = "Allows forwarding disappearing and view-once text messages.",
) {
    compatibleWith(AppCompatibilities.IMO, AppCompatibilities.IMO_HD)

    execute {
        ShareAvailabilityFingerprint.method.apply {
            val shareableCheckIndex =
                findAllParameterUses(SHAREABLE_PARAMETER_INDEX, opcode(Opcode.IF_EQZ)).first().index
            val afterEarlyReturnIndex = indexOfFirstInstructionReversed(shareableCheckIndex, Opcode.RETURN_VOID) + 1
            addInstructionsAtControlFlowLabel(
                afterEarlyReturnIndex,
                "goto :shareable",
                ExternalLabel("shareable", getInstruction(shareableCheckIndex)),
            )
        }
    }
}
