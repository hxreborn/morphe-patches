/*
 * Copyright (C) 2026 hxreborn
 * Copyright (C) 2026 mirbyte, https://github.com/mirbyte/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * The Explore brokers block, More menu trading button and chart panel Trading and OrderPanel hooks
 * follow mirbyte/morphe-patches (GPLv3), commit 42aa338.
 */
package app.morphe.patches.tradingview.misc.brokers

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.addMethod
import app.morphe.patches.tradingview.misc.settings.isSwitchOn
import app.morphe.patches.tradingview.misc.settings.markPatchApplied
import app.morphe.patches.tradingview.misc.settings.patchesSettingsPatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val HIDE_BROKER_UI_KEY = "hide_broker_ui"

private fun MutableMethod.returnWhenBrokerUiHidden(result: (register: Int) -> String) {
    val register = getFreeRegisterProvider(0, 1).getFreeRegister4Bit()
    addInstructionsWithLabels(
        0,
        """
            ${isSwitchOn(register, HIDE_BROKER_UI_KEY)}
            if-eqz v$register, :shown
            ${result(register)}
        """,
        ExternalLabel("shown", getInstruction(0)),
    )
}

@Suppress("unused")
val hideBrokerUiPatch: Patch = patch(
    name = "Hide broker UI",
    description = "Hides the Trade buttons, the broker buttons under the chart and in its More menu, " +
        "the Brokers shortcut and list in Explore, and the connect-a-broker prompts.",
    default = true,
) {
    compatibleWith(AppCompatibilities.TRADINGVIEW)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("hideBrokerUi", hideBrokerUiPatch)
        BrokersListModeFingerprint.method.returnWhenBrokerUiHidden { register ->
            """
                sget-object v$register, $BROKERS_LIST_MODE->Disabled:$BROKERS_LIST_MODE
                return-object v$register
            """
        }

        MarketBrokersBlockFingerprint.method.returnWhenBrokerUiHidden { register ->
            """
                invoke-static { }, Ljava/util/Collections;->emptyList()Ljava/util/List;
                move-result-object v$register
                return-object v$register
            """
        }

        MarketBrokersButtonFingerprint.match().let { match ->
            val (_, _, viewResult) = match.instructionMatches
            match.method.apply {
                val insertIndex = viewResult.index + 1
                val viewRegister = getInstruction<OneRegisterInstruction>(viewResult.index).registerA
                val visibilityRegister = getFreeRegisterProvider(insertIndex, 1, viewRegister).getFreeRegister4Bit()
                addInstructionsWithLabels(
                    insertIndex,
                    """
                        if-eqz v$viewRegister, :keep
                        ${isSwitchOn(visibilityRegister, HIDE_BROKER_UI_KEY)}
                        if-eqz v$visibilityRegister, :keep
                        const/16 v$visibilityRegister, 0x8
                        invoke-virtual { v$viewRegister, v$visibilityRegister }, Landroid/view/View;->setVisibility(I)V
                    """,
                    ExternalLabel("keep", getInstruction(insertIndex)),
                )
            }
        }

        MoreMenuTradingButtonFingerprint.classDef.apply {
            addMethod(
                name = "setVisibility",
                parameters = listOf("I"),
                returnType = "V",
                accessFlags = AccessFlags.PUBLIC.value,
                registers = 3,
                smali = """
                    ${isSwitchOn(0, HIDE_BROKER_UI_KEY)}
                    if-eqz v0, :apply
                    const/16 p1, 0x8
                    :apply
                    invoke-super { p0, p1 }, $superclass->setVisibility(I)V
                    return-void
                """,
            )
        }

        SymbolTradeButtonFingerprint.method.returnWhenBrokerUiHidden { "return-void" }

        ChartPanelButtonVisibleFingerprint.method.returnWhenBrokerUiHidden { register ->
            """
                iget-object v$register, p0, $PANEL_BUTTON_ITEM->type:$PANEL_ITEM_TYPE
                instance-of v$register, v$register, $TRADING_PANEL_ITEM
                if-nez v$register, :hidden
                iget-object v$register, p0, $PANEL_BUTTON_ITEM->type:$PANEL_ITEM_TYPE
                instance-of v$register, v$register, $ORDER_PANEL_ITEM
                if-eqz v$register, :shown
                :hidden
                const/4 v$register, 0x0
                return v$register
            """
        }
    }
}
