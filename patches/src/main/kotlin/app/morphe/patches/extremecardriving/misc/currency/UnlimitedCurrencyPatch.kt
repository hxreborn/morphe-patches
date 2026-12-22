/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.extremecardriving.misc.currency

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.arm64.Arm64
import app.morphe.patches.shared.misc.arm64.MaskedPattern
import app.morphe.patches.shared.misc.il2cpp.editIl2Cpp
import app.morphe.patches.shared.misc.requireArm64StandardInstall

private val DEDUCT_PRICE = MaskedPattern(
    "deduct the price from the balance",
    """
        df 02 00 71
        d9 56 96 5a
        76 03 19 6b
        ?? ?? ?? 54
    """,
)

private const val SUBTRACT_PRICE_INDEX = 2
private const val SUBTRACT_ZERO = 0x6b1f0376
private const val BALANCE = 999_999

private const val SAVE_X30_X19 = 0xa9bf4ffe.toInt()
private const val RESTORE_X30_X19 = 0xa8c14ffe.toInt()
private const val PLAYER_DATA_REGISTER = 19
private const val UNUSED_CHEAT = "AddFullCoins"

@Suppress("unused")
val unlimitedCurrencyPatch = patch(
    name = "Unlimited currency",
    description = "Sets gold, gears and diamonds to 999,999 at each start and makes spending them free.",
) {
    compatibleWith(AppCompatibilities.EXTREME_CAR_DRIVING)
    availability(requireArm64StandardInstall)

    execute {
        editIl2Cpp {
            val player = topLevelType("PlayerInfo")
            listOf("RemoveCurrency", "RemoveHardCurrency", "RemoveUpgradeCurrency").forEach {
                val deductPrice = patternOffsetInMethod(methodOffset(player, it, 4), DEDUCT_PRICE)
                writeInstructions(deductPrice + SUBTRACT_PRICE_INDEX * Arm64.INSTRUCTION_BYTES, SUBTRACT_ZERO)
            }

            val playerData = topLevelType("PlayerInfo_DAO")
            val setBalances = listOf("SetTotalCurrency", "SetTotalHardCurrency", "SetTotalUpgradeCurrency")
                .map { methodOffset(playerData, it, 1) }
            val finishLoading = methodOffset(playerData, "UpdateCommonPersonalization")
            val callFinishLoading = callOffsetInMethod(methodOffset(player, "GetSavedGame"), finishLoading)
            val cheats = topLevelType("SRDebuggerOptions")
            val fillBalances = methodOffset(cheats, UNUSED_CHEAT)
            val instructions = mutableListOf(SAVE_X30_X19, Arm64.moveRegister(PLAYER_DATA_REGISTER, 0))
            fun addCall(callee: Int) {
                instructions += call(fillBalances + instructions.size * Arm64.INSTRUCTION_BYTES, callee)
            }

            addCall(finishLoading)
            setBalances.forEach {
                instructions += Arm64.moveRegister(0, PLAYER_DATA_REGISTER)
                instructions += Arm64.moveImmediate32(1, BALANCE).asList()
                addCall(it)
            }
            instructions += listOf(RESTORE_X30_X19, Arm64.RETURN)

            writeInstructions(unusedMethodBody(cheats, UNUSED_CHEAT, instructions.size), *instructions.toIntArray())
            writeInstructions(callFinishLoading, call(callFinishLoading, fillBalances))
        }
    }
}
