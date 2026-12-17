/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.layout.navigationbar

import app.morphe.patcher.Fingerprint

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
