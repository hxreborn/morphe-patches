/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.layout.navigationbar

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal const val TABS_ORDER_CLASS = "Lcom/tradingview/tradingviewapp/main/model/TabsOrder;"

internal fun hasFloatingTabBar() = classDefByOrNull(TABS_ORDER_CLASS) != null

internal object WatchlistInsetsFingerprint : Fingerprint(
    definingClass = "Lcom/tradingview/tradingviewapp/watchlist/impl/module/symbols/view/WatchlistFragment;",
    name = "setInsetsListeners",
    returnType = "V",
    parameters = listOf("Landroid/view/View;"),
)

internal object MarketsPageFingerprint : Fingerprint(
    definingClass = "Lcom/tradingview/tradingviewapp/feature/market/module/feed/view/MarketsViewPagerAdapter;",
    name = "onCreateViewHolder",
    returnType = "Lcom/tradingview/tradingviewapp/feature/market/module/feed/view/MarketsPagerViewHolder;",
    parameters = listOf("Landroid/view/ViewGroup;", "I"),
)

internal object ChartInsetsFingerprint : Fingerprint(
    definingClass = "Lcom/tradingview/tradingviewapp/feature/chart/impl/module/chart/view/ChartFragment;",
    name = "setInsetsListeners",
    returnType = "V",
    parameters = listOf("Landroid/view/View;"),
)

internal object SnackbarMarginsFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(definingClass = "this", opcode = Opcode.IGET_OBJECT),
        methodCall(name = "getLayoutParams"),
        string("Unable to update margins because layout params are not MarginLayoutParams"),
        methodCall(definingClass = "this", parameters = listOf(), returnType = "Landroid/view/View;"),
        fieldAccess(definingClass = "this", type = "I", opcode = Opcode.IGET),
        opcode(Opcode.GOTO, InstructionLocation.MatchAfterImmediately()),
        fieldAccess(
            definingClass = "this",
            type = "I",
            opcode = Opcode.IGET,
            location = InstructionLocation.MatchAfterImmediately(),
        ),
    ),
)

internal object HostFloatingTabBarFingerprint : Fingerprint(
    definingClass = "/FeatureTogglesServiceImpl;",
    name = "isChartWithoutTabbarEnabled",
    returnType = "Z",
    parameters = listOf(),
)
