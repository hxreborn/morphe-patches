/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.netanalyzer.misc.wifidetails

import app.morphe.patcher.Fingerprint
import app.morphe.patches.netanalyzer.shared.composable

internal const val WIFI_SIGNAL_ROW = "WifiSignalRowComposable"

internal object WifiSignalRowFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(composable(WIFI_SIGNAL_ROW)),
)
