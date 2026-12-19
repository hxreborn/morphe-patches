/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.shared

import app.morphe.patcher.InstructionLocation.MatchAfterAnywhere
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.string
import app.morphe.patcher.util.addFreeRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val PREFERENCE_CALL_WINDOW = 1
private const val SAVED_REGISTERS = 2

internal fun preferenceFilters(key: String) = listOf(
    string(key),
    methodCall(
        parameters = listOf("Ljava/lang/String;", "Z"),
        location = MatchAfterWithin(PREFERENCE_CALL_WINDOW),
    ),
)

internal fun sharedKeyPreferenceFilters(key: String) = listOf(
    string(key),
    methodCall(parameters = listOf("Ljava/lang/String;", "Z"), location = MatchAfterAnywhere()),
    methodCall(parameters = listOf("Ljava/lang/String;", "Z"), location = MatchAfterAnywhere()),
)

internal fun List<Match>.redirectPreferences(keyOverride: String, defaultOverride: String) {
    groupBy { it.method }.forEach { (method, matches) ->
        val savedKey = method.implementation!!.registerCount
        val savedDefault = savedKey + 1
        val (expanded, parameterMoves) = method.addFreeRegisters(SAVED_REGISTERS)
        matches.flatMap { match ->
            val keyRead = match.instructionMatches.first()
            match.instructionMatches.drop(1).map { preferenceCall -> keyRead to preferenceCall }
        }.sortedByDescending { (_, preferenceCall) -> preferenceCall.index }.forEach { (keyRead, preferenceCall) ->
            val keyRegister = (keyRead.instruction as OneRegisterInstruction).registerA
            val call = preferenceCall.instruction as FiveRegisterInstruction
            if (call.registerD != keyRegister) {
                throw PatchException("The preference call in ${matches.first().originalMethod} does not take the matched key")
            }
            val defaultRegister = call.registerE
            val callIndex = preferenceCall.index + parameterMoves
            val result = expanded.getInstruction(callIndex + 1)
            val resultRegisters = when (result.opcode) {
                Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_OBJECT -> setOf((result as OneRegisterInstruction).registerA)
                Opcode.MOVE_RESULT_WIDE -> (result as OneRegisterInstruction).registerA.let { setOf(it, it + 1) }
                else -> emptySet()
            }
            val restores = listOfNotNull(
                "move-object/from16 v$keyRegister, v$savedKey".takeIf { keyRegister !in resultRegisters },
                "move/from16 v$defaultRegister, v$savedDefault".takeIf { defaultRegister !in resultRegisters },
            )
            if (restores.isNotEmpty()) {
                expanded.addInstructions(callIndex + if (resultRegisters.isEmpty()) 1 else 2, restores.joinToString("\n"))
            }
            expanded.addInstructions(
                callIndex,
                """
                    move-object/16 v$savedKey, v$keyRegister
                    move/16 v$savedDefault, v$defaultRegister
                    invoke-static { v$keyRegister }, $keyOverride
                    move-result-object v$keyRegister
                    invoke-static { v$defaultRegister }, $defaultOverride
                    move-result v$defaultRegister
                """,
            )
        }
    }
}
