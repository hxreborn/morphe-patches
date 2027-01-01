/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.layout.community

import app.morphe.patcher.Fingerprint
import app.morphe.patches.tradingview.layout.navigationbar.TABS_ORDER_CLASS

internal const val BOTTOM_TAB_VIEW_CLASS = "Lcom/tradingview/tradingviewapp/core/view/custom/BottomTabView;"

internal object BottomTabViewInitViewsFingerprint : Fingerprint(
    definingClass = BOTTOM_TAB_VIEW_CLASS,
    name = "initViews",
    returnType = "V",
    parameters = listOf(),
)

internal object BottomTabViewTabFingerprint : Fingerprint(
    definingClass = BOTTOM_TAB_VIEW_CLASS,
    name = "getTabView",
    returnType = "Landroid/view/View;",
    parameters = listOf("I"),
)

internal object FloatingTabBarItemsFingerprint : Fingerprint(
    definingClass = TABS_ORDER_CLASS,
    name = "getBarItems",
    returnType = "Ljava/util/List;",
    parameters = listOf(),
)
