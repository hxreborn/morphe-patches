/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.chart

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

internal const val INTERVAL_TYPE = "Lcom/tradingview/tradingviewapp/feature/chart/model/Interval\$Type;"

internal object InitWebViewFingerprint : Fingerprint(
    definingClass = "Lcom/tradingview/tradingviewapp/core/js/standartwebview/WebViewSessionBuilder;",
    name = "initWebView",
    parameters = listOf("Lcom/tradingview/tradingviewapp/core/js/standartwebview/AdvancedWebView;"),
)

internal object CreateCustomIntervalFingerprint : Fingerprint(
    definingClass = "Lcom/tradingview/tradingviewapp/sheet/intervals/view/custom/presenter/AddCustomIntervalPresenter;",
    name = "createCustomInterval",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(name = "isProUser", returnType = "Z"),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately()),
        methodCall(definingClass = "this", name = "addCustomInterval", parameters = listOf("I", INTERVAL_TYPE)),
    ),
)
