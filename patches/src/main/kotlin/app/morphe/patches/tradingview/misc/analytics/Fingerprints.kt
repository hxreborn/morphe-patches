/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.misc.analytics

import app.morphe.patcher.Fingerprint

internal object NetworkTelemetryClassFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("oneThreadScope", "singleThreadIOScope"),
)

internal object NetworkTelemetryInitializationFingerprint : Fingerprint(
    classFingerprint = NetworkTelemetryClassFingerprint,
    returnType = "V",
    parameters = listOf("Z"),
    isStatic = false,
)

internal object SnowPlowTrackerInitializationFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z"),
    strings = listOf("tradingview_android"),
)

internal object AnalyticsServiceConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/tradingview/tradingviewapp/feature/analytics/impl/services/AnalyticsServiceImpl;",
    name = "<init>",
    parameters = listOf("Ljava/util/Set;", "Lcom/tradingview/tradingviewapp/feature/analytics/impl/store/AnalyticsStore;"),
)

internal object ChartWebViewClientFingerprint : Fingerprint(
    superclass = "Landroid/webkit/WebViewClient;",
    returnType = "V",
    parameters = listOf("Landroid/webkit/WebView;", "Ljava/lang/String;"),
    strings = listOf("webViewClient: onPageFinished, url: "),
)
