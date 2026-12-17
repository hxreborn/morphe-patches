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
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.classDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

internal const val SERVER = "Lcom/protonvpn/android/servers/Server;"

internal val freeServerMethod: Method
    get() = classDefBy(SERVER).methods.single { method ->
        method.returnType == "Z" && method.parameterTypes.isEmpty() &&
            !AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.implementation?.instructions?.take(2)?.map { it.opcode } ==
            listOf(Opcode.IGET, Opcode.IF_NEZ)
    }

internal fun freeServerCheckFingerprint(
    vararg followingFilters: InstructionFilter,
) = Fingerprint(
    filters = listOf(
        methodCall(freeServerMethod),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
    ) + followingFilters,
)

internal fun invertFreeServerCheckForFreeAccount(check: Fingerprint) {
    check.match().run {
        val isFreeServerResult = instructionMatches[1]
        val register = isFreeServerResult.getInstruction<OneRegisterInstruction>().registerA
        method.addInstructions(
            isFreeServerResult.index + 1,
            """
                invoke-static { v$register }, Lapp/hxreborn/extension/protonvpn/freeservers/FreeServerLocations;->shouldExcludeServer(Z)Z
                move-result v$register
            """,
        )
    }
}
