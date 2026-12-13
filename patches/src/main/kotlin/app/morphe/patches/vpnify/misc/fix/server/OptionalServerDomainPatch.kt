/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.vpnify.misc.fix.server

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.fiveRegisters

val optionalServerDomainPatch = patch {
    compatibleWith(AppCompatibilities.VPNIFY)

    execute {
        ServerDomainFingerprint.match().apply {
            val getDomainIndex = instructionMatches.last().index
            method.replaceInstruction(
                getDomainIndex,
                "invoke-virtual { ${method.fiveRegisters(getDomainIndex)} }, " +
                    "$JSON_OBJECT->optString(Ljava/lang/String;)Ljava/lang/String;",
            )
        }
    }
}
