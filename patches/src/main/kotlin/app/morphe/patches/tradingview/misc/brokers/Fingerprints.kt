/*
 * Copyright © 2026 hxreborn
 * Copyright (C) 2026 mirbyte, https://github.com/mirbyte/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * The Explore brokers block, More menu trading button and chart panel Trading and OrderPanel hooks
 * follow mirbyte/morphe-patches (GPLv3), commit 42aa338.
 */
package app.morphe.patches.tradingview.misc.brokers

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

internal const val BROKERS_LIST_MODE = "Lcom/tradingview/tradingviewapp/feature/brokers/list/api/module/list/model/BrokersListMode;"
private const val NATIVE_PANEL_PACKAGE = "Lcom/tradingview/tradingviewapp/feature/chart/impl/module/chart/presenter/nativepanel"
internal const val PANEL_BUTTON_ITEM = "$NATIVE_PANEL_PACKAGE/ChartNativePanelPresentationButtonItem;"
internal const val PANEL_ITEM_TYPE = "$NATIVE_PANEL_PACKAGE/ChartNativePanelPresentationItemType;"
internal const val TRADING_PANEL_ITEM = "$NATIVE_PANEL_PACKAGE/ChartNativePanelPresentationItemType\$Trading;"
internal const val ORDER_PANEL_ITEM = "$NATIVE_PANEL_PACKAGE/ChartNativePanelPresentationItemType\$OrderPanel;"
private const val CHART_MENU_MODEL_PACKAGE =
    "Lcom/tradingview/tradingviewapp/feature/chartnativemenu/impl/module/settings/model"
internal const val CHART_MENU_BUTTON = "$CHART_MENU_MODEL_PACKAGE/ListChartMenuButtonItem;"
private const val MARKET_FRAGMENT = "Lcom/tradingview/tradingviewapp/feature/market/module/feed/view/MarketFragment;"

internal object BrokersListModeFingerprint : Fingerprint(
    definingClass = "Lcom/tradingview/tradingviewapp/plugin/remoteconfig/impl/interactor/FeatureTogglesInteractorImpl;",
    name = "getBrokersListMode",
    returnType = BROKERS_LIST_MODE,
    parameters = listOf(),
)

internal object BrokersListOpenFingerprint : Fingerprint(
    definingClass = "Lcom/tradingview/tradingviewapp/feature/brokers/list/impl/shared/interactor/BrokersEventsInteractorImpl;",
    name = "openBrokersList",
    returnType = "V",
)

internal object ChartMenuOrderRowFingerprint : Fingerprint(
    definingClass = "$CHART_MENU_MODEL_PACKAGE/ListChartMenuItemKt;",
    name = "isAddOrder",
    returnType = "Z",
    parameters = listOf(CHART_MENU_BUTTON),
)

internal object ChartMenuStateFingerprint : Fingerprint(
    definingClass = "$CHART_MENU_MODEL_PACKAGE/MenuState;",
    name = "<init>",
    parameters = listOf("Ljava/util/List;", "Z"),
)

internal object MarketBrokersBlockFingerprint : Fingerprint(
    definingClass = "Lcom/tradingview/tradingviewapp/feature/market/module/feed/model/ui/MarketUIBlockBuilderKt;",
    name = "block",
    returnType = "Ljava/util/List;",
    parameters = listOf("Lcom/tradingview/tradingviewapp/feature/market/module/feed/model/ui/MarketBrokersState;"),
)

internal object MarketBrokersButtonFingerprint : Fingerprint(
    definingClass = MARKET_FRAGMENT,
    name = "onViewCreated",
    returnType = "V",
    filters = listOf(
        fieldAccess(definingClass = MARKET_FRAGMENT, name = "brokersBtn", opcode = Opcode.IGET_OBJECT),
        methodCall(name = "getNullableView", location = InstructionLocation.MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = InstructionLocation.MatchAfterImmediately()),
    ),
)

internal object MoreMenuTradingButtonFingerprint : Fingerprint(
    definingClass = "Lcom/tradingview/tradingviewapp/sheet/more/view/TradingButtonView;",
    name = "bindTradingState",
    returnType = "V",
)

internal object SymbolTradeButtonFingerprint : Fingerprint(
    definingClass = "Lcom/tradingview/tradingviewapp/symbol/curtain/impl/symbol/view/maincontent/content/tradebutton/SymbolScreenTradingButtonViewKt;",
    name = "SymbolScreenTradingButton",
    returnType = "V",
    parameters = listOf(
        "Lcom/tradingview/tradingviewapp/symbol/curtain/impl/symbol/SymbolScreenViewModel;",
        "L",
        "L",
        "I",
    ),
)

internal object ChartPanelButtonVisibleFingerprint : Fingerprint(
    definingClass = PANEL_BUTTON_ITEM,
    name = "isVisible",
    returnType = "Z",
    parameters = listOf(),
)
