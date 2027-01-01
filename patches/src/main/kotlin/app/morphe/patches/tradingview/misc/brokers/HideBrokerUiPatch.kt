/*
 * Copyright © 2026 hxreborn
 * Copyright (C) 2026 mirbyte, https://github.com/mirbyte/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * The Explore brokers block, More menu trading button and chart panel Trading and OrderPanel hooks
 * follow mirbyte/morphe-patches (GPLv3), commit 42aa338.
 */
package app.morphe.patches.tradingview.misc.brokers

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.addMethod
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.patches.tradingview.misc.settings.isSwitchOn
import app.morphe.patches.tradingview.misc.settings.markPatchApplied
import app.morphe.patches.tradingview.misc.settings.patchesSettingsPatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val HIDE_BROKER_UI_KEY = "hide_broker_ui"
private const val CHART_MENU_CLASS = "Lapp/hxreborn/extension/tradingview/brokers/ChartMenu;"

private fun MutableMethod.returnWhenBrokerUiHidden(result: String) {
    addInstructions(
        0,
        """
            ${isSwitchOn("t0", HIDE_BROKER_UI_KEY)}
            if-eqz t0, :shown
            $result
        """,
        ExternalLabel("shown", getInstruction(0)),
    )
}

@Suppress("unused")
val hideBrokerUiPatch: Patch = patch(
    name = "Hide broker UI",
    description = "Hides Trade actions, broker entry points and connect prompts across Explore, symbol pages and the chart.",
    default = true,
) {
    compatibleWith(AppCompatibilities.TRADINGVIEW)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("hideBrokerUi", hideBrokerUiPatch)
        val listMode = BrokersListModeFingerprint.methodOrNull
        if (listMode != null) {
            listMode.returnWhenBrokerUiHidden(
                """
                    sget-object t0, $BROKERS_LIST_MODE->Disabled:$BROKERS_LIST_MODE
                    return-object t0
                """,
            )
        } else {
            BrokersListOpenFingerprint.method.returnWhenBrokerUiHidden("return-void")
        }

        MarketBrokersBlockFingerprint.method.returnWhenBrokerUiHidden(
            """
                invoke-static { }, Ljava/util/Collections;->emptyList()Ljava/util/List;
                move-result-object t0
                return-object t0
            """,
        )

        MarketBrokersButtonFingerprint.match().let { match ->
            val (_, _, viewResult) = match.instructionMatches
            match.method.apply {
                val insertIndex = viewResult.index + 1
                val viewRegister = getInstruction<OneRegisterInstruction>(viewResult.index).registerA
                addInstructions(
                    insertIndex,
                    """
                        if-eqz v$viewRegister, :keep
                        ${isSwitchOn("t0", HIDE_BROKER_UI_KEY)}
                        if-eqz t0, :keep
                        const/16 t0, 0x8
                        invoke-virtual { v$viewRegister, t0 }, Landroid/view/View;->setVisibility(I)V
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
                    ${isSwitchOn("v0", HIDE_BROKER_UI_KEY)}
                    if-eqz v0, :apply
                    const/16 p1, 0x8
                    :apply
                    invoke-super { p0, p1 }, $superclass->setVisibility(I)V
                    return-void
                """,
            )
        }

        SymbolTradeButtonFingerprint.method.returnWhenBrokerUiHidden("return-void")

        mutableClassDefBy(CHART_MENU_CLASS).replaceStub(
            "isOrder",
            2,
            """
                instance-of v0, p0, $CHART_MENU_BUTTON
                if-eqz v0, :other
                check-cast p0, $CHART_MENU_BUTTON
                invoke-static { p0 }, ${ChartMenuOrderRowFingerprint.method}
                move-result v0
                :other
                return v0
            """,
        )
        ChartMenuStateFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1 }, $CHART_MENU_CLASS->withoutOrders(Ljava/util/List;)Ljava/util/List;
                move-result-object p1
            """,
        )

        ChartPanelButtonVisibleFingerprint.method.returnWhenBrokerUiHidden(
            """
                iget-object t0, p0, $PANEL_BUTTON_ITEM->type:$PANEL_ITEM_TYPE
                instance-of t0, t0, $TRADING_PANEL_ITEM
                if-nez t0, :hidden
                iget-object t0, p0, $PANEL_BUTTON_ITEM->type:$PANEL_ITEM_TYPE
                instance-of t0, t0, $ORDER_PANEL_ITEM
                if-eqz t0, :shown
                :hidden
                const/4 t0, 0x0
                return t0
            """,
        )
    }
}
