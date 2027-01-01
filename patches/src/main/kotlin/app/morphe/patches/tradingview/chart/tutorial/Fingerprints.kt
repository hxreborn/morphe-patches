/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.chart.tutorial

import app.morphe.patcher.Fingerprint

private const val CHART_TUTORIAL_DELEGATE =
    "Lcom/tradingview/tradingviewapp/feature/chart/impl/module/chart/view/ChartTutorialDelegate;"

internal object NewUserTutorialFingerprint : Fingerprint(
    definingClass = CHART_TUTORIAL_DELEGATE,
    name = "isTimeToShowForNewUser",
    returnType = "Z",
    parameters = listOf("I"),
)

internal object UpdatedUserTutorialFingerprint : Fingerprint(
    definingClass = CHART_TUTORIAL_DELEGATE,
    name = "isTimeToShowForUpdatedUser",
    returnType = "Z",
    parameters = listOf(),
)

internal object ChartTourOfferFingerprint : Fingerprint(
    definingClass =
    "Lcom/tradingview/tradingviewapp/feature/chart/impl/module/chart/view/ToolbarTutorialStateMachine;",
    name = "onChartDataChanged",
    returnType = "Ljava/util/List;",
)
