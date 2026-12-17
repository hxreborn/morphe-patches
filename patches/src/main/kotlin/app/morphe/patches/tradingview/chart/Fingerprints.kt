/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.chart

import app.morphe.patcher.Fingerprint

internal object InitWebViewFingerprint : Fingerprint(
    definingClass = "Lcom/tradingview/tradingviewapp/core/js/standartwebview/WebViewSessionBuilder;",
    name = "initWebView",
    parameters = listOf("Lcom/tradingview/tradingviewapp/core/js/standartwebview/AdvancedWebView;"),
)
