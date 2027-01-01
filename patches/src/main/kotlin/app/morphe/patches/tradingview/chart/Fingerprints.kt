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
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

internal const val INTERVAL_TYPE = "Lcom/tradingview/tradingviewapp/feature/chart/model/Interval\$Type;"
private const val WEBVIEW_PROVIDER = "Lorg/chromium/support_lib_boundary/WebViewProviderBoundaryInterface;"

internal object InitWebViewFingerprint : Fingerprint(
    name = "initWebView",
    returnType = "/AdvancedWebView;",
    parameters = listOf("/AdvancedWebView;"),
)

internal object StartScriptSupportFingerprint : Fingerprint(
    definingClass = "/WebViewDocumentStartScriptSupport;",
    name = "isSupported",
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf("Ljava/lang/String;"), returnType = "Z"),
    ),
)

internal object InlinedStartScriptFingerprint : Fingerprint(
    definingClass = "/WebViewSessionImpl;",
    name = "addDocumentStartScript",
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf("Landroid/webkit/WebView;"), returnType = "L"),
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = WEBVIEW_PROVIDER),
        methodCall(definingClass = WEBVIEW_PROVIDER, name = "addDocumentStartJavaScript"),
    ),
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
