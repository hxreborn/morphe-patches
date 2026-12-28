/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.layout.buysellbar

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

private const val ORDER_TICKET_PACKAGE = "Lcom/tradingview/tradingviewapp/feature/orderticket/impl"
internal const val ORDER_TICKET_PANELS = "$ORDER_TICKET_PACKAGE/widget/CompactOrderTicketPanels;"
internal const val ORDER_TICKET_PANEL = "$ORDER_TICKET_PACKAGE/model/compact/CompactOrderTicketPanel;"
internal const val ORDER_TICKET_SIDE = "$ORDER_TICKET_PACKAGE/model/compact/CompactOrderTicketSide;"

private const val NATIVE_PANEL_PACKAGE = "Lcom/tradingview/tradingviewapp/feature/chart/impl/module/chart/presenter/nativepanel"

internal object BuySellBarStateFingerprint : Fingerprint(
    definingClass = "$ORDER_TICKET_PACKAGE/widget/CompactOrderTicketPanelViewModel\$panel\$1;",
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        methodCall(definingClass = ORDER_TICKET_PANELS, name = "getCurrent"),
        opcode(Opcode.MOVE_RESULT_OBJECT, InstructionLocation.MatchAfterImmediately()),
    ),
)

internal object TradingButtonBesideBarFingerprint : Fingerprint(
    definingClass = "$NATIVE_PANEL_PACKAGE/ChartNativePanelRegularModeViewState;",
    name = "isAccountManagerInSlot",
    returnType = "Z",
    parameters = listOf("$NATIVE_PANEL_PACKAGE/ChartNativePanelScreenInfo;", "Z"),
)
