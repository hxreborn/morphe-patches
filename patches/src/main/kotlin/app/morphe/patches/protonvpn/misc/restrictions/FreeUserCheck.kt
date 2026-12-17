/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.restrictions

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionFilter
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.opcode
import app.morphe.patches.protonvpn.misc.anchors.isFreeUserCall
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import java.util.logging.Logger

private val logger = Logger.getLogger("app.morphe.patches.protonvpn.misc.restrictions")

internal fun freeUserCheckFingerprint(
    definingClass: String? = null,
    name: String? = null,
    accessFlags: List<AccessFlags>? = null,
    returnType: String? = null,
    parameters: List<String>? = null,
    strings: List<String>? = null,
    vararg followingFilters: InstructionFilter,
) = Fingerprint(
    definingClass = definingClass,
    name = name,
    accessFlags = accessFlags,
    returnType = returnType,
    parameters = parameters,
    strings = strings,
    filters = listOf(
        isFreeUserCall(),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
    ) + followingFilters,
)

private fun Match.clearFreeUserResult() {
    val freeUserResult = instructionMatches[1]
    val register = freeUserResult.getInstruction<OneRegisterInstruction>().registerA
    method.addInstruction(freeUserResult.index + 1, "const/4 v$register, 0x0")
}

internal fun clearFreeUserCheck(check: Fingerprint) = check.match().clearFreeUserResult()

internal fun clearFreeUserCheckOrSkip(check: Fingerprint, piece: String) {
    val match = check.matchOrNull()
    if (match == null) {
        logger.warning("Skipped $piece: no match")
    } else {
        match.clearFreeUserResult()
    }
}

internal fun clearFreeUserChecks(check: Fingerprint) =
    check.matchAll().forEach { it.clearFreeUserResult() }
