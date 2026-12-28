/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.layout.buysellbar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tradingview.misc.settings.isSwitchOn
import app.morphe.patches.tradingview.misc.settings.markPatchApplied
import app.morphe.patches.tradingview.misc.settings.patchesSettingsPatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val HIDE_BUY_SELL_BAR_KEY = "hide_buy_sell_bar"

@Suppress("unused")
val hideBuySellBarPatch: Patch = patch(
    name = "Hide Buy and Sell bar",
    description = "Hides the Buy and Sell bar below the chart until you prepare an order. Needs TradingView 1.20.87.2. " +
        "Starts after you turn it on in the Patches menu.",
) {
    compatibleWith(AppCompatibilities.TRADINGVIEW)
    dependsOn(patchesSettingsPatch)

    execute {
        val barState = BuySellBarStateFingerprint.matchOrNull() ?: return@execute
        markPatchApplied("hideBuySellBar", hideBuySellBarPatch)

        val (currentCall, currentResult) = barState.instructionMatches
        barState.method.apply {
            val panelsRegister = getInstruction<FiveRegisterInstruction>(currentCall.index).registerC
            val currentPanelRegister = getInstruction<OneRegisterInstruction>(currentResult.index).registerA
            val insertIndex = currentResult.index + 1
            addInstructions(
                insertIndex,
                """
                    ${isSwitchOn("t0", HIDE_BUY_SELL_BAR_KEY)}
                    if-eqz t0, :shown
                    move-object t0, v$currentPanelRegister
                    if-nez t0, :read_side
                    invoke-virtual { v$panelsRegister }, $ORDER_TICKET_PANELS->getLast()$ORDER_TICKET_PANEL
                    move-result-object t0
                    if-eqz t0, :shown
                    :read_side
                    invoke-virtual { t0 }, $ORDER_TICKET_PANEL->getSide()$ORDER_TICKET_SIDE
                    move-result-object t0
                    if-nez t0, :shown
                    return-object t0
                """,
                ExternalLabel("shown", getInstruction(insertIndex)),
            )
        }

        TradingButtonBesideBarFingerprint.method.apply {
            addInstructions(
                0,
                """
                    ${isSwitchOn("t0", HIDE_BUY_SELL_BAR_KEY)}
                    if-eqz t0, :beside_bar
                    const/4 t0, 0x0
                    return t0
                """,
                ExternalLabel("beside_bar", getInstruction(0)),
            )
        }
    }
}
