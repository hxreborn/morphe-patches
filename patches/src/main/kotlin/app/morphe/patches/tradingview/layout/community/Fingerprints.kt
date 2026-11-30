/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tradingview.layout.community

import app.morphe.patcher.Fingerprint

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
