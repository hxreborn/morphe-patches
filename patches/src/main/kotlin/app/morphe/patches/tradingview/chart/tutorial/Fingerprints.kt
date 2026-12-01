/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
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
